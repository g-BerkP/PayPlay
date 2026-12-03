package com.payplay.model;

import com.payplay.exception.InvalidValueException;
import com.payplay.util.PriceUtils;

import java.time.LocalDate;

// Yüzde indirimli kupon (ör: PAYPLAY10 -> %10)
public class PercentageDiscount extends Campaign {

    private int percent;

    // Kupon oluşturur
    public PercentageDiscount(String code, LocalDate endDate, int usageLimit, int usedCount, int percent) {
        super(code, endDate, usageLimit, usedCount);
        setPercent(percent);
    }

    // Fiyattan yüzde düşer
    @Override
    public double applyDiscount(double price) {
        return PriceUtils.discount(price, percent);
    }

    // Açıklama
    @Override
    public String getDescription() {
        return "%" + percent + " indirim";
    }

    // Kupon satırı
    @Override
    public String toString() {
        return "Yüzde kuponu: " + super.toString();
    }

    // Yüzde
    public int getPercent() {
        return percent;
    }

    // Yüzdeyi değiştirir. 1-90 arası olmalı.
    public void setPercent(int percent) {
        if (percent < 1 || percent > 90) {
            throw new InvalidValueException("İndirim yüzdesi 1-90 arasında olmalı.");
        }
        this.percent = percent;
    }
}
