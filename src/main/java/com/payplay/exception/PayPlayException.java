package com.payplay.exception;

// İş kuralı hataları için checked exception (ör: kupon geçersiz, iade süresi geçmiş).
// Exception'dan türediği için çağıran taraf yakalamak ya da throws ile iletmek zorunda.
public class PayPlayException extends Exception {

    // Hata mesajıyla oluşturur
    public PayPlayException(String message) {
        super(message);
    }
}
