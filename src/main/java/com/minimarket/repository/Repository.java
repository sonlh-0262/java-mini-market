package com.minimarket.repository;

import com.minimarket.model.Identifiable;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.function.Predicate;

public interface Repository<T extends Identifiable> {
    boolean add(T item);

    Optional<T> findByCode(String code);

    boolean update(T item);

    boolean deleteByCode(String code);

    List<T> findAll();

    void replaceAll(Collection<? extends T> items);

    default int addAll(Collection<? extends T> items) {
        int added = 0;
        for (T item : items) {
            if (add(item)) {
                added++;
            }
        }
        return added;
    }

    default List<T> findBy(Predicate<? super T> condition) {
        return findAll().stream().filter(condition).toList();
    }
}
