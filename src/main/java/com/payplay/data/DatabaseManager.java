package com.payplay.data;

import com.payplay.model.Customer;
import com.payplay.model.DigitalGame;
import com.payplay.model.LibraryItem;
import com.payplay.model.User;
import com.payplay.service.PayPlayStore;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

// PostgreSQL bağlantısı (JDBC). Oyunlar ve satışlar veritabanına da yazılır, SQL ile rapor alınır.
// Veritabanı yoksa program sadece dosyalarla çalışır.
public class DatabaseManager {

    private static final String URL = "jdbc:postgresql://localhost:5432/payplay";
    private static final String USER = "payplay";
    private static final String PASSWORD = "payplay";

    private boolean online;

    // Bağlanmayı dener ve tabloları oluşturur. Bağlantı finally içinde kapatılır.
    public void connect() {
        Connection connection = null;
        try {
            connection = DriverManager.getConnection(URL, USER, PASSWORD);
            Statement statement = connection.createStatement();
            statement.executeUpdate("CREATE TABLE IF NOT EXISTS games (id INT PRIMARY KEY, name VARCHAR(100), genre VARCHAR(30), price NUMERIC(10,2))");
            statement.executeUpdate("CREATE TABLE IF NOT EXISTS sales (username VARCHAR(30), game_id INT, paid NUMERIC(10,2), sale_time TIMESTAMP)");
            online = true;
        } catch (SQLException e) {
            online = false;
            System.out.println("PostgreSQL'e bağlanılamadı, sadece dosyalar kullanılacak.");
        } finally {
            if (connection != null) {
                try {
                    connection.close();
                } catch (SQLException e) {
                    System.out.println("Bağlantı kapatılamadı.");
                }
            }
        }
    }

    // Oyunları ve satışları tablolara yazar. Önce eski kayıtlar silinir. Hepsi tek işlem (transaction).
    public void saveAll() {
        if (!online) {
            return;
        }
        PayPlayStore store = PayPlayStore.getInstance();
        try (Connection connection = DriverManager.getConnection(URL, USER, PASSWORD)) {
            connection.setAutoCommit(false); // ya hepsi yazılır ya hiçbiri
            connection.createStatement().executeUpdate("DELETE FROM sales");
            connection.createStatement().executeUpdate("DELETE FROM games");
            PreparedStatement gameInsert = connection.prepareStatement("INSERT INTO games VALUES (?, ?, ?, ?)");
            for (DigitalGame game : store.getCatalog().getAll()) {
                gameInsert.setInt(1, game.getId());
                gameInsert.setString(2, game.getName());
                gameInsert.setString(3, game.getGenre().toString());
                gameInsert.setDouble(4, game.getFinalPrice());
                gameInsert.executeUpdate();
            }
            PreparedStatement saleInsert = connection.prepareStatement("INSERT INTO sales VALUES (?, ?, ?, ?)");
            for (User user : store.getUsers().values()) {
                if (user instanceof Customer) {
                    for (LibraryItem item : ((Customer) user).getLibrary()) {
                        saleInsert.setString(1, user.getUsername());
                        saleInsert.setInt(2, item.getGame().getId());
                        saleInsert.setDouble(3, item.getPaidPrice());
                        saleInsert.setTimestamp(4, Timestamp.valueOf(item.getPurchaseDate()));
                        saleInsert.executeUpdate();
                    }
                }
            }
            connection.commit();
        } catch (SQLException e) {
            online = false; // bağlantı koptuysa her kayıtta tekrar denenmesin
            System.out.println("Veritabanına yazılamadı: " + e.getMessage());
        }
    }

    // SQL ile en çok satan 5 oyun (JOIN + GROUP BY)
    public List<String> getTopSellers() throws SQLException {
        String sql = "SELECT g.name, COUNT(*) AS adet, SUM(s.paid) AS ciro FROM sales s JOIN games g ON g.id = s.game_id "
                + "GROUP BY g.name ORDER BY adet DESC, ciro DESC LIMIT 5";
        List<String> rows = new ArrayList<>();
        try (Connection connection = DriverManager.getConnection(URL, USER, PASSWORD);
             ResultSet result = connection.createStatement().executeQuery(sql)) {
            while (result.next()) {
                rows.add(result.getString("name") + " - " + result.getInt("adet") + " adet - " + result.getDouble("ciro") + " TL");
            }
        }
        return rows;
    }

    // Veritabanı bağlı mı
    public boolean isOnline() {
        return online;
    }
}
