package com.payplay.model;

import com.payplay.util.DateUtils;

import java.time.LocalDateTime;

// Mağaza yöneticisi
public class Admin extends User {

    private LocalDateTime lastLogin;

    // Yönetici hesabı
    public Admin(int id, String username, String password, String email) {
        super(id, username, password, email);
    }

    // Kullanıcı türü
    @Override
    public String getRole() {
        return "Yönetici";
    }

    // Yönetici 5 yanlış şifrede kilitlenir
    @Override
    public int getMaxWrongAttempts() {
        return 5;
    }

    // Üst sınıfın giriş kontrolü yapılır, başarılıysa giriş zamanı da kaydedilir
    @Override
    public boolean login(String password) {
        boolean ok = super.login(password);
        if (ok) {
            lastLogin = LocalDateTime.now();
        }
        return ok;
    }

    // Son giriş zamanı
    public LocalDateTime getLastLogin() {
        return lastLogin;
    }

    // Son giriş zamanını değiştirir
    public void setLastLogin(LocalDateTime lastLogin) {
        this.lastLogin = lastLogin;
    }

    // Ortak bilgiye son giriş zamanı eklenir
    @Override
    public String toString() {
        return baseInfo() + " | Son giriş: " + (lastLogin == null ? "-" : DateUtils.format(lastLogin));
    }
}
