package com.payplay.model;

import com.payplay.exception.InvalidValueException;
import com.payplay.interfaces.Discountable;
import com.payplay.util.DateUtils;

import java.time.LocalDate;
import java.util.Locale;

// Kupon kampanyalarının ortak yapısı. Discountable interface'ini uygular.
public abstract class Campaign implements Discountable {

    private final String code; // kupon kodu değişmez, setter'ı yok
    private LocalDate endDate;
    private int usageLimit;
    private int usedCount;

    // Kampanya oluşturur. Kod büyük harfe çevrilir.
    protected Campaign(String code, LocalDate endDate, int usageLimit, int usedCount) {
        if (code == null || code.trim().length() < 4) {
            throw new InvalidValueException("Kupon kodu en az 4 karakter olmalı.");
        }
        for (char c : code.trim().toCharArray()) {
            if (!Character.isLetterOrDigit(c)) {
                throw new InvalidValueException("Kupon kodunda sadece harf ve rakam olabilir.");
            }
        }
        this.code = code.trim().toUpperCase(Locale.ENGLISH);
        setEndDate(endDate);
        setUsageLimit(usageLimit);
        setUsedCount(usedCount);
    }

    // Fiyata indirimi uygular (alt sınıf belirler)
    @Override
    public abstract double applyDiscount(double price);

    // İndirimin açıklaması (alt sınıf belirler)
    @Override
    public abstract String getDescription();

    // Verilen tarihte geçerli mi: bitiş tarihi geçmemiş ve kullanım limiti dolmamış olmalı
    @Override
    public boolean isValidOn(LocalDate date) {
        return !date.isAfter(endDate) && usedCount < usageLimit;
    }

    // Kupon kullanılınca sayaç artar
    public void redeem() {
        usedCount++;
    }

    // Kupon kodu (final olduğu için sadece getter)
    public String getCode() {
        return code;
    }

    // Bitiş tarihi
    public LocalDate getEndDate() {
        return endDate;
    }

    // Bitiş tarihini değiştirir. Boş olamaz.
    public void setEndDate(LocalDate endDate) {
        if (endDate == null) {
            throw new InvalidValueException("Bitiş tarihi boş olamaz.");
        }
        this.endDate = endDate;
    }

    // Kullanım limiti
    public int getUsageLimit() {
        return usageLimit;
    }

    // Limiti değiştirir. En az 1 olmalı.
    public void setUsageLimit(int usageLimit) {
        if (usageLimit < 1) {
            throw new InvalidValueException("Kullanım limiti en az 1 olmalı.");
        }
        this.usageLimit = usageLimit;
    }

    // Kaç kez kullanıldı
    public int getUsedCount() {
        return usedCount;
    }

    // Kullanım sayısını değiştirir. Eksi olamaz.
    public void setUsedCount(int usedCount) {
        if (usedCount < 0) {
            throw new InvalidValueException("Kullanım sayısı eksi olamaz.");
        }
        this.usedCount = usedCount;
    }

    // Kupon satırı
    @Override
    public String toString() {
        return code + " - " + getDescription() + " (son gün " + DateUtils.format(endDate) + ", " + usedCount + "/" + usageLimit + ")";
    }
}
