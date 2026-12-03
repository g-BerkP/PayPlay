package com.payplay.model;

import com.payplay.exception.InvalidValueException;
import com.payplay.interfaces.Authenticatable;

import java.util.Locale;

// Sisteme giriş yapan herkesin ortak özellikleri. Giriş kontrolü (Authenticatable) burada yazıldı.
public abstract class User implements Authenticatable {

    private static int nextId = 1; // yeni kullanıcıya verilecek numara

    private final int id; // numara değişmez, setter'ı yok
    private String username;
    private String password;
    private String email;
    private int wrongAttempts; // üst üste yanlış şifre sayısı

    // Numarası belli kullanıcı (dosyadan okurken)
    protected User(int id, String username, String password, String email) {
        this.id = id;
        setUsername(username);
        setPassword(password);
        setEmail(email);
        if (id >= nextId) {
            nextId = id + 1;
        }
    }

    // Yeni kullanıcı: numara otomatik verilir
    protected User(String username, String password, String email) {
        this(nextId, username, password, email);
    }

    // Kullanıcı türünün adı (Müşteri, Yönetici...)
    public abstract String getRole();

    // Kaç yanlış şifrede hesap kilitlenir
    public abstract int getMaxWrongAttempts();

    // Şifre doğru mu. final: alt sınıflar şifre kontrolünü değiştiremesin (güvenlik).
    public final boolean checkPassword(String text) {
        return password.equals(text);
    }

    // Giriş: doğruysa sayaç sıfırlanır, yanlışsa artar
    @Override
    public boolean login(String text) {
        if (isLocked()) {
            return false;
        }
        if (checkPassword(text)) {
            wrongAttempts = 0;
            return true;
        }
        wrongAttempts++;
        return false;
    }

    // Yanlış deneme sınırı dolduysa hesap kilitlidir
    @Override
    public boolean isLocked() {
        return wrongAttempts >= getMaxWrongAttempts();
    }

    // Yönetici kilidi açınca sayaç sıfırlanır
    @Override
    public void unlock() {
        wrongAttempts = 0;
    }

    // Alt sınıfların toString'inde kullanılan ortak bilgi.
    // protected: sadece alt sınıflar kullansın diye, dışarıya açık değil.
    protected String baseInfo() {
        return getRole() + " " + username + " (#" + id + ", " + email + ")";
    }

    // Kullanıcı yazısı. Alt sınıflar buna kendi bilgilerini ekler.
    @Override
    public String toString() {
        return baseInfo();
    }

    // Kullanıcı numarası (final olduğu için sadece getter)
    public int getId() {
        return id;
    }

    // Kullanıcı adı
    public String getUsername() {
        return username;
    }

    // Kullanıcı adını değiştirir: 3-20 karakter, sadece harf, rakam ve _ olabilir. Küçük harfe çevrilir.
    public void setUsername(String username) {
        if (username == null) {
            throw new InvalidValueException("Kullanıcı adı boş olamaz.");
        }
        String name = username.trim().toLowerCase(Locale.ENGLISH);
        if (name.length() < 3 || name.length() > 20) {
            throw new InvalidValueException("Kullanıcı adı 3-20 karakter olmalı.");
        }
        for (char c : name.toCharArray()) {
            if (!Character.isLetterOrDigit(c) && c != '_') {
                throw new InvalidValueException("Kullanıcı adında sadece harf, rakam ve _ olabilir.");
            }
        }
        this.username = name;
    }

    // Şifre
    public String getPassword() {
        return password;
    }

    // Şifreyi değiştirir: en az 6 karakter, | içeremez
    public void setPassword(String password) {
        if (password == null || password.length() < 6 || password.contains("|")) {
            throw new InvalidValueException("Şifre en az 6 karakter olmalı ve | içermemeli.");
        }
        this.password = password;
    }

    // E-posta
    public String getEmail() {
        return email;
    }

    // E-postayı değiştirir. @ ve ondan sonra nokta olmalı.
    public void setEmail(String email) {
        if (email == null) {
            throw new InvalidValueException("E-posta boş olamaz.");
        }
        String mail = email.trim().toLowerCase(Locale.ENGLISH);
        int at = mail.indexOf('@');
        if (at < 1 || mail.lastIndexOf('.') < at + 2 || mail.endsWith(".") || mail.contains(" ") || mail.contains("|")) {
            throw new InvalidValueException("Geçerli bir e-posta girin (ör: ad@mail.com).");
        }
        this.email = mail;
    }

    // Yanlış şifre sayısı
    public int getWrongAttempts() {
        return wrongAttempts;
    }

    // Yanlış şifre sayısını değiştirir (dosyadan okurken). Eksi olamaz.
    public void setWrongAttempts(int wrongAttempts) {
        if (wrongAttempts < 0) {
            throw new InvalidValueException("Yanlış şifre sayısı eksi olamaz.");
        }
        this.wrongAttempts = wrongAttempts;
    }
}
