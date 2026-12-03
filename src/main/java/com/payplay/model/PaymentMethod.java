package com.payplay.model;

import com.payplay.exception.InvalidValueException;
import com.payplay.exception.PayPlayException;
import com.payplay.interfaces.Payable;
import com.payplay.util.PriceUtils;

import java.time.LocalDateTime;

// Ödeme yöntemlerinin ortak yapısı. Payable interface'ini uygular.
public abstract class PaymentMethod implements Payable {

    private String ownerName;
    private int paymentCount;    // sadece pay() içinde değişir, dışarıdan değiştirilmesin diye setter yok
    private double totalPaid;    // sadece pay() içinde değişir, setter yok
    private LocalDateTime lastPayment; // sadece pay() içinde değişir, setter yok

    // Ödeme yöntemi sahibinin adıyla oluşturur
    protected PaymentMethod(String ownerName) {
        setOwnerName(ownerName);
    }

    // Yöntemin adı (ör: Kredi Kartı)
    public abstract String getMethodName();

    // Ödeme bilgileri geçerli mi (alt sınıf kontrol eder)
    public abstract boolean isValid();

    // Ödemeyi yapar, komisyon dahil çekilen tutarı döndürür. Geçersizse exception'ı çağırana iletir.
    @Override
    public double pay(double amount) throws PayPlayException {
        if (!isValid()) {
            throw new PayPlayException(getMethodName() + " geçersiz ya da süresi dolmuş.");
        }
        if (amount <= 0) {
            throw new PayPlayException("Ödeme tutarı 0'dan büyük olmalı.");
        }
        double total = PriceUtils.round(amount + getFee(amount));
        paymentCount++;
        totalPaid += total;
        lastPayment = LocalDateTime.now();
        return total;
    }

    // Kısa açıklama
    @Override
    public String getSummary() {
        return getMethodName() + " (" + ownerName + ")";
    }

    // Ödeme yöntemi yazısı
    @Override
    public String toString() {
        return getSummary() + " | " + paymentCount + " ödeme, toplam " + PriceUtils.format(totalPaid);
    }

    // Sahibinin adı
    public String getOwnerName() {
        return ownerName;
    }

    // Sahibinin adını değiştirir. Boş olamaz.
    public void setOwnerName(String ownerName) {
        if (ownerName == null || ownerName.isBlank()) {
            throw new InvalidValueException("Kart sahibi boş olamaz.");
        }
        this.ownerName = ownerName;
    }

    // Kaç ödeme yapıldı
    public int getPaymentCount() {
        return paymentCount;
    }

    // Toplam ödenen
    public double getTotalPaid() {
        return totalPaid;
    }

    // Son ödeme zamanı
    public LocalDateTime getLastPayment() {
        return lastPayment;
    }
}
