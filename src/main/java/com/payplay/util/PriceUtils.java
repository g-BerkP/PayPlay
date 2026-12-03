package com.payplay.util;

import java.util.Locale;

// Fiyat hesaplama ve yazdırma işleri.
// final sınıf: fiyat kuralları alt sınıf yazılarak değiştirilemesin diye.
public final class PriceUtils {

    // Nesnesi oluşturulmasın, sadece static metotlar kullanılsın
    private PriceUtils() {
    }

    // Fiyattan yüzde indirim düşer (ör: 200 TL, %25 -> 150 TL)
    public static double discount(double price, int percent) {
        return round(price * (100 - percent) / 100);
    }

    // Kuruşları 2 basamağa yuvarlar. Math.round long döndürür, 100.0'a bölünce otomatik double olur (implicit)
    public static double round(double value) {
        return Math.round(value * 100) / 100.0;
    }

    // Fiyatı "149,70 TL" şeklinde yazar
    public static String format(double price) {
        return format(price, true);
    }

    // Overload: istenirse "TL" yazmadan
    public static String format(double price, boolean withTL) {
        String text = String.format(Locale.US, "%.2f", price).replace('.', ',');
        return withTL ? text + " TL" : text;
    }
}
