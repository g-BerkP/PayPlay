package com.payplay.app;

import com.payplay.data.DataManager;
import com.payplay.exception.InsufficientBalanceException;
import com.payplay.exception.InvalidValueException;
import com.payplay.exception.PayPlayException;
import com.payplay.interfaces.Payable;
import com.payplay.model.CreditCardPayment;
import com.payplay.model.Customer;
import com.payplay.model.DigitalGame;
import com.payplay.model.Game;
import com.payplay.model.Genre;
import com.payplay.model.LibraryItem;
import com.payplay.model.PremiumCustomer;
import com.payplay.model.Review;
import com.payplay.model.User;
import com.payplay.service.GameSorters;
import com.payplay.service.PayPlayStore;
import com.payplay.service.StoreService;
import com.payplay.threads.AutoSaveTask;
import com.payplay.threads.DownloadThread;
import com.payplay.util.DateUtils;
import com.payplay.util.InputHelper;
import com.payplay.util.ListUtils;
import com.payplay.util.PriceUtils;

import java.util.List;
import java.util.Scanner;

// Konsol menüsü. Girdiler Scanner ile okunur. Yönetici paneli JavaFX ekranındadır.
public class ConsoleApp {

    private static final String[] MENU = {"Oyunları listele", "Oyun ara / filtrele", "Oyun satın al",
            "Kredi kartı ile bakiye yükle", "Kütüphanem (indir / oyna)", "İstek listesi", "Yorumlar",
            "İade talebi aç", "Hesabım / Premium üyelik"};

    private final InputHelper input = new InputHelper(new Scanner(System.in));
    private final StoreService service = new StoreService();
    private Customer customer;

    // Programı başlatır: veriler yüklenir, otomatik kayıt thread'i çalışır, giriş ve ana menü gelir
    public void start() {
        DataManager.load();
        Thread autoSave = new Thread(new AutoSaveTask(), "otomatik-kayit");
        autoSave.start();
        try {
            if (loginMenu()) {
                mainMenu();
            }
        } finally {
            autoSave.interrupt(); // uyuyan thread'i uyandırır, döngüden çıkar
            try {
                autoSave.join();  // thread bitene kadar bekle
            } catch (InterruptedException e) {
                System.out.println("Bekleme yarıda kesildi.");
            }
            DataManager.save();
            System.out.println("Veriler kaydedildi. Güle güle!");
        }
    }

    // Giriş / kayıt menüsü. Müşteri giriş yaparsa true döner.
    private boolean loginMenu() {
        while (true) {
            System.out.println("\n=== PayPlay ===\n1) Giriş yap\n2) Kayıt ol\n0) Çıkış");
            int choice = input.readInt("Seçiminiz: ", 0, 2);
            if (choice == 0) {
                return false;
            }
            try {
                if (choice == 1) {
                    User user = service.login(input.readText("Kullanıcı adı: "), input.readText("Şifre: "));
                    if (user instanceof Customer) {
                        customer = (Customer) user;
                        System.out.println("Hoş geldiniz " + customer.getUsername() + "!");
                        return true;
                    }
                    System.out.println("Yönetici paneli JavaFX ekranındadır. Programı parametresiz çalıştırın.");
                } else {
                    service.register(input.readText("Kullanıcı adı (3-20 karakter): "), input.readText("Şifre (en az 6 karakter): "),
                            input.readText("Şifre tekrar: "), input.readText("E-posta: "));
                    System.out.println("Kayıt tamam! Hesabınıza " + PriceUtils.format(Customer.WELCOME_BALANCE) + " hediye bakiye yüklendi.");
                }
            } catch (PayPlayException e) {
                System.out.println("Hata: " + e.getMessage());
            } catch (InvalidValueException e) {
                System.out.println("Hatalı bilgi: " + e.getMessage());
            }
            DataManager.save(); // yeni kayıt ya da yanlış şifre sayısı kaydedilsin
        }
    }

    // Ana menü: do-while içinde seçim alınır, switch ile ilgili metot çağrılır, 0 ile çıkılır
    private void mainMenu() {
        int choice;
        do {
            System.out.println("\n--- Ana Menü | " + customer.getUsername() + " | Bakiye: " + PriceUtils.format(customer.getBalance()) + " ---");
            for (int i = 0; i < MENU.length; i++) {
                System.out.println((i + 1) + ") " + MENU[i]);
            }
            System.out.println("0) Çıkış");
            choice = input.readInt("Seçiminiz: ", 0, MENU.length);
            switch (choice) {
                case 1:
                    listGames();
                    break;
                case 2:
                    searchGames();
                    break;
                case 3:
                    buyGame();
                    break;
                case 4:
                    topUp();
                    break;
                case 5:
                    library();
                    break;
                case 6:
                    wishlist();
                    break;
                case 7:
                    reviews();
                    break;
                case 8:
                    refund();
                    break;
                case 9:
                    account();
                    break;
                case 0:
                    System.out.println("Çıkılıyor...");
                    break;
            }
            DataManager.save();
        } while (choice != 0);
    }

    // Oyunları yazdırır
    private void printGames(List<DigitalGame> games) {
        if (games.isEmpty()) {
            System.out.println("Oyun bulunamadı.");
            return;
        }
        for (DigitalGame g : games) {
            String discount = g.getDiscountPercent() > 0 ? "-%" + g.getDiscountPercent() : "";
            System.out.printf("%-3d %-30s %-11s %12s %5s  puan %.1f%n", g.getId(), g.getName(), g.getGenre(),
                    g.getPriceText(), discount, g.getRating());
        }
    }

    // 1) Sıralama ölçütünü sorup oyunları listeler
    private void listGames() {
        for (int i = 0; i < GameSorters.OPTIONS.length; i++) {
            System.out.println((i + 1) + ") " + GameSorters.OPTIONS[i]);
        }
        int sort = input.readInt("Sıralama: ", 1, GameSorters.OPTIONS.length);
        printGames(service.listGames(sort - 1));
    }

    // 2) Ad, tür, kategori ve fiyat aralığına göre arama
    private void searchGames() {
        String text = input.readText("Oyun adı (boş = hepsi): ");
        Genre[] genres = Genre.values();
        for (int i = 0; i < genres.length; i++) {
            System.out.println((i + 1) + ") " + genres[i]);
        }
        int g = input.readInt("Tür (0 = hepsi): ", 0, genres.length);
        Genre genre = g == 0 ? null : genres[g - 1];
        int c = input.readInt("Kategori (0 = hepsi, 1 = Dijital Oyun, 2 = Erken Erişim): ", 0, 2);
        String category = c == 0 ? null : (c == 1 ? "Dijital Oyun" : "Erken Erişim");
        Double min = readOptionalPrice("En düşük fiyat (boş = yok): ");
        Double max = readOptionalPrice("En yüksek fiyat (boş = yok): ");
        printGames(service.search(text, category, genre, min, max));
    }

    // Boş bırakılabilen fiyat okur. Boşsa ya da sayı değilse null (Double wrapper null olabilir).
    private Double readOptionalPrice(String message) {
        String text = input.readText(message);
        if (text.isEmpty()) {
            return null;
        }
        try {
            return Double.valueOf(text.replace(',', '.'));
        } catch (NumberFormatException e) {
            System.out.println("Sayı girilmedi, bu şart kullanılmayacak.");
            return null;
        }
    }

    // 3) Oyun satın alır (bakiyeden)
    private void buyGame() {
        int id = input.readInt("Oyun no: ");
        try {
            DigitalGame game = service.findGame(id);
            System.out.println(game.getName() + " size özel fiyat: " + PriceUtils.format(service.calculatePrice(customer, game, null)));
            String coupon = input.readText("Kupon kodu (yoksa boş bırakın): ");
            if (!input.askYesNo("Satın alınsın mı?")) {
                return;
            }
            LibraryItem item = service.buyGame(customer, id, coupon);
            System.out.println("Satın alındı! Ödenen: " + PriceUtils.format(item.getPaidPrice()));
        } catch (InsufficientBalanceException e) {
            System.out.println(e.getMessage() + " Eksik: " + PriceUtils.format(e.getMissing()));
        } catch (PayPlayException e) {
            System.out.println("Hata: " + e.getMessage());
        }
    }

    // 4) Kredi kartıyla bakiye yükler
    private void topUp() {
        String number = input.readText("Kart numarası (16 hane, test: 4111 1111 1111 1111): ");
        String expiry = input.readText("Son kullanma tarihi (AA/YYYY): ");
        double amount = input.readDouble("Tutar (10-5000): ", 10, 5000);
        try {
            Payable card = new CreditCardPayment(customer.getUsername(), number, CreditCardPayment.parseExpiry(expiry));
            double charged = service.topUp(customer, card, amount);
            System.out.println("Bakiye yüklendi. " + card.getSummary() + " kartından çekilen: " + PriceUtils.format(charged));
        } catch (PayPlayException | InvalidValueException e) {
            System.out.println("Hata: " + e.getMessage());
        } catch (Exception e) { // ör: tarih yerine harf yazılırsa NumberFormatException
            System.out.println("Son kullanma tarihini AA/YYYY şeklinde yazın.");
        }
    }

    // 5) Kütüphane: oyun seçip indirir ya da oynar
    private void library() {
        List<LibraryItem> items = customer.getLibrary();
        if (items.isEmpty()) {
            System.out.println("Kütüphaneniz boş.");
            return;
        }
        for (int i = 0; i < items.size(); i++) {
            System.out.println((i + 1) + ") " + items.get(i));
        }
        int index = input.readInt("Oyun seçin (0 = geri): ", 0, items.size());
        if (index == 0) {
            return;
        }
        LibraryItem item = items.get(index - 1);
        int action = input.readInt("1) İndir  2) Oyna  0) Geri: ", 0, 2);
        if (action == 1) {
            download(item);
        } else if (action == 2) {
            play(item);
        }
    }

    // İndirme süresini hesaplar, DownloadThread ile indirir ve join ile bitmesini bekler
    private void download(LibraryItem item) {
        if (item.isInstalled()) {
            System.out.println("Oyun zaten kurulu.");
            return;
        }
        int speed = input.readInt("İnternet hızınız (Mbps): ", 0, 10000);
        try {
            long seconds = item.getGame().getDownloadSeconds(speed);
            System.out.println(item.getGame().getSizeMb() + " MB, gerçekte yaklaşık " + DateUtils.minutesText((int) (seconds / 60)) + " sürerdi.");
        } catch (ArithmeticException e) {
            System.out.println("Hız 0 olamaz (sıfıra bölme hatası).");
            return;
        }
        DownloadThread thread = new DownloadThread(item, percent -> System.out.print("%" + percent + " "));
        thread.start();
        try {
            thread.join();
        } catch (InterruptedException e) {
            System.out.println("Bekleme yarıda kesildi.");
        }
        System.out.println("\nKuruldu: " + item.getGame().getInstallFolder());
    }

    // Platform seçtirip oyunu oynatır
    private void play(LibraryItem item) {
        List<String> platforms = item.getGame().getPlatformList();
        for (int i = 0; i < platforms.size(); i++) {
            System.out.println((i + 1) + ") " + platforms.get(i));
        }
        int p = input.readInt("Platform: ", 1, platforms.size());
        try {
            System.out.println(service.playGame(customer, item.getGame().getId(), platforms.get(p - 1)));
        } catch (PayPlayException e) {
            System.out.println("Hata: " + e.getMessage());
        }
    }

    // 6) İstek listesini gösterir, ekleme / çıkarma yapar
    private void wishlist() {
        for (Game game : customer.getWishlist()) {
            System.out.println(game);
        }
        System.out.println("Toplam: " + PriceUtils.format(ListUtils.sumPrices(List.copyOf(customer.getWishlist()))));
        int action = input.readInt("1) Ekle  2) Çıkar  0) Geri: ", 0, 2);
        if (action == 0) {
            return;
        }
        int id = input.readInt("Oyun no: ");
        try {
            if (action == 1) {
                service.addToWishlist(customer, id);
            } else {
                service.removeFromWishlist(customer, id);
            }
            System.out.println("Tamam.");
        } catch (PayPlayException e) {
            System.out.println("Hata: " + e.getMessage());
        }
    }

    // 7) Oyunun yorumlarını gösterir, istenirse yorum yazdırır
    private void reviews() {
        int id = input.readInt("Oyun no: ");
        List<Review> list = PayPlayStore.getInstance().getReviewsOf(id);
        System.out.println(list.isEmpty() ? "Henüz yorum yok." : "Ortalama: " + service.getAverageScore(id) + " / 10");
        for (Review review : list) {
            System.out.println("  " + review);
        }
        if (input.askYesNo("Yorum yazmak ister misiniz?")) {
            int score = input.readInt("Puan (1-10): ", 1, 10);
            String comment = input.readText("Yorum: ");
            try {
                service.addReview(customer, id, score, comment);
                System.out.println("Yorumunuz kaydedildi.");
            } catch (PayPlayException e) {
                System.out.println("Hata: " + e.getMessage());
            }
        }
    }

    // 8) İade talebi açar
    private void refund() {
        int id = input.readInt("İade edilecek oyunun no'su: ");
        String reason = input.readText("Sebep: ");
        try {
            service.requestRefund(customer, id, reason);
            System.out.println("Talebiniz yöneticiye iletildi.");
        } catch (PayPlayException e) {
            System.out.println("Hata: " + e.getMessage());
        }
    }

    // 9) Hesap bilgisi ve premium üyelik
    private void account() {
        System.out.println(customer);
        System.out.println("İndirim oranınız: %" + Math.round(customer.getDiscountRate() * 100));
        if (input.askYesNo("Premium üyelik alınsın/uzatılsın mı? (" + PriceUtils.format(PremiumCustomer.MONTHLY_PRICE) + " / ay)")) {
            try {
                customer = service.buyPremium(customer);
                System.out.println("Premium aktif. Yeni indirim oranınız: %" + Math.round(customer.getDiscountRate() * 100));
            } catch (PayPlayException e) {
                System.out.println("Hata: " + e.getMessage());
            }
        }
    }
}
