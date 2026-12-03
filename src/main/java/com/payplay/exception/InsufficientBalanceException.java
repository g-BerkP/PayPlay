package com.payplay.exception;

import com.payplay.util.PriceUtils;

// Bakiye yetmediğinde fırlatılır. Eksik tutarı da saklar.
public class InsufficientBalanceException extends PayPlayException {

    private final double missing;

    // Gereken tutar ve mevcut bakiyeyle oluşturur
    public InsufficientBalanceException(double needed, double balance) {
        super("Bakiye yetersiz! Gereken: " + PriceUtils.format(needed) + ", bakiyeniz: " + PriceUtils.format(balance));
        this.missing = needed - balance;
    }

    // Eksik tutar
    public double getMissing() {
        return missing;
    }
}
