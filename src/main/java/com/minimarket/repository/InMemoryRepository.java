package com.minimarket.repository;

import com.minimarket.model.Identifiable;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;

public class InMemoryRepository<T extends Identifiable> implements Repository<T> {
    private Map<String, T> store = new LinkedHashMap<>();

    @Override
    public boolean add(T item) {
        return store.putIfAbsent(canonicalCode(item), item) == null;
    }

    @Override
    public Optional<T> findByCode(String code) {
        return Optional.ofNullable(store.get(key(code)));
    }

    @Override
    public boolean update(T item) {
        return store.replace(canonicalCode(item), item) != null;
    }

    @Override
    public boolean deleteByCode(String code) {
        return store.remove(key(code)) != null;
    }

    @Override
    public List<T> findAll() {
        return List.copyOf(store.values());
    }

    @Override
    public void replaceAll(Collection<? extends T> items) {
        Map<String, T> next = new LinkedHashMap<>();
        for (T item : items) {
            if (next.putIfAbsent(canonicalCode(item), item) != null) {
                throw new IllegalArgumentException("Mã bị trùng: " + item.getCode());
            }
        }
        store = next;
    }

    private static String key(String raw) {
        if (raw == null || raw.isBlank()) {
            throw new IllegalArgumentException("Mã không được rỗng");
        }
        return raw.strip().toUpperCase(Locale.ROOT);
    }

    private static String canonicalCode(Identifiable item) {
        if (item == null) {
            throw new IllegalArgumentException("Đối tượng không được null");
        }
        String code = key(item.getCode());
        if (!code.equals(item.getCode())) {
            throw new IllegalArgumentException("Đối tượng chưa có mã canonical: " + item.getCode());
        }
        return code;
    }
}
