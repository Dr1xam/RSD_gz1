package com.ua.Brickmart.repository;

import com.ua.Brickmart.domain.Brick;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface BrickJpaRepository extends JpaRepository<Brick, Long> {
    List<Brick> findByBrickTypeIgnoreCase(String brickType);
    Page<Brick> findByBrickTypeIgnoreCase(String brickType, Pageable pageable);

    @Query(value = """
            SELECT b FROM Brick b
            WHERE (:type IS NULL OR LOWER(b.brickType) = LOWER(CAST(:type AS string)))
              AND (:pattern IS NULL OR LOWER(b.manufacturer) LIKE CAST(:pattern AS string))
            """)
    Page<Brick> filter(@Param("type") String brickType, @Param("pattern") String manufacturerPattern,
                       Pageable pageable);

    @Query(value = """
            SELECT * FROM bricks
            WHERE search_vector @@ plainto_tsquery('simple', :q)
            ORDER BY ts_rank(search_vector, plainto_tsquery('simple', :q)) DESC, id
            """, nativeQuery = true)
    List<Brick> searchFullText(@Param("q") String q);

    // виклик збереженої функції PostgreSQL
    @Query(value = "SELECT count_bricks_by_type(:type)", nativeQuery = true)
    long countByTypeFunction(@Param("type") String brickType);
}
