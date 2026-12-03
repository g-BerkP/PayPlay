package com.payplay.util;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

// Tarih ve süre yazdırma işleri
public class DateUtils {

    public static final DateTimeFormatter DATE = DateTimeFormatter.ofPattern("dd.MM.yyyy");
    public static final DateTimeFormatter DATE_TIME = DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm");

    // Tarihi "03.12.2026" şeklinde yazar
    public static String format(LocalDate date) {
        return date.format(DATE);
    }

    // Overload: saatli tarih "03.12.2026 14:30"
    public static String format(LocalDateTime time) {
        return time.format(DATE_TIME);
    }

    // Dakikayı "2 sa 15 dk" şeklinde yazar
    public static String minutesText(int minutes) {
        return minutes / 60 + " sa " + minutes % 60 + " dk";
    }
}
