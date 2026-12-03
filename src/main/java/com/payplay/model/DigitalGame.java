package com.payplay.model;

import com.payplay.exception.InvalidValueException;
import com.payplay.interfaces.Downloadable;
import com.payplay.interfaces.Playable;
import com.payplay.util.PriceUtils;

import java.io.File;
import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;

// Dijital (indirilen) oyun. Game'den kalıtım alır, Downloadable ve Playable interface'lerini uygular.
public class DigitalGame extends Game implements Downloadable, Playable {

    // Mağazadaki platformlar. static blokta program açılırken bir kez hazırlanır.
    public static final String[] PLATFORMS;

    static {
        PLATFORMS = new String[]{"PC", "PlayStation", "Xbox", "Switch", "Mac", "Mobil"};
    }

    private long sizeMb;
    private String platforms; // "PC,PlayStation,Xbox" şeklinde
    private int discountPercent;
    private boolean earlyAccess;

    // Bütün bilgilerle (dosyadan okurken)
    public DigitalGame(int id, String name, double price, LocalDate releaseDate, Genre genre, byte ageLimit,
                       String developer, float rating, long sizeMb, String platforms, int discountPercent,
                       boolean earlyAccess) {
        super(id, name, price, releaseDate, genre, ageLimit, developer, rating);
        setSizeMb(sizeMb);
        setPlatforms(platforms);
        setDiscountPercent(discountPercent);
        setEarlyAccess(earlyAccess);
    }

    // Yönetici yeni oyun eklerken: numara otomatik, puan 0, indirim yok
    public DigitalGame(String name, double price, LocalDate releaseDate, Genre genre, byte ageLimit,
                       String developer, long sizeMb, String platforms, boolean earlyAccess) {
        super(name, price, releaseDate, genre, ageLimit, developer);
        setSizeMb(sizeMb);
        setPlatforms(platforms);
        setEarlyAccess(earlyAccess);
    }

    // Kategori: erken erişim ya da normal dijital oyun
    @Override
    public String getCategory() {
        return earlyAccess ? "Erken Erişim" : "Dijital Oyun";
    }

    // İndirim yüzdesi düşülmüş fiyat
    @Override
    public double getFinalPrice() {
        return PriceUtils.discount(getPrice(), discountPercent);
    }

    // Platformları virgülden sonra boşlukla yazar
    @Override
    public String getPlatformText() {
        return platforms.replace(",", ", ");
    }

    // Dijital oyun indirilerek teslim edilir
    @Override
    public String getDeliveryType() {
        return "İndirme";
    }

    // İndirme süresi (saniye). MB -> megabit için 8 ile çarpılır. Hız 0 ise ArithmeticException oluşur.
    @Override
    public long getDownloadSeconds(int speedMbps) {
        return sizeMb * 8 / speedMbps;
    }

    // Kurulum klasörü. File.separator: Windows'ta \, macOS'ta /
    @Override
    public String getInstallFolder() {
        return "Oyunlar" + File.separator + getName();
    }

    // Oyunu başlatır. Platform desteklenmiyorsa hata verir.
    @Override
    public String play(String platform) {
        if (!supportsPlatform(platform)) {
            throw new InvalidValueException(getName() + " " + platform + " platformunda yok.");
        }
        return getName() + " " + platform + " üzerinde başlatıldı.";
    }

    // Platformları liste olarak verir
    @Override
    public List<String> getPlatformList() {
        return Arrays.asList(platforms.split(","));
    }

    // Platform destekleniyor mu (büyük/küçük harf fark etmez)
    @Override
    public boolean supportsPlatform(String platform) {
        for (String p : getPlatformList()) {
            if (p.equalsIgnoreCase(platform)) {
                return true;
            }
        }
        return false;
    }

    // Boyut (MB)
    @Override
    public long getSizeMb() {
        return sizeMb;
    }

    // Boyutu değiştirir. 0'dan büyük olmalı.
    public void setSizeMb(long sizeMb) {
        if (sizeMb <= 0) {
            throw new InvalidValueException("Boyut 0'dan büyük olmalı.");
        }
        this.sizeMb = sizeMb;
    }

    // Platformlar ("PC,Xbox")
    public String getPlatforms() {
        return platforms;
    }

    // Platformları değiştirir. En az bir platform seçilmeli.
    public void setPlatforms(String platforms) {
        if (platforms == null || platforms.trim().isEmpty()) {
            throw new InvalidValueException("En az bir platform seçilmeli.");
        }
        this.platforms = platforms.trim();
    }

    // İndirim yüzdesi
    public int getDiscountPercent() {
        return discountPercent;
    }

    // İndirim yüzdesini değiştirir. %0-%90 arası olmalı.
    public void setDiscountPercent(int discountPercent) {
        if (discountPercent < 0 || discountPercent > 90) {
            throw new InvalidValueException("İndirim %0 ile %90 arasında olmalı.");
        }
        this.discountPercent = discountPercent;
    }

    // Erken erişim oyunu mu
    public boolean isEarlyAccess() {
        return earlyAccess;
    }

    // Erken erişim bilgisini değiştirir
    public void setEarlyAccess(boolean earlyAccess) {
        this.earlyAccess = earlyAccess;
    }

    // Erken erişim oyunlarında yazının sonuna not eklenir
    @Override
    public String toString() {
        return earlyAccess ? super.toString() + " [Erken Erişim]" : super.toString();
    }
}
