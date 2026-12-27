package com.payplay.service;

import com.payplay.exception.PayPlayException;
import com.payplay.interfaces.Authenticatable;
import com.payplay.interfaces.Discountable;
import com.payplay.interfaces.Payable;
import com.payplay.interfaces.Playable;
import com.payplay.model.Campaign;
import com.payplay.model.Customer;
import com.payplay.model.DigitalGame;
import com.payplay.model.Genre;
import com.payplay.model.LibraryItem;
import com.payplay.model.PremiumCustomer;
import com.payplay.model.RefundRequest;
import com.payplay.model.Review;
import com.payplay.model.User;
import com.payplay.util.ListUtils;
import com.payplay.util.PriceUtils;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Locale;

// Müşteri işlemleri: giriş/kayıt, arama, satın alma, bakiye, kütüphane, istek listesi, yorum, iade.
// Listeyi değiştiren işlemler synchronized (store) içinde: otomatik kayıt thread'i aynı anda listeyi okuyabilir.
public class StoreService {

    private final PayPlayStore store = PayPlayStore.getInstance();

    // Giriş yapar. Kullanıcı yoksa, hesap kilitliyse ya da şifre yanlışsa exception fırlatır.
    public User login(String username, String password) throws PayPlayException {
        User user = store.findUser(username);
        if (user == null) {
            throw new PayPlayException("Böyle bir kullanıcı yok.");
        }
        if (user.isLocked()) {
            throw new PayPlayException("Hesap kilitli. Kilidi yönetici açabilir.");
        }
        Authenticatable account = user; // interface türünden referans
        if (!account.login(password)) {
            int left = user.getMaxWrongAttempts() - user.getWrongAttempts();
            throw new PayPlayException(left > 0 ? "Şifre yanlış. Kalan deneme: " + left : "Şifre yanlış. Hesap kilitlendi.");
        }
        return user;
    }

    // Yeni müşteri hesabı açar. Bilgiler hatalıysa setter'lar InvalidValueException fırlatır.
    public Customer register(String username, String password, String password2, String email) throws PayPlayException {
        if (!password.equals(password2)) {
            throw new PayPlayException("Şifreler aynı değil.");
        }
        if (store.findUser(username) != null) {
            throw new PayPlayException("Bu kullanıcı adı alınmış.");
        }
        Customer customer = new Customer(username, password, email);
        synchronized (store) {
            store.addUser(customer);
        }
        return customer;
    }

    // Bütün oyunlar, seçilen ölçüte göre sıralı
    public List<DigitalGame> listGames(int sortChoice) {
        List<DigitalGame> games = store.getCatalog().getAll();
        GameSorters.sort(games, sortChoice);
        return games;
    }

    // Ad, kategori, tür ve fiyat aralığına göre arama. null verilen şart kullanılmaz.
    public List<DigitalGame> search(String text, String category, Genre genre, Double minPrice, Double maxPrice) {
        String word = text == null ? "" : text.trim().toLowerCase(Locale.ENGLISH);
        return ListUtils.filter(store.getCatalog().getAll(), game ->
                game.getName().toLowerCase(Locale.ENGLISH).contains(word)
                        && (category == null || game.getCategory().equals(category))
                        && (genre == null || game.getGenre() == genre)
                        && (minPrice == null || game.getFinalPrice() >= minPrice)
                        && (maxPrice == null || game.getFinalPrice() <= maxPrice));
    }

    // Numaraya göre oyun bulur
    public DigitalGame findGame(int id) throws PayPlayException {
        DigitalGame game = store.getCatalog().get(id);
        if (game == null) {
            throw new PayPlayException(id + " numaralı oyun yok.");
        }
        return game;
    }

    // Kuponu bulur ve geçerli mi bakar
    public Campaign findCoupon(String code) throws PayPlayException {
        Campaign coupon = store.getCoupons().get(code.trim().toUpperCase(Locale.ENGLISH));
        if (coupon == null) {
            throw new PayPlayException("Kupon bulunamadı.");
        }
        if (!coupon.isValidOn(LocalDate.now())) {
            throw new PayPlayException("Kuponun süresi dolmuş ya da kullanım limiti bitmiş.");
        }
        return coupon;
    }

    // Müşterinin ödeyeceği fiyat: oyun indirimi + üyelik indirimi + varsa kupon
    public double calculatePrice(Customer customer, DigitalGame game, Discountable coupon) {
        double price = game.getFinalPrice();
        price = price - price * customer.getDiscountRate(); // premium ise PremiumCustomer'ın metodu çalışır
        if (coupon != null) {
            price = coupon.applyDiscount(price);
        }
        return PriceUtils.round(price);
    }

    // Oyunu bakiyeden satın alır, kütüphaneye ekler
    public LibraryItem buyGame(Customer customer, int gameId, String couponCode) throws PayPlayException {
        synchronized (store) {
            DigitalGame game = findGame(gameId);
            if (customer.ownsGame(game)) {
                throw new PayPlayException("Bu oyun zaten kütüphanenizde.");
            }
            Campaign coupon = null;
            if (couponCode != null && !couponCode.isBlank()) {
                coupon = findCoupon(couponCode);
            }
            double price = calculatePrice(customer, game, coupon);
            customer.withdraw(price); // bakiye yetmezse InsufficientBalanceException
            if (coupon != null) {
                coupon.redeem();
            }
            LibraryItem item = new LibraryItem(game, price);
            customer.getLibrary().add(item);
            customer.getWishlist().remove(game);
            return item;
        }
    }

    // Kredi kartıyla bakiye yükler. Karttan çekilen tutarı (komisyon dahil) döndürür.
    public double topUp(Customer customer, Payable card, double amount) throws PayPlayException {
        if (!(amount >= 10 && amount <= 5000)) { // "NaN" yazılırsa da reddedilir
            throw new PayPlayException("Tek seferde 10 - 5000 TL yüklenebilir.");
        }
        if (customer.getBalance() + amount > Customer.MAX_BALANCE) {
            throw new PayPlayException("Bakiye en fazla " + PriceUtils.format(Customer.MAX_BALANCE) + " olabilir.");
        }
        double charged = card.pay(amount);
        customer.deposit(amount);
        return charged;
    }

    // Bakiyeden 1 aylık premium üyelik alır ya da uzatır. Güncel müşteri nesnesini döndürür.
    public Customer buyPremium(Customer customer) throws PayPlayException {
        synchronized (store) {
            customer.withdraw(PremiumCustomer.MONTHLY_PRICE);
            if (customer instanceof PremiumCustomer) {
                ((PremiumCustomer) customer).extend(); // zaten premium: güvenli tür dönüşümü ile süre uzatılır
                return customer;
            }
            Customer premium = new PremiumCustomer(customer); // üst sınıf referansı, alt sınıf nesnesi
            store.replaceUser(premium);
            return premium;
        }
    }

    // Kurulu oyunu oynatır, rastgele 15-60 dakika ekler
    public String playGame(Customer customer, int gameId, String platform) throws PayPlayException {
        LibraryItem item = customer.findLibraryItem(gameId);
        if (item == null) {
            throw new PayPlayException("Bu oyun kütüphanenizde yok.");
        }
        if (!item.isInstalled()) {
            throw new PayPlayException("Önce oyunu indirin.");
        }
        Playable playable = item.getGame();
        if (!playable.supportsPlatform(platform)) {
            throw new PayPlayException("Oyun bu platformda yok: " + platform);
        }
        int minutes = (int) (Math.random() * 46) + 15; // double -> int açık dönüşüm
        item.setPlayMinutes(item.getPlayMinutes() + minutes);
        return playable.play(platform) + " " + minutes + " dakika oynadınız.";
    }

    // İstek listesine ekler
    public void addToWishlist(Customer customer, int gameId) throws PayPlayException {
        DigitalGame game = findGame(gameId);
        if (customer.ownsGame(game)) {
            throw new PayPlayException("Bu oyun zaten kütüphanenizde.");
        }
        synchronized (store) {
            if (!customer.getWishlist().add(game)) { // HashSet aynı oyunu iki kez eklemez
                throw new PayPlayException("Oyun zaten istek listenizde.");
            }
        }
    }

    // İstek listesinden çıkarır
    public void removeFromWishlist(Customer customer, int gameId) throws PayPlayException {
        synchronized (store) {
            if (!customer.getWishlist().remove(findGame(gameId))) {
                throw new PayPlayException("Oyun istek listenizde yok.");
            }
        }
    }

    // Yorum ekler. Aynı kişi tekrar yorum yaparsa eskisinin yerine yazılır. Oyunun puanı ortalamayla güncellenir.
    public void addReview(Customer customer, int gameId, int score, String comment) throws PayPlayException {
        DigitalGame game = findGame(gameId);
        if (!customer.ownsGame(game)) {
            throw new PayPlayException("Sadece sahip olduğunuz oyunlara yorum yapabilirsiniz.");
        }
        Review review = new Review(gameId, customer.getUsername(), score, comment);
        synchronized (store) {
            List<Review> list = store.getReviewsOf(gameId);
            boolean updated = false;
            for (int i = 0; i < list.size(); i++) {
                if (list.get(i).getUsername().equals(customer.getUsername())) {
                    list.set(i, review);
                    updated = true;
                    break;
                }
            }
            if (!updated) {
                store.addReview(review);
            }
        }
        game.setRating((float) getAverageScore(gameId));
    }

    // Oyunun ortalama puanı. Yorum yoksa 0.
    public double getAverageScore(int gameId) {
        List<Review> list = store.getReviewsOf(gameId);
        if (list.isEmpty()) {
            return 0;
        }
        int total = 0;
        for (Review review : list) {
            total += review.getScore();
        }
        return PriceUtils.round((double) total / list.size());
    }

    // İade talebi açar (14 gün ve 2 saat şartı)
    public void requestRefund(Customer customer, int gameId, String reason) throws PayPlayException {
        LibraryItem item = customer.findLibraryItem(gameId);
        if (item == null) {
            throw new PayPlayException("Bu oyun kütüphanenizde yok.");
        }
        if (!item.canRefund()) {
            throw new PayPlayException("İade yapılamaz: alıştan sonra 14 gün geçmiş ya da 2 saatten fazla oynanmış.");
        }
        synchronized (store) {
            for (RefundRequest request : store.getRefunds()) {
                if (request.getUsername().equals(customer.getUsername()) && request.getGameId() == gameId) {
                    throw new PayPlayException("Bu oyun için zaten bekleyen bir talebiniz var.");
                }
            }
            store.getRefunds().add(new RefundRequest(customer.getUsername(), gameId, item.getPaidPrice(), reason, LocalDateTime.now().withNano(0)));
        }
    }
}
