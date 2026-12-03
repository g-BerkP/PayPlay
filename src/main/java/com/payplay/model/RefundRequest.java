package com.payplay.model;

import com.payplay.exception.InvalidValueException;
import com.payplay.util.DateUtils;
import com.payplay.util.PriceUtils;

import java.time.LocalDateTime;

// Müşterinin açtığı iade talebi. Yönetici onaylayana ya da reddedene kadar kuyrukta bekler.
public class RefundRequest {

    private String username;
    private int gameId;
    private double amount;
    private String reason;
    private LocalDateTime date;

    // İade talebi oluşturur
    public RefundRequest(String username, int gameId, double amount, String reason, LocalDateTime date) {
        setUsername(username);
        setGameId(gameId);
        setAmount(amount);
        setReason(reason);
        setDate(date);
    }

    // Talebi açan müşteri
    public String getUsername() {
        return username;
    }

    // Müşteriyi değiştirir. Boş olamaz.
    public void setUsername(String username) {
        if (username == null || username.isEmpty()) {
            throw new InvalidValueException("Kullanıcı adı boş olamaz.");
        }
        this.username = username;
    }

    // Oyun numarası
    public int getGameId() {
        return gameId;
    }

    // Oyun numarasını değiştirir
    public void setGameId(int gameId) {
        this.gameId = gameId;
    }

    // İade edilecek tutar
    public double getAmount() {
        return amount;
    }

    // Tutarı değiştirir. Eksi olamaz.
    public void setAmount(double amount) {
        if (amount < 0) {
            throw new InvalidValueException("Tutar eksi olamaz.");
        }
        this.amount = amount;
    }

    // İade sebebi
    public String getReason() {
        return reason;
    }

    // Sebebi değiştirir. Boşsa "-" yazılır.
    public void setReason(String reason) {
        this.reason = reason == null || reason.isBlank() ? "-" : reason.trim().replace("|", "/");
    }

    // Talep zamanı
    public LocalDateTime getDate() {
        return date;
    }

    // Talep zamanını değiştirir. Boş olamaz.
    public void setDate(LocalDateTime date) {
        if (date == null) {
            throw new InvalidValueException("Tarih boş olamaz.");
        }
        this.date = date;
    }

    // Talep satırı
    @Override
    public String toString() {
        return username + " | oyun #" + gameId + " | " + PriceUtils.format(amount) + " | " + reason + " | " + DateUtils.format(date);
    }
}
