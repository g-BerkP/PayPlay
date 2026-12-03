package com.payplay.interfaces;

import java.util.List;

// Oynanabilen ürünler
public interface Playable {

    // Oyunu verilen platformda başlatır, mesaj döndürür
    String play(String platform);

    // Desteklenen platformların listesi
    List<String> getPlatformList();

    // Platform destekleniyor mu
    boolean supportsPlatform(String platform);
}
