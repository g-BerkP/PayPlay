package com.payplay.model;

import com.payplay.exception.InvalidValueException;
import com.payplay.util.DateUtils;

import java.time.LocalDate;

// Bir oyuna yapılan puan ve yorum
public class Review {

    private int gameId;
    private String username;
    private int score;
    private String comment;
    private LocalDate date;

    // Bütün bilgilerle (dosyadan okurken)
    public Review(int gameId, String username, int score, String comment, LocalDate date) {
        setGameId(gameId);
        setUsername(username);
        setScore(score);
        setComment(comment);
        setDate(date);
    }

    // Yeni yorum: tarih bugün. Diğer yapıcıyı this(...) ile çağırır.
    public Review(int gameId, String username, int score, String comment) {
        this(gameId, username, score, comment, LocalDate.now());
    }

    // Oyun numarası
    public int getGameId() {
        return gameId;
    }

    // Oyun numarasını değiştirir
    public void setGameId(int gameId) {
        this.gameId = gameId;
    }

    // Yorumu yazan
    public String getUsername() {
        return username;
    }

    // Yazanı değiştirir. Boş olamaz.
    public void setUsername(String username) {
        if (username == null || username.isEmpty()) {
            throw new InvalidValueException("Kullanıcı adı boş olamaz.");
        }
        this.username = username;
    }

    // Puan
    public int getScore() {
        return score;
    }

    // Puanı değiştirir. 1-10 arası olmalı.
    public void setScore(int score) {
        if (score < 1 || score > 10) {
            throw new InvalidValueException("Puan 1-10 arasında olmalı.");
        }
        this.score = score;
    }

    // Yorum yazısı
    public String getComment() {
        return comment;
    }

    // Yorumu değiştirir. Boşsa "" olur, | işareti / yapılır.
    public void setComment(String comment) {
        this.comment = comment == null ? "" : comment.trim().replace("|", "/");
    }

    // Yorum tarihi
    public LocalDate getDate() {
        return date;
    }

    // Tarihi değiştirir. Boş olamaz.
    public void setDate(LocalDate date) {
        if (date == null) {
            throw new InvalidValueException("Tarih boş olamaz.");
        }
        this.date = date;
    }

    // Yorum satırı
    @Override
    public String toString() {
        return username + " - " + score + "/10 - " + comment + " (" + DateUtils.format(date) + ")";
    }
}
