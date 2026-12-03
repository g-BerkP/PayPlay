package com.payplay.service;

import com.payplay.model.DigitalGame;

import java.util.Collections;
import java.util.Comparator;
import java.util.List;

// Oyun sıralama seçenekleri. Kullanıcı menüden seçer.
public class GameSorters {

    public static final String[] OPTIONS = {"İsme göre (A-Z)", "Fiyata göre (ucuzdan pahalıya)", "Çıkış tarihine göre (yeniden eskiye)"};

    // Fiyata göre sıralama: anonim iç sınıf ile yazılmış Comparator
    public static final Comparator<DigitalGame> BY_PRICE = new Comparator<DigitalGame>() {
        // Ucuz oyun önce gelir
        @Override
        public int compare(DigitalGame a, DigitalGame b) {
            return Double.compare(a.getFinalPrice(), b.getFinalPrice());
        }
    };

    // Çıkış tarihine göre sıralama (yeni oyun önce): lambda ile yazılmış Comparator
    public static final Comparator<DigitalGame> BY_DATE = (a, b) -> b.getReleaseDate().compareTo(a.getReleaseDate());

    // Listeyi seçime göre sıralar. 0: isim (Game.compareTo), 1: fiyat, 2: tarih
    public static void sort(List<DigitalGame> games, int choice) {
        if (choice == 1) {
            games.sort(BY_PRICE);
        } else if (choice == 2) {
            games.sort(BY_DATE);
        } else {
            Collections.sort(games); // doğal sıralama: Comparable
        }
    }
}
