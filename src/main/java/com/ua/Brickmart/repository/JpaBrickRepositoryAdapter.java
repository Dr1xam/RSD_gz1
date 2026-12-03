package com.ua.Brickmart.repository;

import com.ua.Brickmart.domain.Brick;
import org.springframework.context.annotation.Primary;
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
    public Optional<Brick> findById(Long id) {
        return jpa.findById(id);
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
    public boolean deleteById(Long id) {
        if (!jpa.existsById(id)) {
            return false;
        }
        jpa.deleteById(id);
        return true;
    }
}
