package com.payplay.interfaces;

// Şifreyle giriş yapabilen hesaplar
public interface Authenticatable {

    // Şifre doğruysa true döner, yanlışsa yanlış deneme sayısını artırır
    boolean login(String password);

    // Çok fazla yanlış denemeden dolayı hesap kilitli mi
    boolean isLocked();

    // Kilidi açar
    void unlock();
}
