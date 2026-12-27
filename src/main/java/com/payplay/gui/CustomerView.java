package com.payplay.gui;

import com.payplay.data.DataManager;
import com.payplay.exception.InsufficientBalanceException;
import com.payplay.exception.InvalidValueException;
import com.payplay.exception.PayPlayException;
import com.payplay.interfaces.Payable;
import com.payplay.model.CreditCardPayment;
import com.payplay.model.Customer;
import com.payplay.model.DigitalGame;
import com.payplay.model.Game;
import com.payplay.model.Genre;
import com.payplay.model.LibraryItem;
import com.payplay.model.PremiumCustomer;
import com.payplay.model.Review;
import com.payplay.service.GameSorters;
import com.payplay.service.PayPlayStore;
import com.payplay.service.StoreService;
import com.payplay.threads.DownloadThread;
import com.payplay.util.DateUtils;
import com.payplay.util.ListUtils;
import com.payplay.util.PriceUtils;
import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.ProgressBar;
import javafx.scene.control.Separator;
import javafx.scene.control.Spinner;
import javafx.scene.control.Tab;
import javafx.scene.control.TabPane;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import javafx.scene.layout.VBox;

import java.util.List;

// Müşteri ekranı: Mağaza, Kütüphanem, İstek Listem, Yorumlar ve Hesabım sekmeleri
public class CustomerView {

    private final PayPlayFx app;
    private final StoreService service = new StoreService();
    private Customer customer;

    private final Label topLabel = new Label();
    private final TableView<DigitalGame> gameTable = new TableView<>();
    private final TextField searchField = new TextField();
    private final ComboBox<String> genreBox = new ComboBox<>();
    private final ComboBox<String> categoryBox = new ComboBox<>();
    private final TextField minField = new TextField();
    private final TextField maxField = new TextField();
    private final ComboBox<String> sortBox = new ComboBox<>();
    private final TableView<LibraryItem> libraryTable = new TableView<>();
    private final ListView<Game> wishlistView = new ListView<>();
    private final Label wishlistTotal = new Label();
    private final ComboBox<DigitalGame> reviewGameBox = new ComboBox<>();
    private final ListView<String> reviewList = new ListView<>();
    private final Label accountLabel = new Label();

    // Ekranı açan uygulama ve giriş yapan müşteri
    public CustomerView(PayPlayFx app, Customer customer) {
        this.app = app;
        this.customer = customer;
    }

    // Sekmeleri ve üst çubuğu oluşturur
    public Scene createScene() {
        Button logout = new Button("Çıkış Yap");
        logout.setOnAction(e -> app.showLogin());
        BorderPane topBar = new BorderPane();
        topBar.setLeft(topLabel);
        topBar.setRight(logout);
        topBar.setPadding(new Insets(8));
        TabPane tabs = new TabPane(new Tab("Mağaza", storeTab()), new Tab("Kütüphanem", libraryTab()),
                new Tab("İstek Listem", wishlistTab()), new Tab("Yorumlar", reviewTab()), new Tab("Hesabım", accountTab()));
        tabs.setTabClosingPolicy(TabPane.TabClosingPolicy.UNAVAILABLE);
        BorderPane root = new BorderPane(tabs);
        root.setTop(topBar);
        refresh();
        return new Scene(root, 1050, 620);
    }

    // Mağaza sekmesi: arama, kategori, tür ve fiyat filtresi, sıralama, satın alma
    private Pane storeTab() {
        searchField.setPromptText("Oyun adı");
        genreBox.getItems().add("Tüm türler");
        for (Genre genre : Genre.values()) {
            genreBox.getItems().add(genre.toString());
        }
        genreBox.getSelectionModel().select(0);
        categoryBox.getItems().addAll("Tüm kategoriler", "Dijital Oyun", "Erken Erişim");
        categoryBox.getSelectionModel().select(0);
        minField.setPromptText("En az TL");
        maxField.setPromptText("En çok TL");
        minField.setPrefWidth(80);
        maxField.setPrefWidth(80);
        sortBox.getItems().addAll(GameSorters.OPTIONS);
        sortBox.getSelectionModel().select(0);
        sortBox.setOnAction(e -> refreshGames());
        Button filterButton = new Button("Filtrele");
        filterButton.setOnAction(e -> refreshGames());
        HBox filters = new HBox(8, searchField, categoryBox, genreBox, minField, maxField, filterButton, new Label("Sırala:"), sortBox);

        gameTable.getColumns().add(FxHelper.column("No", g -> String.valueOf(g.getId()), 40));
        gameTable.getColumns().add(FxHelper.column("Oyun", g -> g.getName(), 230));
        gameTable.getColumns().add(FxHelper.column("Tür", g -> g.getGenre().toString(), 90));
        gameTable.getColumns().add(FxHelper.column("Platformlar", g -> g.getPlatformText(), 200));
        gameTable.getColumns().add(FxHelper.column("Fiyat", g -> g.getPriceText(), 90));
        gameTable.getColumns().add(FxHelper.column("İndirim", g -> g.getDiscountPercent() > 0 ? "%" + g.getDiscountPercent() : "", 60));
        gameTable.getColumns().add(FxHelper.column("Puan", g -> String.valueOf(g.getRating()), 50));

        Label detail = new Label("Bir oyun seçin.");
        detail.setWrapText(true);
        gameTable.getSelectionModel().selectedItemProperty().addListener((obs, old, game) -> {
            if (game != null) {
                detail.setText(gameDetail(game));
            }
        });
        TextField couponField = new TextField();
        couponField.setPromptText("Kupon kodu (isteğe bağlı)");
        Button buyButton = new Button("Satın Al");
        buyButton.setOnAction(e -> buySelectedGame(couponField));
        Button wishButton = new Button("İstek listesine ekle");
        wishButton.setOnAction(e -> {
            DigitalGame game = gameTable.getSelectionModel().getSelectedItem();
            if (game == null) {
                FxHelper.error("Önce bir oyun seçin.");
                return;
            }
            try {
                service.addToWishlist(customer, game.getId());
                DataManager.save();
                FxHelper.info(game.getName() + " istek listenize eklendi.");
            } catch (PayPlayException ex) {
                FxHelper.error(ex.getMessage());
            }
            refresh();
        });
        VBox right = new VBox(10, detail, new Separator(), couponField, buyButton, wishButton);
        right.setPrefWidth(250);
        right.setPadding(new Insets(0, 0, 0, 10));

        BorderPane pane = new BorderPane(gameTable);
        pane.setTop(filters);
        pane.setRight(right);
        BorderPane.setMargin(filters, new Insets(0, 0, 10, 0));
        pane.setPadding(new Insets(10));
        return pane;
    }

    // Seçili oyunun bilgileri
    private String gameDetail(DigitalGame game) {
        String text = game.getName() + (game.isNewRelease() ? "  [YENİ]" : "")
                + "\n" + game.getCategory() + " / " + game.getGenre()
                + "\nGeliştirici: " + game.getDeveloper()
                + "\nÇıkış yılı: " + game.getReleaseYear() + "   Yaş: " + game.getAgeLimit() + "+"
                + "\nBoyut: " + game.getSizeMb() + " MB (" + game.getDeliveryType() + ")"
                + "\n\nSize özel fiyat: " + PriceUtils.format(service.calculatePrice(customer, game, null));
        return customer.ownsGame(game) ? text + "\n(Kütüphanenizde var)" : text;
    }

    // Seçili oyunu bakiyeden satın alır
    private void buySelectedGame(TextField couponField) {
        DigitalGame game = gameTable.getSelectionModel().getSelectedItem();
        if (game == null) {
            FxHelper.error("Önce bir oyun seçin.");
            return;
        }
        if (!FxHelper.confirm(game.getName() + " satın alınsın mı?")) {
            return;
        }
        try {
            LibraryItem item = service.buyGame(customer, game.getId(), couponField.getText());
            DataManager.save();
            couponField.clear();
            FxHelper.info(game.getName() + " kütüphanenize eklendi. Ödenen: " + PriceUtils.format(item.getPaidPrice()));
        } catch (InsufficientBalanceException ex) {
            FxHelper.error(ex.getMessage() + "\nEksik: " + PriceUtils.format(ex.getMissing()) + "\nHesabım sekmesinden bakiye yükleyebilirsiniz.");
        } catch (PayPlayException ex) {
            FxHelper.error(ex.getMessage());
        }
        refresh();
    }

    // Filtrelere ve sıralamaya göre oyun tablosunu doldurur
    private void refreshGames() {
        int genreIndex = genreBox.getSelectionModel().getSelectedIndex();
        Genre genre = genreIndex > 0 ? Genre.values()[genreIndex - 1] : null;
        String category = categoryBox.getSelectionModel().getSelectedIndex() > 0 ? categoryBox.getValue() : null;
        try {
            List<DigitalGame> games = service.search(searchField.getText(), category, genre, FxHelper.readDouble(minField), FxHelper.readDouble(maxField));
            GameSorters.sort(games, sortBox.getSelectionModel().getSelectedIndex());
            gameTable.getItems().setAll(games);
        } catch (NumberFormatException e) {
            FxHelper.error("Fiyat kutularına sayı yazın.");
        }
    }

    // Kütüphanem sekmesi: indirme, oynama, iade talebi
    private Pane libraryTab() {
        libraryTable.getColumns().add(FxHelper.column("Oyun", i -> i.getGame().getName(), 230));
        libraryTable.getColumns().add(FxHelper.column("Alış zamanı", i -> DateUtils.format(i.getPurchaseDate()), 130));
        libraryTable.getColumns().add(FxHelper.column("Ödenen", i -> PriceUtils.format(i.getPaidPrice()), 90));
        libraryTable.getColumns().add(FxHelper.column("Oynama", i -> DateUtils.minutesText(i.getPlayMinutes()), 90));
        libraryTable.getColumns().add(FxHelper.column("Durum", i -> i.isInstalled() ? "Kurulu" : "İndirilmedi", 90));
        libraryTable.getColumns().add(FxHelper.column("İade", i -> i.canRefund() ? "Yapılabilir" : "Yapılamaz", 90));

        ProgressBar bar = new ProgressBar(0);
        Button downloadButton = new Button("İndir");
        downloadButton.setOnAction(e -> download(bar));
        ComboBox<String> platformBox = new ComboBox<>();
        platformBox.getItems().addAll(DigitalGame.PLATFORMS);
        platformBox.getSelectionModel().select(0);
        Button playButton = new Button("Oyna");
        playButton.setOnAction(e -> {
            LibraryItem item = libraryTable.getSelectionModel().getSelectedItem();
            if (item == null) {
                FxHelper.error("Önce bir oyun seçin.");
                return;
            }
            try {
                FxHelper.info(service.playGame(customer, item.getGame().getId(), platformBox.getValue()));
                DataManager.save();
            } catch (PayPlayException ex) {
                FxHelper.error(ex.getMessage());
            }
            refresh();
        });
        TextField reasonField = new TextField();
        reasonField.setPromptText("İade sebebi");
        Button refundButton = new Button("İade talebi aç");
        refundButton.setOnAction(e -> {
            LibraryItem item = libraryTable.getSelectionModel().getSelectedItem();
            if (item == null) {
                FxHelper.error("Önce bir oyun seçin.");
                return;
            }
            try {
                service.requestRefund(customer, item.getGame().getId(), reasonField.getText());
                DataManager.save();
                reasonField.clear();
                FxHelper.info("Talebiniz yöneticiye iletildi.");
            } catch (PayPlayException ex) {
                FxHelper.error(ex.getMessage());
            }
        });
        HBox buttons = new HBox(8, downloadButton, bar, new Separator(), platformBox, playButton, new Separator(), reasonField, refundButton);
        buttons.setPadding(new Insets(10, 0, 0, 0));
        BorderPane pane = new BorderPane(libraryTable);
        pane.setBottom(buttons);
        pane.setPadding(new Insets(10));
        return pane;
    }

    // Seçili oyunu arka planda DownloadThread ile indirir. Ekran Platform.runLater ile güncellenir.
    private void download(ProgressBar bar) {
        LibraryItem item = libraryTable.getSelectionModel().getSelectedItem();
        if (item == null) {
            FxHelper.error("Önce bir oyun seçin.");
            return;
        }
        if (item.isInstalled() || bar.getProgress() > 0 && bar.getProgress() < 1) { // ikinci tıklama yeni thread açmasın
            FxHelper.info(item.isInstalled() ? "Oyun zaten kurulu." : "Önce süren indirmenin bitmesini bekleyin.");
            return;
        }
        DownloadThread thread = new DownloadThread(item, percent -> Platform.runLater(() -> {
            bar.setProgress(percent / 100.0);
            if (percent == 100) {
                DataManager.save();
                refresh();
                FxHelper.info(item.getGame().getName() + " kuruldu: " + item.getGame().getInstallFolder());
            }
        }));
        bar.setProgress(0.01);
        thread.start();
    }

    // İstek listesi sekmesi
    private Pane wishlistTab() {
        Button removeButton = new Button("Listeden çıkar");
        removeButton.setOnAction(e -> {
            Game game = wishlistView.getSelectionModel().getSelectedItem();
            if (game == null) {
                FxHelper.error("Önce bir oyun seçin.");
                return;
            }
            try {
                service.removeFromWishlist(customer, game.getId());
                DataManager.save();
            } catch (PayPlayException ex) {
                FxHelper.error(ex.getMessage());
            }
            refresh();
        });
        VBox box = new VBox(10, wishlistView, wishlistTotal, removeButton);
        box.setPadding(new Insets(10));
        return box;
    }

    // Yorumlar sekmesi: oyun seçilir, yorumları görülür, puan ve yorum yazılır
    private Pane reviewTab() {
        reviewGameBox.getItems().setAll(PayPlayStore.getInstance().getCatalog().getAll());
        reviewGameBox.setOnAction(e -> showReviews());
        Spinner<Integer> scoreBox = new Spinner<>(1, 10, 8);
        TextField commentField = new TextField();
        commentField.setPromptText("Yorumunuz");
        commentField.setPrefWidth(300);
        Button sendButton = new Button("Gönder");
        sendButton.setOnAction(e -> {
            DigitalGame game = reviewGameBox.getValue();
            if (game == null) {
                FxHelper.error("Önce bir oyun seçin.");
                return;
            }
            try {
                service.addReview(customer, game.getId(), scoreBox.getValue(), commentField.getText());
                DataManager.save();
                commentField.clear();
            } catch (PayPlayException ex) {
                FxHelper.error(ex.getMessage());
            }
            showReviews();
            refresh();
        });
        HBox form = new HBox(8, new Label("Oyun:"), reviewGameBox, new Label("Puan:"), scoreBox, commentField, sendButton);
        BorderPane pane = new BorderPane(reviewList);
        pane.setTop(form);
        BorderPane.setMargin(form, new Insets(0, 0, 10, 0));
        pane.setPadding(new Insets(10));
        return pane;
    }

    // Seçili oyunun yorumlarını listeler
    private void showReviews() {
        reviewList.getItems().clear();
        DigitalGame game = reviewGameBox.getValue();
        if (game == null) {
            return;
        }
        List<Review> reviews = PayPlayStore.getInstance().getReviewsOf(game.getId());
        reviewList.getItems().add(reviews.isEmpty() ? "Henüz yorum yok."
                : "Ortalama: " + service.getAverageScore(game.getId()) + " / 10 (" + reviews.size() + " yorum)");
        for (Review review : reviews) {
            reviewList.getItems().add(review.toString());
        }
    }

    // Hesabım sekmesi: kartla bakiye yükleme ve premium üyelik
    private Pane accountTab() {
        TextField cardField = new TextField();
        cardField.setPromptText("Kart numarası (test: 4111 1111 1111 1111)");
        TextField expiryField = new TextField();
        expiryField.setPromptText("Son kullanma (AA/YYYY)");
        TextField amountField = new TextField();
        amountField.setPromptText("Tutar (10-5000 TL)");
        Button topUpButton = new Button("Bakiye yükle");
        topUpButton.setOnAction(e -> {
            try {
                Payable card = new CreditCardPayment(customer.getUsername(), cardField.getText(), CreditCardPayment.parseExpiry(expiryField.getText()));
                double charged = service.topUp(customer, card, Double.parseDouble(amountField.getText().replace(',', '.')));
                DataManager.save();
                amountField.clear();
                FxHelper.info("Bakiye yüklendi.\n" + card.getSummary() + " kartından çekilen (komisyon dahil): " + PriceUtils.format(charged));
            } catch (PayPlayException | InvalidValueException ex) {
                FxHelper.error(ex.getMessage());
            } catch (Exception ex) { // ör: tutar ya da tarih yerine harf yazılırsa NumberFormatException
                FxHelper.error("Tutar sayı, son kullanma tarihi AA/YYYY şeklinde olmalı.");
            }
            refresh();
        });
        Button premiumButton = new Button("Premium al / uzat (" + PriceUtils.format(PremiumCustomer.MONTHLY_PRICE) + " / ay)");
        premiumButton.setOnAction(e -> {
            if (!FxHelper.confirm("Bakiyenizden " + PriceUtils.format(PremiumCustomer.MONTHLY_PRICE) + " düşülecek. Onaylıyor musunuz?")) {
                return;
            }
            try {
                customer = service.buyPremium(customer);
                DataManager.save();
                FxHelper.info("Premium üyelik aktif. İndirim oranınız: %" + Math.round(customer.getDiscountRate() * 100));
            } catch (PayPlayException ex) {
                FxHelper.error(ex.getMessage());
            }
            refresh();
        });
        accountLabel.setWrapText(true);
        VBox box = new VBox(10, accountLabel, new Separator(), new Label("Kredi kartı ile bakiye yükle (%1,5 komisyon)"),
                cardField, expiryField, amountField, topUpButton, new Separator(), premiumButton);
        box.setPadding(new Insets(10));
        box.setMaxWidth(420);
        return box;
    }

    // Bütün sekmelerdeki bilgileri günceller
    private void refresh() {
        topLabel.setText(customer.getUsername() + " [" + customer.getRole() + "]   Bakiye: " + PriceUtils.format(customer.getBalance()));
        refreshGames();
        libraryTable.getItems().setAll(customer.getLibrary());
        wishlistView.getItems().setAll(customer.getWishlist());
        wishlistTotal.setText("Toplam: " + PriceUtils.format(ListUtils.sumPrices(List.copyOf(customer.getWishlist()))));
        accountLabel.setText(customer + "\nİndirim oranınız: %" + Math.round(customer.getDiscountRate() * 100));
    }
}
