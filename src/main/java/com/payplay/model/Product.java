package com.payplay.model;

import com.payplay.exception.InvalidValueException;
import com.payplay.util.PriceUtils;

import java.time.LocalDate;

// Mağazada satılan her ürünün ortak özellikleri.
// abstract: tek başına "ürün" nesnesi oluşturulmaz, alt sınıfları oluşturulur.
public abstract class Product {

    public static final double MAX_PRICE = 5000;
    private static int nextId = 1; // yeni ürüne verilecek numara (static: bütün ürünlerde ortak)

    private final int id; // numara bir kez verilir ve değişmez, bu yüzden setter'ı yok
    private String name;
    private double price;
    private LocalDate releaseDate;

    // Numarası belli olan ürün (dosyadan okurken)
    protected Product(int id, String name, double price, LocalDate releaseDate) {
        this.id = id;
        setName(name);
        setPrice(price);
        setReleaseDate(releaseDate);
        if (id >= nextId) {
            nextId = id + 1;
        }
    }

    // Yeni ürün: numara otomatik verilir. Diğer yapıcıyı this(...) ile çağırır.
    protected Product(String name, double price, LocalDate releaseDate) {
        this(nextId, name, price, releaseDate);
    }

    // Ürünün kategorisi (alt sınıf belirler)
    public abstract String getCategory();

    // İndirim uygulanmış satış fiyatı (alt sınıf belirler)
    public abstract double getFinalPrice();

    // Son 90 gün içinde çıktıysa yeni ürün sayılır
    public boolean isNewRelease() {
        return releaseDate.isAfter(LocalDate.now().minusDays(90));
    }

    // Satış fiyatını "149,70 TL" şeklinde verir
    public String getPriceText() {
        return PriceUtils.format(getFinalPrice());
    }

    // Ürün numarası (final olduğu için sadece getter)
    public int getId() {
        return id;
    }

    // Ürün adı
    public String getName() {
        return name;
    }

    // Adı değiştirir. Boş olamaz. | işareti dosya ayıracı olduğu için / yapılır.
    public void setName(String name) {
        if (name == null || name.trim().isEmpty()) {
            throw new InvalidValueException("Ürün adı boş olamaz.");
        }
        this.name = name.trim().replace("|", "/");
    }

    // Liste fiyatı (indirimsiz)
    public double getPrice() {
        return price;
    }

    // Fiyatı değiştirir. 0 ile MAX_PRICE arasında olmalı.
    public void setPrice(double price) {
        if (price < 0 || price > MAX_PRICE) {
            throw new InvalidValueException("Fiyat 0 ile " + MAX_PRICE + " TL arasında olmalı.");
        }
        this.price = price;
    }

    // Çıkış tarihi
    public LocalDate getReleaseDate() {
        return releaseDate;
    }

    // Çıkış tarihini değiştirir. Boş olamaz.
    public void setReleaseDate(LocalDate releaseDate) {
        if (releaseDate == null) {
            throw new InvalidValueException("Çıkış tarihi boş olamaz.");
        }
        this.releaseDate = releaseDate;
    }

    // Ürünü yazı olarak verir (ListView ve konsolda görünür)
    @Override
    public String toString() {
        return "#" + id + " " + name + " - " + getPriceText();
    }
}
