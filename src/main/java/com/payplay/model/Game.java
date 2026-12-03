package com.payplay.model;

import com.payplay.exception.InvalidValueException;

import java.time.LocalDate;

// Oyunların ortak özellikleri. Comparable: oyunların doğal sıralaması ada göredir.
public abstract class Game extends Product implements Comparable<Game> {

    private Genre genre;
    private byte ageLimit; // 0-18 arası, byte yeterli
    private String developer;
    private float rating;  // 0-10 arası puan

    // Numarası belli oyun. Ortak alanlar için üst sınıfın yapıcısı super(...) ile çağrılır.
    protected Game(int id, String name, double price, LocalDate releaseDate, Genre genre, byte ageLimit,
                   String developer, float rating) {
        super(id, name, price, releaseDate);
        setGenre(genre);
        setAgeLimit(ageLimit);
        setDeveloper(developer);
        setRating(rating);
    }

    // Yeni oyun: numara otomatik, puan 0
    protected Game(String name, double price, LocalDate releaseDate, Genre genre, byte ageLimit, String developer) {
        super(name, price, releaseDate);
        setGenre(genre);
        setAgeLimit(ageLimit);
        setDeveloper(developer);
    }

    // Platformların yazısı (alt sınıf belirler)
    public abstract String getPlatformText();

    // Teslimat şekli: indirme, kutu vb. (alt sınıf belirler)
    public abstract String getDeliveryType();

    // Çıkış yılı. int -> short açık (explicit) tip dönüşümü
    public short getReleaseYear() {
        return (short) getReleaseDate().getYear();
    }

    // Doğal sıralama: ada göre. Aynı adda iki oyun olursa numaraya bakılır.
    @Override
    public int compareTo(Game other) {
        int result = getName().compareToIgnoreCase(other.getName());
        return result != 0 ? result : Integer.compare(getId(), other.getId());
    }

    // Numarası aynı olan oyunlar eşittir. HashSet (istek listesi) bunu kullanır.
    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof Game)) {
            return false;
        }
        return getId() == ((Game) other).getId();
    }

    // equals ile birlikte override edilmeli: eşit nesnelerin hash kodu da aynı olmalı
    @Override
    public int hashCode() {
        return Integer.hashCode(getId());
    }

    // Ürün yazısına tür eklenir
    @Override
    public String toString() {
        return super.toString() + " (" + genre + ")";
    }

    // Tür
    public Genre getGenre() {
        return genre;
    }

    // Türü değiştirir. Boş olamaz.
    public void setGenre(Genre genre) {
        if (genre == null) {
            throw new InvalidValueException("Tür seçilmeli.");
        }
        this.genre = genre;
    }

    // Yaş sınırı
    public byte getAgeLimit() {
        return ageLimit;
    }

    // Yaş sınırını değiştirir. 0-18 arası olmalı.
    public void setAgeLimit(byte ageLimit) {
        if (ageLimit < 0 || ageLimit > 18) {
            throw new InvalidValueException("Yaş sınırı 0-18 arasında olmalı.");
        }
        this.ageLimit = ageLimit;
    }

    // Geliştirici
    public String getDeveloper() {
        return developer;
    }

    // Geliştiriciyi değiştirir. Boş olamaz.
    public void setDeveloper(String developer) {
        if (developer == null || developer.trim().isEmpty()) {
            throw new InvalidValueException("Geliştirici boş olamaz.");
        }
        this.developer = developer.trim().replace("|", "/");
    }

    // Puan
    public float getRating() {
        return rating;
    }

    // Puanı değiştirir. 0-10 arası olmalı.
    public void setRating(float rating) {
        if (rating < 0 || rating > 10) {
            throw new InvalidValueException("Puan 0-10 arasında olmalı.");
        }
        this.rating = rating;
    }
}
