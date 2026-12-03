package com.payplay.interfaces;

import java.time.LocalDate;

// Fiyata indirim uygulayabilen kampanyalar
public interface Discountable {

    // İndirimli fiyatı döndürür
    double applyDiscount(double price);

    // Verilen tarihte kullanılabilir mi
    boolean isValidOn(LocalDate date);

    // İndirimin açıklaması (ör: "%10 indirim")
    String getDescription();
}
