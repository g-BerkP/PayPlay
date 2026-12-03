package com.payplay.model;

import com.payplay.exception.InvalidValueException;
import com.payplay.util.DateUtils;
import com.payplay.util.PriceUtils;

import java.time.LocalDateTime;

// Müşterinin satın aldığı bir oyun. Satış raporları da bu kayıtlardan hesaplanır.
public class LibraryItem {

    public static final int REFUND_DAYS = 14;         // iade için en fazla gün
    public static final int REFUND_MAX_MINUTES = 120; // iade için en fazla oynama süresi

    private DigitalGame game;
    private LocalDateTime purchaseDate;
    private double paidPrice;
    private int playMinutes;
    private boolean installed;

    // Bütün bilgilerle (dosyadan okurken)
    public LibraryItem(DigitalGame game, LocalDateTime purchaseDate, double paidPrice, int playMinutes, boolean installed) {
        setGame(game);
        setPurchaseDate(purchaseDate);
        setPaidPrice(paidPrice);
        setPlayMinutes(playMinutes);
        setInstalled(installed);
    }

    // Yeni satın alma: tarih şimdi, oynama 0. Diğer yapıcıyı this(...) ile çağırır.
    public LibraryItem(DigitalGame game, double paidPrice) {
        this(game, LocalDateTime.now().withNano(0), paidPrice, 0, false);
    }

    // İade edilebilir mi: alıştan sonra 14 gün geçmemiş ve 2 saatten az oynanmış olmalı
    public boolean canRefund() {
        LocalDateTime deadline = purchaseDate.plusDays(REFUND_DAYS);
        return LocalDateTime.now().isBefore(deadline) && playMinutes < REFUND_MAX_MINUTES;
    }

    // Oyun
    public DigitalGame getGame() {
        return game;
    }

    // Oyunu değiştirir. Boş olamaz.
    public void setGame(DigitalGame game) {
        if (game == null) {
            throw new InvalidValueException("Oyun boş olamaz.");
        }
        this.game = game;
    }

    // Satın alma zamanı
    public LocalDateTime getPurchaseDate() {
        return purchaseDate;
    }

    // Satın alma zamanını değiştirir. Boş olamaz.
    public void setPurchaseDate(LocalDateTime purchaseDate) {
        if (purchaseDate == null) {
            throw new InvalidValueException("Satın alma tarihi boş olamaz.");
        }
        this.purchaseDate = purchaseDate;
    }

    // Ödenen tutar
    public double getPaidPrice() {
        return paidPrice;
    }

    // Ödenen tutarı değiştirir. Eksi olamaz.
    public void setPaidPrice(double paidPrice) {
        if (paidPrice < 0) {
            throw new InvalidValueException("Ödenen tutar eksi olamaz.");
        }
        this.paidPrice = paidPrice;
    }

    // Toplam oynama süresi (dakika)
    public int getPlayMinutes() {
        return playMinutes;
    }

    // Oynama süresini değiştirir. Eksi olamaz.
    public void setPlayMinutes(int playMinutes) {
        if (playMinutes < 0) {
            throw new InvalidValueException("Oynama süresi eksi olamaz.");
        }
        this.playMinutes = playMinutes;
    }

    // Kurulu mu
    public boolean isInstalled() {
        return installed;
    }

    // Kurulu bilgisini değiştirir
    public void setInstalled(boolean installed) {
        this.installed = installed;
    }

    // Kütüphane satırı
    @Override
    public String toString() {
        return game.getName() + " | " + DateUtils.format(purchaseDate) + " | " + PriceUtils.format(paidPrice) + " | "
                + DateUtils.minutesText(playMinutes) + " | " + (installed ? "Kurulu" : "İndirilmedi");
    }
}
