package com.payplay.data;

import com.payplay.exception.InvalidValueException;
import com.payplay.model.Admin;
import com.payplay.model.Campaign;
import com.payplay.model.Customer;
import com.payplay.model.DigitalGame;
import com.payplay.model.Game;
import com.payplay.model.Genre;
import com.payplay.model.LibraryItem;
import com.payplay.model.PercentageDiscount;
import com.payplay.model.PremiumCustomer;
import com.payplay.model.RefundRequest;
import com.payplay.model.Review;
import com.payplay.model.User;
import com.payplay.service.PayPlayStore;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Scanner;
import java.util.function.Consumer;

// Verileri data klasöründeki .txt dosyalarına yazar ve okur. Her satır bir kayıt, alanlar | ile ayrılır.
public class FileManager {

    public static final String FOLDER = "data"; // göreli yol: proje klasörünün içindeki data

    private final PayPlayStore store = PayPlayStore.getInstance();

    // Dosyanın yolu. File.separator: Windows'ta \, macOS/Linux'ta /
    private File getFile(String name) {
        return new File(FOLDER + File.separator + name);
    }

    // Dosyanın satırlarını okur (BufferedReader + FileReader). try-with-resources dosyayı otomatik kapatır.
    private List<String[]> readLines(String fileName) throws IOException {
        List<String[]> rows = new ArrayList<>();
        File file = getFile(fileName);
        if (!file.exists()) {
            return rows;
        }
        try (BufferedReader reader = new BufferedReader(new FileReader(file, StandardCharsets.UTF_8))) {
            String line;
            while ((line = reader.readLine()) != null) {
                if (line.isBlank() || line.startsWith("#")) {
                    continue; // boş ve açıklama satırlarını atla
                }
                rows.add(line.split("\\|", -1));
            }
        }
        return rows;
    }

    // Her satırı verilen işlemle nesneye çevirir. Bozuk satır atlanır, program çökmez.
    private void load(String fileName, Consumer<String[]> rowReader) throws IOException {
        for (String[] f : readLines(fileName)) {
            try {
                rowReader.accept(f);
            } catch (RuntimeException e) { // NumberFormatException, DateTimeParseException, ArrayIndexOutOfBounds...
                System.out.println(fileName + ": hatalı satır atlandı (" + e.getMessage() + ")");
            }
        }
    }

    // Program açılırken bütün dosyaları okur. Hiç kullanıcı yoksa varsayılan yöneticiyi ekler.
    public void loadAll() throws IOException {
        load("games.txt", f -> store.getCatalog().add(new DigitalGame(Integer.parseInt(f[0]), f[1],
                Double.parseDouble(f[3]), LocalDate.parse(f[4]), Genre.valueOf(f[2]), Byte.parseByte(f[6]), f[5],
                Float.parseFloat(f[7]), Long.parseLong(f[8]), f[9], Integer.parseInt(f[10]), Boolean.parseBoolean(f[11]))));
        load("users.txt", f -> store.addUser(readUser(f)));
        load("library.txt", f -> findCustomer(f[0]).getLibrary().add(new LibraryItem(findGame(f[1]),
                LocalDateTime.parse(f[2]), Double.parseDouble(f[3]), Integer.parseInt(f[4]), Boolean.parseBoolean(f[5]))));
        load("wishlist.txt", f -> findCustomer(f[0]).getWishlist().add(findGame(f[1])));
        load("coupons.txt", f -> store.getCoupons().put(f[0], new PercentageDiscount(f[0], LocalDate.parse(f[1]),
                Integer.parseInt(f[2]), Integer.parseInt(f[3]), Integer.parseInt(f[4]))));
        load("refunds.txt", f -> store.getRefunds().add(new RefundRequest(f[0], Integer.parseInt(f[1]),
                Double.parseDouble(f[2]), f[3], LocalDateTime.parse(f[4]))));
        loadReviews();
        if (store.getUsers().isEmpty()) {
            store.addUser(new Admin(1, "admin", "admin123", "admin@payplay.com"));
        }
    }

    // users.txt satırından türüne göre kullanıcı nesnesi oluşturur
    private User readUser(String[] f) {
        User user;
        switch (f[0]) {
            case "ADMIN":
                user = new Admin(Integer.parseInt(f[1]), f[2], f[3], f[4]);
                break;
            case "CUSTOMER":
                user = new Customer(Integer.parseInt(f[1]), f[2], f[3], f[4], Double.parseDouble(f[5]));
                break;
            case "PREMIUM":
                user = new PremiumCustomer(Integer.parseInt(f[1]), f[2], f[3], f[4], Double.parseDouble(f[5]), LocalDate.parse(f[6]));
                break;
            default:
                throw new InvalidValueException("bilinmeyen kullanıcı türü " + f[0]);
        }
        user.setWrongAttempts(Integer.parseInt(f[7])); // kilitli hesap program kapanınca açılmasın
        return user;
    }

    // Yorumlar Scanner(File) ile okunur. hasNextLine ile dosya sonu kontrol edilir.
    private void loadReviews() throws IOException {
        File file = getFile("reviews.txt");
        if (!file.exists()) {
            return;
        }
        try (Scanner scanner = new Scanner(file, StandardCharsets.UTF_8)) {
            while (scanner.hasNextLine()) {
                String line = scanner.nextLine();
                if (line.isBlank() || line.startsWith("#")) {
                    continue;
                }
                String[] f = line.split("\\|", -1);
                try {
                    store.addReview(new Review(Integer.parseInt(f[0]), f[1], Integer.parseInt(f[2]), f[3], LocalDate.parse(f[4])));
                } catch (RuntimeException e) {
                    System.out.println("reviews.txt: hatalı satır atlandı (" + e.getMessage() + ")");
                }
            }
        }
    }

    // Dosyadaki kullanıcı adından müşteriyi bulur
    private Customer findCustomer(String username) {
        User user = store.findUser(username);
        if (!(user instanceof Customer)) {
            throw new InvalidValueException("müşteri yok: " + username);
        }
        return (Customer) user;
    }

    // Dosyadaki numaradan oyunu bulur
    private DigitalGame findGame(String id) {
        DigitalGame game = store.getCatalog().get(Integer.parseInt(id));
        if (game == null) {
            throw new InvalidValueException("oyun yok: " + id);
        }
        return game;
    }

    // Bütün verileri dosyalara yazar
    public void saveAll() throws IOException {
        List<String> games = new ArrayList<>();
        for (DigitalGame g : store.getCatalog().getAll()) {
            games.add(join(g.getId(), g.getName(), g.getGenre().name(), g.getPrice(), g.getReleaseDate(), g.getDeveloper(),
                    g.getAgeLimit(), g.getRating(), g.getSizeMb(), g.getPlatforms(), g.getDiscountPercent(), g.isEarlyAccess()));
        }
        writeLines("games.txt", "no|ad|tür|fiyat|çıkış|geliştirici|yaş|puan|boyutMB|platformlar|indirim|erkenErişim", games);

        List<String> users = new ArrayList<>();
        List<String> library = new ArrayList<>();
        List<String> wishlist = new ArrayList<>();
        for (User u : store.getUsers().values()) {
            if (u instanceof Customer) {
                Customer c = (Customer) u;
                boolean premium = c instanceof PremiumCustomer;
                String end = premium ? ((PremiumCustomer) c).getPremiumEnd().toString() : "-";
                users.add(join(premium ? "PREMIUM" : "CUSTOMER", c.getId(), c.getUsername(), c.getPassword(), c.getEmail(),
                        c.getBalance(), end, c.getWrongAttempts()));
                for (LibraryItem i : c.getLibrary()) {
                    library.add(join(c.getUsername(), i.getGame().getId(), i.getPurchaseDate(), i.getPaidPrice(),
                            i.getPlayMinutes(), i.isInstalled()));
                }
                for (Game g : c.getWishlist()) {
                    wishlist.add(join(c.getUsername(), g.getId()));
                }
            } else {
                // tek yönetici var, kilidini açacak başka biri olmadığı için yönetici kilidi kaydedilmez
                users.add(join("ADMIN", u.getId(), u.getUsername(), u.getPassword(), u.getEmail(), 0, "-", 0));
            }
        }
        writeLines("users.txt", "tür|no|kullanıcıAdı|şifre|eposta|bakiye|premiumBitiş|yanlışŞifre", users);
        writeLines("library.txt", "kullanıcı|oyunNo|alışZamanı|ödenen|oynamaDk|kurulu", library);
        writeLines("wishlist.txt", "kullanıcı|oyunNo", wishlist);

        List<String> reviews = new ArrayList<>();
        for (Map.Entry<Integer, List<Review>> entry : store.getReviews().entrySet()) {
            for (Review r : entry.getValue()) {
                reviews.add(join(entry.getKey(), r.getUsername(), r.getScore(), r.getComment(), r.getDate()));
            }
        }
        writeLines("reviews.txt", "oyunNo|kullanıcı|puan|yorum|tarih", reviews);

        List<String> coupons = new ArrayList<>();
        for (Campaign c : store.getCoupons().values()) {
            coupons.add(join(c.getCode(), c.getEndDate(), c.getUsageLimit(), c.getUsedCount(), ((PercentageDiscount) c).getPercent()));
        }
        writeLines("coupons.txt", "kod|bitiş|limit|kullanılan|yüzde", coupons);

        List<String> refunds = new ArrayList<>();
        for (RefundRequest r : store.getRefunds()) {
            refunds.add(join(r.getUsername(), r.getGameId(), r.getAmount(), r.getReason(), r.getDate()));
        }
        writeLines("refunds.txt", "kullanıcı|oyunNo|tutar|sebep|tarih", refunds);
    }

    // Satırları dosyaya yazar (FileWriter + BufferedWriter). İlk satır açıklamadır.
    private void writeLines(String fileName, String header, List<String> lines) throws IOException {
        new File(FOLDER).mkdirs();
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(getFile(fileName), StandardCharsets.UTF_8))) {
            writer.write("# " + header);
            writer.newLine();
            for (String line : lines) {
                writer.write(line);
                writer.newLine();
            }
        }
    }

    // Değerleri aralarına | koyarak tek satır yapar
    private String join(Object... values) {
        String line = "";
        for (int i = 0; i < values.length; i++) {
            line += (i == 0 ? "" : "|") + values[i];
        }
        return line;
    }
}
