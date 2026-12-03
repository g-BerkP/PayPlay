package com.payplay.threads;

import com.payplay.data.DataManager;

// Dakikada bir verileri kaydeden görev (Runnable arayüzü ile thread)
public class AutoSaveTask implements Runnable {

    public static final int INTERVAL_MS = 60000;

    // Program kapanana kadar dakikada bir kaydeder. Kapanırken interrupt ile uyandırılıp durdurulur.
    @Override
    public void run() {
        while (true) {
            try {
                Thread.sleep(INTERVAL_MS);
            } catch (InterruptedException e) {
                break; // program kapanıyor
            }
            DataManager.save();
        }
    }
}
