package com.ua.Brickmart.repository;

import com.ua.Brickmart.domain.Brick;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface BrickJpaRepository extends JpaRepository<Brick, Long> {
    List<Brick> findByBrickTypeIgnoreCase(String brickType);
    Page<Brick> findByBrickTypeIgnoreCase(String brickType, Pageable pageable);
}
