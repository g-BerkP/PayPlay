package com.payplay.data;

import com.payplay.service.PayPlayStore;

import java.io.IOException;

// Verileri yükleme ve kaydetme. Dosyalar zorunlu, PostgreSQL bağlıysa ona da yazılır.
public class DataManager {

    private static final FileManager FILES = new FileManager();
    private static final DatabaseManager DATABASE = new DatabaseManager();

    // Program açılırken: dosyalar okunur, veritabanına bağlanılıp veriler oraya da yazılır.
    // Dosyalar okunamazsa kaydetmiyoruz, yoksa eksik veri dosyaların üzerine yazılırdı.
    public static void load() {
        DATABASE.connect();
        try {
            FILES.loadAll();
            DATABASE.saveAll();
        } catch (IOException e) {
            System.out.println("Dosyalar okunamadı: " + e.getMessage());
        }
    }

    // Verileri kaydeder. synchronized: otomatik kayıt thread'i ile kullanıcı işlemleri aynı anda listeye dokunmasın.
    public static void save() {
        synchronized (PayPlayStore.getInstance()) {
            try {
                FILES.saveAll();
            } catch (IOException e) {
                System.out.println("Dosyaya yazılamadı: " + e.getMessage());
            }
            DATABASE.saveAll();
        }
    }

    // Veritabanı nesnesi (SQL raporu için)
    public static DatabaseManager getDatabase() {
        return DATABASE;
    }
}
