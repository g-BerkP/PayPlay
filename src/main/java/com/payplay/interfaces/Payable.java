package com.payplay.interfaces;

import com.payplay.exception.PayPlayException;

// Ödeme alınabilen yöntemler
public interface Payable {

    // Ödemeyi yapar, komisyon dahil çekilen tutarı döndürür
    double pay(double amount) throws PayPlayException;

    // Tutar için alınacak komisyon
    double getFee(double amount);

    // Ödeme yönteminin kısa açıklaması
    String getSummary();
}
