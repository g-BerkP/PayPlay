package com.payplay.service;

import com.payplay.model.Product;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

// Ürünleri numarasına göre tutan generic katalog.
// <T extends Product>: sadece Product ya da alt sınıfları konabilir (sınırlı tür parametresi).
public class Catalog<T extends Product> {

    private final Map<Integer, T> items = new TreeMap<>(); // TreeMap: numaraya göre sıralı tutar

    // Ürün ekler
    public void add(T item) {
        items.put(item.getId(), item);
    }

    // Ürünü siler, silineni döndürür
    public T remove(int id) {
        return items.remove(id);
    }

    // Numaraya göre ürün, yoksa null
    public T get(int id) {
        return items.get(id);
    }

    // Bütün ürünler (yeni bir liste olarak)
    public List<T> getAll() {
        return new ArrayList<>(items.values());
    }
}
