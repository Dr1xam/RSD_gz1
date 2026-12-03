package com.ua.Brickmart.repository;

import org.springframework.beans.support.PropertyComparator;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * Сортування і нарізка сторінки для in-memory репозиторіїв (профіль inmemory).
 */
final class InMemoryPaging {

    private InMemoryPaging() {
    }

    static <T> Page<T> page(List<T> items, Pageable pageable, Comparator<T> defaultOrder) {
        List<T> sorted = new ArrayList<>(items);
        Comparator<T> comparator = defaultOrder;
        if (pageable.getSort().isSorted()) {
            comparator = null;
            for (var order : pageable.getSort()) {
                Comparator<T> next = new PropertyComparator<>(order.getProperty(), true, order.isAscending());
                comparator = comparator == null ? next : comparator.thenComparing(next);
            }
        }
        sorted.sort(comparator);
        int from = (int) Math.min(pageable.getOffset(), sorted.size());
        int to = Math.min(from + pageable.getPageSize(), sorted.size());
        return new PageImpl<>(sorted.subList(from, to), pageable, sorted.size());
    }
}
