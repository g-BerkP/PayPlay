package com.payplay.gui;

import com.payplay.data.DataManager;
import com.payplay.exception.InvalidValueException;
import com.payplay.exception.PayPlayException;
import com.payplay.model.Campaign;
import com.payplay.model.DigitalGame;
import com.payplay.model.Genre;
import com.payplay.model.RefundRequest;
import com.payplay.model.User;
import com.payplay.service.AdminService;
import com.payplay.service.PayPlayStore;
import com.payplay.util.DateUtils;
import com.payplay.util.PriceUtils;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.Tab;
import javafx.scene.control.TabPane;
import javafx.scene.control.TableView;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import javafx.scene.layout.VBox;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

// Yönetici ekranı: Oyunlar, İade Talepleri, Raporlar, Kuponlar ve Kullanıcılar sekmeleri
public class AdminView {

    private static final String[] MONTHS = {"Oca", "Şub", "Mar", "Nis", "May", "Haz", "Tem", "Ağu", "Eyl", "Eki", "Kas", "Ara"};

    private final PayPlayFx app;
    private final AdminService service = new AdminService();
    private final PayPlayStore store = PayPlayStore.getInstance();

    private final TableView<DigitalGame> gameTable = new TableView<>();
    private final ListView<RefundRequest> refundList = new ListView<>();
    private final GridPane salesGrid = new GridPane();
    private final Label reportLabel = new Label();
    private final TableView<Campaign> couponTable = new TableView<>();
    private final TableView<User> userTable = new TableView<>();

    // Ekranı açan uygulama
    public AdminView(PayPlayFx app) {
        this.app = app;
    }

    // Sekmeleri ve üst çubuğu oluşturur
    public Scene createScene() {
        Button logout = new Button("Çıkış Yap");
        logout.setOnAction(e -> app.showLogin());
        BorderPane topBar = new BorderPane();
        topBar.setLeft(new Label("Yönetici Paneli   |   PostgreSQL: " + (DataManager.getDatabase().isOnline() ? "bağlı" : "bağlı değil (sadece dosya)")));
        topBar.setRight(logout);
        topBar.setPadding(new Insets(8));
        TabPane tabs = new TabPane(new Tab("Oyunlar", gamesTab()), new Tab("İade Talepleri", refundTab()),
                new Tab("Raporlar", reportTab()), new Tab("Kuponlar", couponTab()), new Tab("Kullanıcılar", userTab()));
        tabs.setTabClosingPolicy(TabPane.TabClosingPolicy.UNAVAILABLE);
        BorderPane root = new BorderPane(tabs);
        root.setTop(topBar);
        refresh();
        return new Scene(root, 1050, 620);
    }

    // Oyunlar sekmesi: liste, yeni oyun formu, fiyat güncelleme, silme
    private Pane gamesTab() {
        gameTable.getColumns().add(FxHelper.column("No", g -> String.valueOf(g.getId()), 40));
        gameTable.getColumns().add(FxHelper.column("Oyun", g -> g.getName(), 220));
        gameTable.getColumns().add(FxHelper.column("Kategori", g -> g.getCategory(), 95));
        gameTable.getColumns().add(FxHelper.column("Tür", g -> g.getGenre().toString(), 90));
        gameTable.getColumns().add(FxHelper.column("Liste fiyatı", g -> PriceUtils.format(g.getPrice()), 90));
        gameTable.getColumns().add(FxHelper.column("İndirim", g -> "%" + g.getDiscountPercent(), 60));
        gameTable.getColumns().add(FxHelper.column("Satış fiyatı", g -> g.getPriceText(), 90));

        // Yeni oyun formu
        TextField nameField = new TextField();
        nameField.setPromptText("Oyun adı");
        TextField priceField = new TextField();
        priceField.setPromptText("Fiyat (TL)");
        DatePicker datePicker = new DatePicker(LocalDate.now());
        ComboBox<Genre> genreBox = new ComboBox<>();
        genreBox.getItems().addAll(Genre.values());
        genreBox.getSelectionModel().select(0);
        ComboBox<Integer> ageBox = new ComboBox<>();
        ageBox.getItems().addAll(3, 7, 12, 16, 18);
        ageBox.getSelectionModel().select(0);
        TextField developerField = new TextField();
        developerField.setPromptText("Geliştirici");
        TextField sizeField = new TextField();
        sizeField.setPromptText("Boyut (MB)");
        FlowPane platformPane = new FlowPane(8, 6);
        List<CheckBox> platformChecks = new ArrayList<>();
        for (String platform : DigitalGame.PLATFORMS) {
            CheckBox check = new CheckBox(platform);
            platformChecks.add(check);
            platformPane.getChildren().add(check);
        }
        CheckBox earlyAccessCheck = new CheckBox("Erken erişim oyunu");
        Button addButton = new Button("Oyunu ekle");
        addButton.setOnAction(e -> {
            String platforms = "";
            for (CheckBox check : platformChecks) {
                if (check.isSelected()) {
                    platforms += (platforms.isEmpty() ? "" : ",") + check.getText();
                }
            }
            try {
                DigitalGame game = service.addGame(nameField.getText(), Double.parseDouble(priceField.getText().replace(',', '.')),
                        datePicker.getValue(), genreBox.getValue(), ageBox.getValue().byteValue(), developerField.getText(),
                        Long.parseLong(sizeField.getText().trim()), platforms, earlyAccessCheck.isSelected());
                DataManager.save();
                FxHelper.info(game.getName() + " eklendi.");
            } catch (NumberFormatException ex) {
                FxHelper.error("Fiyat ve boyut sayı olmalı.");
            } catch (PayPlayException | InvalidValueException ex) {
                FxHelper.error(ex.getMessage());
            }
            refresh();
        });
        VBox form = new VBox(6, new Label("Yeni oyun"), nameField, priceField, datePicker, genreBox, new Label("Yaş sınırı"),
                ageBox, developerField, sizeField, new Label("Platformlar"), platformPane, earlyAccessCheck, addButton);
        form.setPrefWidth(250);
        form.setPadding(new Insets(0, 0, 0, 10));

        // Seçili oyunun fiyatını güncelleme ve silme
        TextField newPriceField = new TextField();
        newPriceField.setPromptText("Yeni fiyat");
        TextField discountField = new TextField();
        discountField.setPromptText("İndirim %");
        Button updateButton = new Button("Fiyatı güncelle");
        updateButton.setOnAction(e -> {
            DigitalGame game = gameTable.getSelectionModel().getSelectedItem();
            if (game == null) {
                FxHelper.error("Önce tablodan bir oyun seçin.");
                return;
            }
            try {
                service.updatePrice(game.getId(), Double.parseDouble(newPriceField.getText().replace(',', '.')),
                        Integer.parseInt(discountField.getText().trim()));
                DataManager.save();
            } catch (NumberFormatException ex) {
                FxHelper.error("Fiyat ve indirim sayı olmalı.");
            } catch (PayPlayException | InvalidValueException ex) {
                FxHelper.error(ex.getMessage());
            }
            refresh();
        });
        Button deleteButton = new Button("Oyunu sil");
        deleteButton.setOnAction(e -> {
            DigitalGame game = gameTable.getSelectionModel().getSelectedItem();
            if (game == null || !FxHelper.confirm(game.getName() + " silinsin mi?")) {
                return;
            }
            try {
                service.deleteGame(game.getId());
                DataManager.save();
            } catch (PayPlayException ex) {
                FxHelper.error(ex.getMessage());
            }
            refresh();
        });
        HBox bottom = new HBox(8, newPriceField, discountField, updateButton, deleteButton);
        bottom.setPadding(new Insets(10, 0, 0, 0));

        BorderPane pane = new BorderPane(gameTable);
        pane.setRight(form);
        pane.setBottom(bottom);
        pane.setPadding(new Insets(10));
        return pane;
    }

    // İade talepleri sekmesi
    private Pane refundTab() {
        Button approveButton = new Button("Onayla");
        approveButton.setOnAction(e -> processRefund(true));
        Button rejectButton = new Button("Reddet");
        rejectButton.setOnAction(e -> processRefund(false));
        VBox box = new VBox(10, new Label("Bekleyen talepler (ilk gelen en üstte)"), refundList, new HBox(8, approveButton, rejectButton));
        box.setPadding(new Insets(10));
        return box;
    }

    // Seçili talebi onaylar ya da reddeder
    private void processRefund(boolean approve) {
        RefundRequest request = refundList.getSelectionModel().getSelectedItem();
        if (request == null) {
            FxHelper.error("Önce bir talep seçin.");
            return;
        }
        try {
            service.processRefund(request, approve);
            FxHelper.info(approve ? "İade onaylandı, para müşterinin bakiyesine döndü." : "Talep reddedildi.");
        } catch (PayPlayException ex) {
            FxHelper.error(ex.getMessage());
        } catch (Exception ex) { // beklenmeyen hata (ör: bakiye üst sınırı aşıldı)
            FxHelper.error("İade yapılamadı: " + ex.getMessage());
        }
        DataManager.save();
        refresh();
    }

    // Raporlar sekmesi: tür x ay satış tablosu, ciro, en çok satan, SQL raporu
    private Pane reportTab() {
        salesGrid.setHgap(12);
        salesGrid.setVgap(4);
        TextArea sqlArea = new TextArea();
        sqlArea.setEditable(false);
        sqlArea.setPrefRowCount(6);
        Button sqlButton = new Button("PostgreSQL raporu (JOIN + GROUP BY)");
        sqlButton.setOnAction(e -> {
            try {
                List<String> rows = DataManager.getDatabase().getTopSellers();
                sqlArea.setText(rows.isEmpty() ? "Henüz satış yok." : String.join("\n", rows));
            } catch (SQLException ex) {
                sqlArea.setText("Veritabanına bağlanılamadı: " + ex.getMessage());
            }
        });
        VBox box = new VBox(10, new Label(LocalDate.now().getYear() + " yılı satışları (TL) - satır: tür, sütun: ay"),
                salesGrid, reportLabel, sqlButton, sqlArea);
        box.setPadding(new Insets(10));
        return box;
    }

    // Satış tablosunu 2 boyutlu diziden doldurur
    private void fillSalesGrid() {
        salesGrid.getChildren().clear();
        double[][] table = service.getSalesTable(LocalDate.now().getYear());
        Genre[] genres = Genre.values();
        for (int month = 0; month < MONTHS.length; month++) {
            salesGrid.add(new Label(MONTHS[month]), month + 1, 0);
        }
        for (int row = 0; row < table.length; row++) {
            salesGrid.add(new Label(genres[row].toString()), 0, row + 1);
            for (int month = 0; month < table[row].length; month++) {
                String text = table[row][month] == 0 ? "-" : PriceUtils.format(table[row][month], false);
                salesGrid.add(new Label(text), month + 1, row + 1);
            }
        }
        String best = service.getBestSeller();
        reportLabel.setText("Toplam ciro: " + PriceUtils.format(service.getTotalRevenue())
                + "\nEn çok satan: " + (best == null ? "-" : best)
                + "\nSatış adetleri: " + service.getSalesCounts());
    }

    // Kuponlar sekmesi: liste ve yeni kupon formu
    private Pane couponTab() {
        couponTable.getColumns().add(FxHelper.column("Kod", c -> c.getCode(), 120));
        couponTable.getColumns().add(FxHelper.column("İndirim", c -> c.getDescription(), 120));
        couponTable.getColumns().add(FxHelper.column("Son gün", c -> DateUtils.format(c.getEndDate()), 100));
        couponTable.getColumns().add(FxHelper.column("Kullanım", c -> c.getUsedCount() + " / " + c.getUsageLimit(), 90));
        couponTable.getColumns().add(FxHelper.column("Durum", c -> c.isValidOn(LocalDate.now()) ? "Geçerli" : "Geçersiz", 90));

        TextField codeField = new TextField();
        codeField.setPromptText("Kod (ör: KIS2027)");
        TextField percentField = new TextField();
        percentField.setPromptText("Yüzde (1-90)");
        TextField limitField = new TextField();
        limitField.setPromptText("Kullanım limiti");
        DatePicker endPicker = new DatePicker(LocalDate.now().plusMonths(1));
        Button createButton = new Button("Kupon oluştur");
        createButton.setOnAction(e -> {
            try {
                service.createCoupon(codeField.getText(), Integer.parseInt(percentField.getText().trim()), endPicker.getValue(),
                        Integer.parseInt(limitField.getText().trim()));
                DataManager.save();
            } catch (NumberFormatException ex) {
                FxHelper.error("Yüzde ve limit tam sayı olmalı.");
            } catch (PayPlayException | InvalidValueException ex) {
                FxHelper.error(ex.getMessage());
            }
            refresh();
        });
        HBox form = new HBox(8, codeField, percentField, limitField, endPicker, createButton);
        form.setPadding(new Insets(10, 0, 0, 0));
        BorderPane pane = new BorderPane(couponTable);
        pane.setBottom(form);
        pane.setPadding(new Insets(10));
        return pane;
    }

    // Kullanıcılar sekmesi. Müşteri, premium müşteri ve yönetici aynı listede (List<User>);
    // getRole() ve toString() her alt sınıfta farklı çalışır.
    private Pane userTab() {
        userTable.getColumns().add(FxHelper.column("No", u -> String.valueOf(u.getId()), 40));
        userTable.getColumns().add(FxHelper.column("Kullanıcı", u -> u.getUsername(), 110));
        userTable.getColumns().add(FxHelper.column("Rol", u -> u.getRole(), 120));
        userTable.getColumns().add(FxHelper.column("Durum", u -> u.isLocked() ? "Kilitli" : "Açık", 70));
        userTable.getColumns().add(FxHelper.column("Bilgi", u -> u.toString(), 640));
        Button unlockButton = new Button("Kilidi aç");
        unlockButton.setOnAction(e -> {
            User user = userTable.getSelectionModel().getSelectedItem();
            if (user == null) {
                FxHelper.error("Önce bir kullanıcı seçin.");
                return;
            }
            try {
                service.unlockUser(user.getUsername());
                DataManager.save();
            } catch (PayPlayException ex) {
                FxHelper.error(ex.getMessage());
            }
            refresh();
        });
        VBox box = new VBox(10, userTable, unlockButton);
        box.setPadding(new Insets(10));
        return box;
    }

    // Bütün sekmeleri günceller
    private void refresh() {
        gameTable.getItems().setAll(store.getCatalog().getAll());
        refundList.getItems().setAll(store.getRefunds());
        fillSalesGrid();
        couponTable.getItems().setAll(store.getCoupons().values());
        List<User> users = new ArrayList<>(store.getUsers().values());
        userTable.getItems().setAll(users);
        userTable.refresh();
    }
}
