package com.payplay.service;

import com.payplay.exception.InvalidValueException;
import com.payplay.exception.PayPlayException;
import com.payplay.model.Customer;
import com.payplay.model.DigitalGame;
import com.payplay.model.Genre;
import com.payplay.model.LibraryItem;
import com.payplay.model.PercentageDiscount;
import com.payplay.model.RefundRequest;
import com.payplay.model.User;
import com.payplay.util.ListUtils;
import com.payplay.util.PriceUtils;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

// Yönetici işlemleri: oyun ekle/güncelle/sil, iade onayı, raporlar, kuponlar, kullanıcı kilidi
public class AdminService {

    private final PayPlayStore store = PayPlayStore.getInstance();

    // Yeni oyun ekler. Aynı adda oyun varsa eklenmez.
    public DigitalGame addGame(String name, double price, LocalDate date, Genre genre, byte ageLimit, String developer,
                               long sizeMb, String platforms, boolean earlyAccess) throws PayPlayException {
        for (DigitalGame game : store.getCatalog().getAll()) {
            if (game.getName().equalsIgnoreCase(name.trim())) {
                throw new PayPlayException("Bu adda bir oyun zaten var.");
            }
        }
        DigitalGame game = new DigitalGame(name, price, date, genre, ageLimit, developer, sizeMb, platforms, earlyAccess);
        synchronized (store) {
            store.getCatalog().add(game);
        }
        return game;
    }

    // Fiyat ve indirim yüzdesini günceller. Önce ikisi de kontrol edilir, biri hatalıysa hiçbiri değişmez.
    public void updatePrice(int gameId, double price, int discountPercent) throws PayPlayException {
        DigitalGame game = store.getCatalog().get(gameId);
        if (game == null) {
            throw new PayPlayException("Oyun bulunamadı.");
        }
        if (discountPercent < 0 || discountPercent > 90) {
            throw new InvalidValueException("İndirim %0 ile %90 arasında olmalı.");
        }
        game.setPrice(price);
        game.setDiscountPercent(discountPercent);
    }

    // Oyunu siler. Satın alan müşteri varsa silinmez.
    public void deleteGame(int gameId) throws PayPlayException {
        synchronized (store) {
            DigitalGame game = store.getCatalog().get(gameId);
            if (game == null) {
                throw new PayPlayException("Oyun bulunamadı.");
            }
            for (Customer customer : getCustomers()) {
                if (customer.ownsGame(game)) {
                    throw new PayPlayException("Bu oyunu satın alan müşteriler var, silinemez.");
                }
            }
            store.getCatalog().remove(gameId);
            store.getReviews().remove(gameId); // aynı numarayı alan yeni oyuna eski yorumlar geçmesin
            for (Customer customer : getCustomers()) {
                customer.getWishlist().remove(game);
            }
        }
    }

    // İade talebini onaylar ya da reddeder. Onayda para bakiyeye döner, oyun kütüphaneden çıkar.
    public void processRefund(RefundRequest request, boolean approve) throws PayPlayException {
        synchronized (store) {
            if (!approve) {
                store.getRefunds().remove(request);
                return;
            }
            User user = store.findUser(request.getUsername());
            LibraryItem item = null;
            if (user instanceof Customer) {
                item = ((Customer) user).findLibraryItem(request.getGameId());
            }
            if (item == null || !item.canRefund()) {
                store.getRefunds().remove(request);
                throw new PayPlayException("Oyun artık iade şartlarını sağlamıyor (2 saatten fazla oynanmış olabilir). Talep reddedildi.");
            }
            Customer customer = (Customer) user; // instanceof ile kontrol edildi, güvenli dönüşüm
            if (item.getPaidPrice() > 0) {
                customer.deposit(item.getPaidPrice()); // hata olursa talep kuyrukta kalır
            }
            customer.getLibrary().remove(item);
            store.getRefunds().remove(request);
        }
    }

    // Yılın satışları: satır = tür, sütun = ay (2 boyutlu dizi)
    public double[][] getSalesTable(int year) {
        double[][] table = new double[Genre.values().length][12];
        for (Customer customer : getCustomers()) {
            for (LibraryItem item : customer.getLibrary()) {
                if (item.getPurchaseDate().getYear() != year) {
                    continue; // başka yılın satışı
                }
                int row = item.getGame().getGenre().ordinal();
                int column = item.getPurchaseDate().getMonthValue() - 1;
                table[row][column] += item.getPaidPrice();
            }
        }
        return table;
    }

    // Oyun adı -> satış adedi (TreeMap: ada göre sıralı)
    public Map<String, Integer> getSalesCounts() {
        Map<String, Integer> counts = new TreeMap<>();
        for (Customer customer : getCustomers()) {
            for (LibraryItem item : customer.getLibrary()) {
                String name = item.getGame().getName();
                counts.put(name, counts.getOrDefault(name, 0) + 1);
            }
        }
        return counts;
    }

    // En çok satan oyunun adı, satış yoksa null
    public String getBestSeller() {
        return ListUtils.findMaxKey(getSalesCounts());
    }

    // Toplam ciro
    public double getTotalRevenue() {
        double total = 0;
        for (Customer customer : getCustomers()) {
            for (LibraryItem item : customer.getLibrary()) {
                total += item.getPaidPrice();
            }
        }
        return PriceUtils.round(total);
    }

    // Kullanıcılar içinden sadece müşteriler (instanceof ile ayıklanır)
    public List<Customer> getCustomers() {
        List<Customer> customers = new ArrayList<>();
        for (User user : store.getUsers().values()) {
            if (user instanceof Customer) {
                customers.add((Customer) user);
            }
        }
        return customers;
    }

    // Yüzde indirimli yeni kupon oluşturur
    public void createCoupon(String code, int percent, LocalDate endDate, int limit) throws PayPlayException {
        PercentageDiscount coupon = new PercentageDiscount(code, endDate, limit, 0, percent);
        if (store.getCoupons().containsKey(coupon.getCode())) {
            throw new PayPlayException("Bu kupon kodu zaten var.");
        }
        if (endDate.isBefore(LocalDate.now())) {
            throw new PayPlayException("Bitiş tarihi geçmişte olamaz.");
        }
        synchronized (store) {
            store.getCoupons().put(coupon.getCode(), coupon);
        }
    }

    // Kilitli hesabı açar
    public void unlockUser(String username) throws PayPlayException {
        User user = store.findUser(username);
        if (user == null) {
            throw new PayPlayException("Kullanıcı bulunamadı.");
        }
        user.unlock();
    }
}
