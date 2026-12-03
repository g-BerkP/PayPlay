package com.payplay.service;

import com.payplay.model.Campaign;
import com.payplay.model.DigitalGame;
import com.payplay.model.RefundRequest;
import com.payplay.model.Review;
import com.payplay.model.User;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Locale;
import java.util.Map;

// Bütün verileri tutan merkezi depo.
// Singleton: programda tek bir depo olsun, her ekran aynı veriyi görsün diye.
public class PayPlayStore {

    private static PayPlayStore instance;

    private final Catalog<DigitalGame> catalog = new Catalog<>();
    private final Map<String, User> users = new HashMap<>();             // kullanıcı adı -> kullanıcı
    private final Map<Integer, List<Review>> reviews = new HashMap<>();  // oyun no -> yorumlar (iç içe koleksiyon)
    private final Map<String, Campaign> coupons = new HashMap<>();       // kupon kodu -> kupon
    private final LinkedList<RefundRequest> refunds = new LinkedList<>(); // kuyruk: ilk gelen talep ilk işlenir

    // private yapıcı: dışarıdan new PayPlayStore() yapılamaz
    private PayPlayStore() {
    }

    // Tek depo nesnesini verir, yoksa oluşturur
    public static PayPlayStore getInstance() {
        if (instance == null) {
            instance = new PayPlayStore();
        }
        return instance;
    }

    // Kullanıcıyı adına göre bulur, yoksa null
    public User findUser(String username) {
        return users.get(username.trim().toLowerCase(Locale.ENGLISH));
    }

    // Kullanıcı ekler
    public void addUser(User user) {
        users.put(user.getUsername(), user);
    }

    // Müşteri premium olunca eski nesnenin yerine yenisi konur
    public void replaceUser(User user) {
        users.replace(user.getUsername(), user);
    }

    // Oyunun yorumları. Hiç yorum yoksa boş liste döner (haritaya bir şey eklemez).
    public List<Review> getReviewsOf(int gameId) {
        List<Review> list = reviews.get(gameId);
        return list == null ? new ArrayList<>() : list;
    }

    // Yorum ekler. Oyunun listesi yoksa önce oluşturur.
    public void addReview(Review review) {
        if (!reviews.containsKey(review.getGameId())) {
            reviews.put(review.getGameId(), new ArrayList<>());
        }
        reviews.get(review.getGameId()).add(review);
    }

    // Oyun kataloğu
    public Catalog<DigitalGame> getCatalog() {
        return catalog;
    }

    // Kullanıcılar
    public Map<String, User> getUsers() {
        return users;
    }

    // Bütün yorumlar
    public Map<Integer, List<Review>> getReviews() {
        return reviews;
    }

    // Kuponlar
    public Map<String, Campaign> getCoupons() {
        return coupons;
    }

    // Bekleyen iade talepleri
    public LinkedList<RefundRequest> getRefunds() {
        return refunds;
    }
}
