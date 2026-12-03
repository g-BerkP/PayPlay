package com.payplay.app;

import com.payplay.gui.PayPlayFx;
import javafx.application.Application;

// Programın başladığı ana sınıf
public class PayPlayApp {

    // Parametresiz çalışınca JavaFX ekranı, "konsol" parametresiyle konsol menüsü açılır
    public static void main(String[] args) {
        if (args.length > 0 && args[0].equalsIgnoreCase("konsol")) {
            new ConsoleApp().start();
        } else {
            Application.launch(PayPlayFx.class, args);
        }
    }
}
