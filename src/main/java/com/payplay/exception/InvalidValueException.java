package com.payplay.exception;

// Setter'lara kurala aykırı değer verilince fırlatılır (ör: eksi fiyat, 1-10 dışında puan).
// RuntimeException'dan türediği için unchecked'tır.
public class InvalidValueException extends RuntimeException {

    // Hata mesajıyla oluşturur
    public InvalidValueException(String message) {
        super(message);
    }
}
