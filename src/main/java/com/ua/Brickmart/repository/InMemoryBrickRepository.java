package com.ua.Brickmart.repository;

import com.ua.Brickmart.domain.Brick;
import org.springframework.beans.support.PropertyComparator;
import org.springframework.context.annotation.Profile;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Repository;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

@Repository
@Profile("inmemory")
public class InMemoryBrickRepository implements BrickRepository {

    private final Map<Long, Brick> storage = new ConcurrentHashMap<>();
    private final AtomicLong sequence = new AtomicLong(0);

    @Override
    public List<Brick> findAll() {
        return new ArrayList<>(storage.values());
    }

    @Override
    public Page<Brick> findAll(Pageable pageable) {
        List<Brick> all = new ArrayList<>(storage.values());
        Comparator<Brick> comparator = Comparator.comparing(Brick::getId);
        if (pageable.getSort().isSorted()) {
            comparator = null;
            for (var order : pageable.getSort()) {
                Comparator<Brick> next = new PropertyComparator<>(order.getProperty(), true, order.isAscending());
                comparator = comparator == null ? next : comparator.thenComparing(next);
            }
        }
        all.sort(comparator);
        int from = (int) Math.min(pageable.getOffset(), all.size());
        int to = Math.min(from + pageable.getPageSize(), all.size());
        return new PageImpl<>(all.subList(from, to), pageable, all.size());
    }

    @Override
    public Optional<Brick> findById(Long id) {
        return Optional.ofNullable(storage.get(id));
    }

    @Override
    public Brick save(Brick brick) {
        if (brick.getId() == null) {
            brick.setId(sequence.incrementAndGet());
        }
        storage.put(brick.getId(), brick);
        return brick;
    }

    @Override
    public List<Brick> findByBrickType(String brickType) {
        return storage.values().stream()
                .filter(b -> brickType.equalsIgnoreCase(b.getBrickType()))
                .toList();
    }

    @Override
    public boolean deleteById(Long id) {
        return storage.remove(id) != null;
    }
}
