package com.payplay.util;

import java.util.InputMismatchException;
import java.util.Scanner;

// Konsoldan Scanner ile okuma. Hatalı girişte program kapanmaz, uyarıp tekrar sorar.
public class InputHelper {

    private final Scanner scanner;

    // Kullanılacak Scanner'ı alır
    public InputHelper(Scanner scanner) {
        this.scanner = scanner;
    }

    // min-max arasında tam sayı okur. Harf girilirse InputMismatchException yakalanır.
    public int readInt(String message, int min, int max) {
        while (true) {
            System.out.print(message);
            try {
                int value = scanner.nextInt();
                scanner.nextLine();
                if (value < min || value > max) {
                    System.out.println("Lütfen " + min + " ile " + max + " arasında bir sayı girin.");
                    continue;
                }
                return value;
            } catch (InputMismatchException e) {
                scanner.nextLine(); // hatalı satırı atla
                System.out.println("Hatalı giriş! Sayı girmelisiniz.");
            }
        }
    }

    // Overload: 1 ve üstü tam sayı okur
    public int readInt(String message) {
        return readInt(message, 1, Integer.MAX_VALUE);
    }

    // min-max arasında ondalıklı sayı okur. Virgül de kabul edilir. Hatalıysa NumberFormatException yakalanır.
    public double readDouble(String message, double min, double max) {
        while (true) {
            String text = readText(message).replace(',', '.');
            try {
                double value = Double.parseDouble(text);
                if (value >= min && value <= max) {
                    return value;
                }
                System.out.println("Lütfen " + min + " ile " + max + " arasında bir değer girin.");
            } catch (NumberFormatException e) {
                System.out.println("Hatalı giriş! Örnek: 150 ya da 99,90");
            }
        }
    }

    // Bir satır yazı okur
    public String readText(String message) {
        System.out.print(message);
        return scanner.nextLine().trim();
    }

    // E/H sorusu sorar. do-while: geçerli cevap gelene kadar tekrar sorar.
    public boolean askYesNo(String message) {
        char answer;
        do {
            String text = readText(message + " (E/H): ").toUpperCase();
            answer = text.isEmpty() ? ' ' : text.charAt(0);
            if (answer != 'E' && answer != 'H') {
                System.out.println("Hatalı giriş! E ya da H yazın.");
            }
        } while (answer != 'E' && answer != 'H');
        return answer == 'E';
    }
}
