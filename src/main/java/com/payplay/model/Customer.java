package com.payplay.model;

import com.payplay.exception.InsufficientBalanceException;
import com.payplay.exception.InvalidValueException;
import com.payplay.util.PriceUtils;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

// Mağazadan oyun alan müşteri
public class Customer extends User {

    public static final double MAX_BALANCE = 50000;
    public static final double WELCOME_BALANCE = 100; // yeni hesaba hediye

    private double balance;
    private List<LibraryItem> library = new ArrayList<>();
    private Set<Game> wishlist = new HashSet<>(); // HashSet: Game'in equals/hashCode metotlarını kullanır

    // Dosyadan okurken
    public Customer(int id, String username, String password, String email, double balance) {
        super(id, username, password, email);
        setBalance(balance);
    }

    // Yeni kayıt: hoş geldin bakiyesi yüklenir
    public Customer(String username, String password, String email) {
        super(username, password, email);
        setBalance(WELCOME_BALANCE);
    }

    // Kullanıcı türü
    @Override
    public String getRole() {
        return "Müşteri";
    }

    // Müşteri 3 yanlış şifrede kilitlenir
    @Override
    public int getMaxWrongAttempts() {
        return 3;
    }

    // Kütüphanedeki oyun sayısına göre indirim oranı
    public double getDiscountRate() {
        int count = library.size();
        if (count >= 10) {
            return 0.10;
        } else if (count >= 5) {
            return 0.05;
        } else {
            return 0;
        }
    }

    // Bakiyeye para ekler
    public void deposit(double amount) {
        if (amount <= 0 || balance + amount > MAX_BALANCE) {
            throw new InvalidValueException("Bakiye en fazla " + PriceUtils.format(MAX_BALANCE) + " olabilir.");
        }
        balance = PriceUtils.round(balance + amount);
    }

    // Bakiyeden para düşer. Yetmezse exception'ı çağıran tarafa iletir (throws).
    public void withdraw(double amount) throws InsufficientBalanceException {
        if (amount > balance) {
            throw new InsufficientBalanceException(amount, balance);
        }
        balance = PriceUtils.round(balance - amount);
    }

    // Kütüphanede bu numaralı oyunu bulur, yoksa null
    public LibraryItem findLibraryItem(int gameId) {
        LibraryItem found = null;
        for (LibraryItem item : library) {
            if (item.getGame().getId() == gameId) {
                found = item;
                break; // bulunca aramayı bırak
            }
        }
        return found;
    }

    // Oyun kütüphanede var mı (numara ile)
    public boolean ownsGame(int gameId) {
        return findLibraryItem(gameId) != null;
    }

    // Overload: oyun nesnesi ile
    public boolean ownsGame(Game game) {
        return ownsGame(game.getId());
    }

    // Bakiye
    public double getBalance() {
        return balance;
    }

    // Bakiyeyi değiştirir. 0 ile MAX_BALANCE arasında olmalı.
    public void setBalance(double balance) {
        if (balance < 0 || balance > MAX_BALANCE) {
            throw new InvalidValueException("Bakiye 0 ile " + MAX_BALANCE + " arasında olmalı.");
        }
        this.balance = balance;
    }

    // Kütüphane (satın alınan oyunlar)
    public List<LibraryItem> getLibrary() {
        return library;
    }

    // Kütüphaneyi değiştirir (premium'a geçerken taşınır)
    public void setLibrary(List<LibraryItem> library) {
        this.library = library;
    }

    // İstek listesi
    public Set<Game> getWishlist() {
        return wishlist;
    }

    // İstek listesini değiştirir (premium'a geçerken taşınır)
    public void setWishlist(Set<Game> wishlist) {
        this.wishlist = wishlist;
    }

    // Ortak bilgiye bakiye ve oyun sayısı eklenir
    @Override
    public String toString() {
        return baseInfo() + " | Bakiye: " + PriceUtils.format(balance) + " | " + library.size() + " oyun";
    }
}
