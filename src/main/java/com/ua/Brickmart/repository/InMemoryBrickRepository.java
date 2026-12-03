package com.ua.Brickmart.repository;

import com.ua.Brickmart.domain.Brick;
import org.springframework.context.annotation.Profile;
import org.springframework.data.domain.Page;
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
        return InMemoryPaging.page(new ArrayList<>(storage.values()), pageable,
                Comparator.comparing(Brick::getId));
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
    public Page<Brick> findByBrickType(String brickType, Pageable pageable) {
        return InMemoryPaging.page(findByBrickType(brickType), pageable, Comparator.comparing(Brick::getId));
    }

    @Override
    public long countByBrickType(String brickType) {
        return findByBrickType(brickType).size();
    }

    @Override
    public boolean deleteById(Long id) {
        return storage.remove(id) != null;
    }
}
