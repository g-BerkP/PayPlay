package com.payplay.model;

// Oyun türleri. Enum: tür sadece bu değerlerden biri olabilir.
public enum Genre {
    ACTION("Aksiyon"), ADVENTURE("Macera"), RPG("Rol Yapma"), STRATEGY("Strateji"), SIMULATION("Simülasyon"),
    SPORTS("Spor"), RACING("Yarış"), PLATFORM("Platform"), SANDBOX("Sandbox"), ROGUELIKE("Roguelike");

    private final String turkishName;

    // Her türün Türkçe adı
    Genre(String turkishName) {
        this.turkishName = turkishName;
    }

    // Ekranda Türkçe adı görünsün
    @Override
    public String toString() {
        return turkishName;
    }
}
