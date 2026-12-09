package com.ua.Brickmart.repository;

import com.ua.Brickmart.domain.Brick;
import org.springframework.context.annotation.Primary;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
@Primary
public class JpaBrickRepositoryAdapter implements BrickRepository {

    private final BrickJpaRepository jpa;

    public JpaBrickRepositoryAdapter(BrickJpaRepository jpa) {
        this.jpa = jpa;
    }

    @Override
    public List<Brick> findAll() {
        return jpa.findAll();
    }

    @Override
    public Page<Brick> findAll(Pageable pageable) {
        return jpa.findAll(pageable);
    }

    @Override
    public Optional<Brick> findById(Long id) {
        return jpa.findById(id);
    }

    @Override
    public boolean existsById(Long id) {
        return jpa.existsById(id);
    }

    @Override
    public Brick save(Brick brick) {
        return jpa.save(brick);
    }

    @Override
    public List<Brick> findByBrickType(String brickType) {
        return jpa.findByBrickTypeIgnoreCase(brickType);
    }

    @Override
    public Page<Brick> findByBrickType(String brickType, Pageable pageable) {
        return jpa.findByBrickTypeIgnoreCase(brickType, pageable);
    }

    @Override
    public Page<Brick> filter(String brickType, String manufacturer, Pageable pageable) {
        String pattern = manufacturer == null ? null : "%" + manufacturer.toLowerCase() + "%";
        return jpa.filter(brickType, pattern, pageable);
    }

    @Override
    public List<Brick> search(String query) {
        return jpa.searchFullText(query);
    }

    @Override
    public long countByBrickType(String brickType) {
        return jpa.countByTypeFunction(brickType);
    }

    @Override
    public boolean deleteById(Long id) {
        if (!jpa.existsById(id)) {
            return false;
        }
        jpa.deleteById(id);
        return true;
    }
}
