package com.payplay.model;

import com.payplay.exception.InvalidValueException;
import com.payplay.util.DateUtils;

import java.time.LocalDate;

// Aylık ücretli premium üye. Normal müşteri indirimine ek %10 indirim alır.
public class PremiumCustomer extends Customer {

    public static final double MONTHLY_PRICE = 49.90;
    public static final double EXTRA_DISCOUNT = 0.10;

    private LocalDate premiumEnd;

    // Dosyadan okurken
    public PremiumCustomer(int id, String username, String password, String email, double balance, LocalDate premiumEnd) {
        super(id, username, password, email, balance);
        setPremiumEnd(premiumEnd);
    }

    // Normal müşteriyi premium yapar. Numara, kütüphane ve istek listesi aynen taşınır. Süre 1 ay.
    public PremiumCustomer(Customer customer) {
        super(customer.getId(), customer.getUsername(), customer.getPassword(), customer.getEmail(), customer.getBalance());
        setLibrary(customer.getLibrary());
        setWishlist(customer.getWishlist());
        setPremiumEnd(LocalDate.now().plusMonths(1));
    }

    // Premium süresi bitmediyse aktif
    public boolean isActive() {
        return !premiumEnd.isBefore(LocalDate.now());
    }

    // Premium'u 1 ay uzatır. Süre bitmişse bugünden başlar.
    public void extend() {
        LocalDate start = isActive() ? premiumEnd : LocalDate.now();
        premiumEnd = start.plusMonths(1);
    }

    // Üst sınıfın indirimine premium indirimi eklenir (super ile genişletme)
    @Override
    public double getDiscountRate() {
        return isActive() ? super.getDiscountRate() + EXTRA_DISCOUNT : super.getDiscountRate();
    }

    // Kullanıcı türü
    @Override
    public String getRole() {
        return "Premium Müşteri";
    }

    // Premium bitiş tarihi
    public LocalDate getPremiumEnd() {
        return premiumEnd;
    }

    // Bitiş tarihini değiştirir. Boş olamaz.
    public void setPremiumEnd(LocalDate premiumEnd) {
        if (premiumEnd == null) {
            throw new InvalidValueException("Premium bitiş tarihi boş olamaz.");
        }
        this.premiumEnd = premiumEnd;
    }

    // Müşteri bilgisine bitiş tarihi eklenir
    @Override
    public String toString() {
        return super.toString() + " | Premium bitiş: " + DateUtils.format(premiumEnd);
    }
}
