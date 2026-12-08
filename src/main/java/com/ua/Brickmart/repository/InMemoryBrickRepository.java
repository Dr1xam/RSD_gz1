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
    public boolean existsById(Long id) {
        return storage.containsKey(id);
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
    public Page<Brick> filter(String brickType, String manufacturer, Pageable pageable) {
        List<Brick> filtered = storage.values().stream()
                .filter(b -> brickType == null || brickType.equalsIgnoreCase(b.getBrickType()))
                .filter(b -> manufacturer == null
                        || b.getManufacturer().toLowerCase().contains(manufacturer.toLowerCase()))
                .toList();
        return InMemoryPaging.page(filtered, pageable, Comparator.comparing(Brick::getId));
    }

    @Override
    public List<Brick> search(String query) {
        Set<String> queryWords = words(query);
        if (queryWords.isEmpty()) {
            return List.of();
        }
        return storage.values().stream()
                .filter(b -> words(b.getName() + " " + b.getBrickType() + " " + b.getManufacturer()
                        + " " + b.getDescription()).containsAll(queryWords))
                .sorted(Comparator.comparing(Brick::getId))
                .toList();
    }

    private static Set<String> words(String text) {
        Set<String> result = new HashSet<>();
        for (String w : text.toLowerCase().split("[^\\p{L}\\p{N}]+")) {
            if (!w.isBlank()) {
                result.add(w);
            }
        }
        return result;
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
