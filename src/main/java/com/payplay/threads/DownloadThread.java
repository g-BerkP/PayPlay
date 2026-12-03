package com.payplay.threads;

import com.payplay.model.LibraryItem;

import java.util.function.IntConsumer;

// Oyun indirmeyi ayrı bir thread'de canlandırır (Thread sınıfından kalıtım)
public class DownloadThread extends Thread {

    private final LibraryItem item;
    private final IntConsumer progress; // yüzdeyi ekrana bildirmek için

    // İndirilecek oyun ve ilerlemenin bildirileceği yer
    public DownloadThread(LibraryItem item, IntConsumer progress) {
        super("indirme-" + item.getGame().getId());
        this.item = item;
        this.progress = progress;
    }

    // %10'luk adımlarla indirir. sleep sırasında kesilirse InterruptedException yakalanır.
    @Override
    public void run() {
        try {
            for (int percent = 10; percent <= 100; percent += 10) {
                Thread.sleep(200);
                if (percent == 100) {
                    item.setInstalled(true);
                }
                progress.accept(percent);
            }
        } catch (InterruptedException e) {
            System.out.println("İndirme yarıda kesildi.");
        }
    }
}
