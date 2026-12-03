package com.payplay.model;

import com.payplay.exception.InvalidValueException;

import java.time.YearMonth;

// Kredi kartıyla ödeme. Bakiye yüklerken kullanılır, %1,5 komisyon alınır.
public class CreditCardPayment extends PaymentMethod {

    public static final double FEE_RATE = 0.015;

    private String cardNumber;
    private YearMonth expiry;

    // Kart sahibi, numara ve son kullanma tarihiyle oluşturur
    public CreditCardPayment(String ownerName, String cardNumber, YearMonth expiry) {
        super(ownerName);
        setCardNumber(cardNumber);
        setExpiry(expiry);
    }

    // "08/2028" yazısını YearMonth'a çevirir. Sayı değilse NumberFormatException oluşur.
    public static YearMonth parseExpiry(String text) {
        String[] parts = text.trim().split("/");
        if (parts.length != 2) {
            throw new InvalidValueException("Son kullanma tarihi AA/YYYY şeklinde olmalı.");
        }
        return YearMonth.of(Integer.parseInt(parts[1]), Integer.parseInt(parts[0]));
    }

    // Yöntemin adı
    @Override
    public String getMethodName() {
        return "Kredi Kartı";
    }

    // Kartın süresi geçmemişse geçerli
    @Override
    public boolean isValid() {
        return !expiry.isBefore(YearMonth.now());
    }

    // Komisyon: tutarın %1,5'i
    @Override
    public double getFee(double amount) {
        return amount * FEE_RATE;
    }

    // Numaranın sadece son 4 hanesini gösterir
    public String getMaskedNumber() {
        return "**** **** **** " + cardNumber.substring(12);
    }

    // Kart numarası
    public String getCardNumber() {
        return cardNumber;
    }

    // Kart numarasını değiştirir. Boşluklar silinir, 16 rakam olmalı.
    public void setCardNumber(String cardNumber) {
        if (cardNumber == null) {
            throw new InvalidValueException("Kart numarası boş olamaz.");
        }
        String number = cardNumber.replace(" ", "");
        boolean onlyDigits = true;
        for (int i = 0; i < number.length(); i++) {
            if (!Character.isDigit(number.charAt(i))) {
                onlyDigits = false;
            }
        }
        if (number.length() != 16 || !onlyDigits) {
            throw new InvalidValueException("Kart numarası 16 rakam olmalı.");
        }
        this.cardNumber = number;
    }

    // Son kullanma tarihi
    public YearMonth getExpiry() {
        return expiry;
    }

    // Son kullanma tarihini değiştirir. Boş olamaz.
    public void setExpiry(YearMonth expiry) {
        if (expiry == null) {
            throw new InvalidValueException("Son kullanma tarihi boş olamaz.");
        }
        this.expiry = expiry;
    }

    // Özetin sonuna maskelenmiş numara eklenir
    @Override
    public String getSummary() {
        return super.getSummary() + " " + getMaskedNumber();
    }

    // Kart bilgisi
    @Override
    public String toString() {
        return getSummary() + " SKT: " + expiry;
    }
}
