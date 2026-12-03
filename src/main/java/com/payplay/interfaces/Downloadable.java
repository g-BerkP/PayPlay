package com.payplay.interfaces;

// İndirilebilen ürünler
public interface Downloadable {

    // Dosya boyutu (MB)
    long getSizeMb();

    // Verilen internet hızında (Mbps) indirme kaç saniye sürer
    long getDownloadSeconds(int speedMbps);

    // Kurulacağı klasör
    String getInstallFolder();
}
