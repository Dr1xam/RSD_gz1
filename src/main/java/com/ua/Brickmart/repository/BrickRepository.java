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
    boolean existsById(Long id);
    Brick save(Brick brick);
    List<Brick> findByBrickType(String brickType);
    Page<Brick> findByBrickType(String brickType, Pageable pageable);
    Page<Brick> filter(String brickType, String manufacturer, Pageable pageable);
    List<Brick> search(String query);
    long countByBrickType(String brickType);
    boolean deleteById(Long id);
}
