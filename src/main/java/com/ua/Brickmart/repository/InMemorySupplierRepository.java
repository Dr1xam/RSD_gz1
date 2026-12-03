package com.ua.Brickmart.repository;

import com.ua.Brickmart.domain.Supplier;
import org.springframework.context.annotation.Profile;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Repository;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

@Repository
@Profile("inmemory")
public class InMemorySupplierRepository implements SupplierRepository {

    private final Map<Long, Supplier> storage = new ConcurrentHashMap<>();
    private final AtomicLong sequence = new AtomicLong(0);

    @Override
    public List<Supplier> findAll() {
        return new ArrayList<>(storage.values());
    }

    @Override
    public Optional<Supplier> findById(Long id) {
        return Optional.ofNullable(storage.get(id));
    }

    @Override
    public Supplier save(Supplier supplier) {
        if (supplier.getId() == null) {
            supplier.setId(sequence.incrementAndGet());
        }
        storage.put(supplier.getId(), supplier);
        return supplier;
    }

    @Override
    public List<Supplier> findBySpecialization(String specialization) {
        return storage.values().stream()
                .filter(s -> specialization.equalsIgnoreCase(s.getSpecialization()))
                .toList();
    }

    @Override
    public Page<Supplier> findPage(String specialization, Pageable pageable) {
        List<Supplier> filtered = specialization == null ? findAll() : findBySpecialization(specialization);
        return InMemoryPaging.page(filtered, pageable, Comparator.comparing(Supplier::getId));
    }

    @Override
    public Page<Supplier> findFastDelivery(Pageable pageable) {
        List<Supplier> fast = storage.values().stream()
                .filter(s -> s.getDeliveryDays() != null && s.getDeliveryDays() <= 2)
                .toList();
        return InMemoryPaging.page(fast, pageable,
                Comparator.comparing(Supplier::getDeliveryDays).thenComparing(Supplier::getId));
    }

    @Override
    public boolean deleteById(Long id) {
        return storage.remove(id) != null;
    }
}
