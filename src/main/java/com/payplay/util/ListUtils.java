package com.payplay.util;

import com.payplay.model.Product;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.function.Predicate;

// Generic yardımcı metotlar
public class ListUtils {

    // Şarta uyan elemanları yeni bir listeye koyar. <T>: her türde liste ile çalışır.
    public static <T> List<T> filter(Collection<T> items, Predicate<T> rule) {
        List<T> result = new ArrayList<>();
        for (T item : items) {
            if (rule.test(item)) {
                result.add(item);
            }
        }
        return result;
    }

    // Map'te değeri en büyük olan anahtarı bulur (ör: en çok satan oyun). Map boşsa null döner.
    public static <K, V extends Comparable<V>> K findMaxKey(Map<K, V> map) {
        K bestKey = null;
        V bestValue = null;
        for (Map.Entry<K, V> entry : map.entrySet()) {
            if (bestValue == null || entry.getValue().compareTo(bestValue) > 0) {
                bestKey = entry.getKey();
                bestValue = entry.getValue();
            }
        }
        return bestKey;
    }

    // Ürünlerin toplam satış fiyatı. "? extends Product": Game ya da DigitalGame listesi de verilebilir (wildcard).
    // getFinalPrice her alt sınıfta kendi hâliyle çalışır (dinamik bağlama).
    public static double sumPrices(Collection<? extends Product> products) {
        double total = 0;
        for (Product product : products) {
            total += product.getFinalPrice();
        }
        return PriceUtils.round(total);
    }
}
