package com.payplay.gui;

import com.payplay.data.DataManager;
import com.payplay.exception.InvalidValueException;
import com.payplay.exception.PayPlayException;
import com.payplay.model.Admin;
import com.payplay.model.Customer;
import com.payplay.model.User;
import com.payplay.service.StoreService;
import com.payplay.threads.AutoSaveTask;
import com.payplay.util.PriceUtils;
import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.Tab;
import javafx.scene.control.TabPane;
import javafx.scene.control.TextField;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

// JavaFX uygulaması: giriş/kayıt ekranı ve kullanıcı türüne göre ekran açma
public class PayPlayFx extends Application {

    private Stage stage;
    private Thread autoSaveThread;

    // Program açılınca veriler yüklenir, otomatik kayıt thread'i başlar, giriş ekranı gelir
    @Override
    public void start(Stage stage) {
        this.stage = stage;
        DataManager.load();
        autoSaveThread = new Thread(new AutoSaveTask(), "otomatik-kayit");
        autoSaveThread.start();
        stage.setTitle("PayPlay - Dijital Oyun Mağazası");
        showLogin();
        stage.show();
    }

    // Giriş ve kayıt sekmelerini gösterir
    public void showLogin() {
        StoreService service = new StoreService();
        TabPane tabs = new TabPane();
        tabs.setTabClosingPolicy(TabPane.TabClosingPolicy.UNAVAILABLE);

        // Giriş sekmesi
        TextField loginName = new TextField();
        PasswordField loginPassword = new PasswordField();
        Button loginButton = new Button("Giriş Yap");
        loginButton.setDefaultButton(true);
        loginButton.setOnAction(e -> {
            try {
                User user = service.login(loginName.getText(), loginPassword.getText());
                openUserScreen(user);
            } catch (PayPlayException ex) {
                FxHelper.error(ex.getMessage());
            }
            DataManager.save(); // yanlış şifre sayısı da kaydedilsin
        });
        VBox loginBox = new VBox(8, new Label("Kullanıcı adı"), loginName, new Label("Şifre"), loginPassword, loginButton);

        // Kayıt sekmesi
        TextField regName = new TextField();
        TextField regEmail = new TextField();
        PasswordField regPassword = new PasswordField();
        PasswordField regPassword2 = new PasswordField();
        Button regButton = new Button("Kayıt Ol");
        regButton.setOnAction(e -> {
            try {
                Customer customer = service.register(regName.getText(), regPassword.getText(), regPassword2.getText(), regEmail.getText());
                DataManager.save();
                FxHelper.info("Kayıt tamam! Hesabınıza " + PriceUtils.format(Customer.WELCOME_BALANCE) + " hediye bakiye yüklendi.");
                loginName.setText(customer.getUsername());
                tabs.getSelectionModel().select(0);
            } catch (PayPlayException | InvalidValueException ex) {
                FxHelper.error(ex.getMessage());
            }
        });
        VBox regBox = new VBox(8, new Label("Kullanıcı adı (3-20 karakter)"), regName, new Label("E-posta"), regEmail,
                new Label("Şifre (en az 6 karakter)"), regPassword, new Label("Şifre tekrar"), regPassword2, regButton);

        loginBox.setPadding(new Insets(20));
        regBox.setPadding(new Insets(20));
        tabs.getTabs().addAll(new Tab("Giriş Yap", loginBox), new Tab("Kayıt Ol", regBox));
        Label title = new Label("PayPlay");
        title.setStyle("-fx-font-size: 26px; -fx-font-weight: bold; -fx-padding: 15 20 5 20;");
        BorderPane root = new BorderPane(tabs);
        root.setTop(title);
        stage.setScene(new Scene(root, 400, 470));
    }

    // Kullanıcı türüne göre yönetici ya da müşteri ekranını açar (instanceof ile tür denetimi)
    private void openUserScreen(User user) {
        if (user instanceof Admin) {
            stage.setScene(new AdminView(this).createScene());
        } else {
            stage.setScene(new CustomerView(this, (Customer) user).createScene());
        }
    }

    // Pencere kapanınca otomatik kayıt durdurulur, bitmesi beklenir (join) ve son kez kaydedilir
    @Override
    public void stop() throws InterruptedException {
        if (autoSaveThread != null) {
            autoSaveThread.interrupt();
            autoSaveThread.join();
        }
        DataManager.save();
    }
}
