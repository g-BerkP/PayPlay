package com.payplay.gui;

import javafx.beans.property.SimpleStringProperty;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TextField;

import java.util.function.Function;

// JavaFX ekranlarında tekrar eden küçük işler.
// Paket içi (erişim belirteci yok): sadece gui paketindeki ekranlar kullanır, dışarıya gerek yok.
class FxHelper {

    // Bilgi penceresi gösterir
    static void info(String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION, message);
        alert.setHeaderText(null);
        alert.showAndWait();
    }

    // Hata penceresi gösterir
    static void error(String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR, message);
        alert.setHeaderText(null);
        alert.showAndWait();
    }

    // Evet/hayır sorar, Tamam'a basılırsa true
    static boolean confirm(String message) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION, message);
        alert.setHeaderText(null);
        return alert.showAndWait().orElse(ButtonType.CANCEL) == ButtonType.OK;
    }

    // Tablo sütunu oluşturur. getter: satırdaki nesneden gösterilecek yazıyı alır (generic metot)
    static <T> TableColumn<T, String> column(String title, Function<T, String> getter, double width) {
        TableColumn<T, String> column = new TableColumn<>(title);
        column.setCellValueFactory(data -> new SimpleStringProperty(getter.apply(data.getValue())));
        column.setPrefWidth(width);
        return column;
    }

    // Kutudaki sayıyı okur. Boşsa null. Sayı değilse NumberFormatException fırlar.
    static Double readDouble(TextField field) {
        String text = field.getText().trim().replace(',', '.');
        return text.isEmpty() ? null : Double.valueOf(text);
    }
}
