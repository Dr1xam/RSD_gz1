package com.ua.Brickmart.repository;

import com.ua.Brickmart.domain.Brick;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Optional;

public interface BrickRepository {
    List<Brick> findAll();
    Page<Brick> findAll(Pageable pageable);
    Optional<Brick> findById(Long id);
    Brick save(Brick brick);
    List<Brick> findByBrickType(String brickType);
    Page<Brick> findByBrickType(String brickType, Pageable pageable);
    long countByBrickType(String brickType);
    boolean deleteById(Long id);
}
