package com.ua.Brickmart.repository;

import com.ua.Brickmart.domain.Supplier;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface SupplierJpaRepository extends JpaRepository<Supplier, Long> {
    List<Supplier> findBySpecializationIgnoreCase(String specialization);

    // JPQL з опційним фільтром: null — без фільтра
    @Query(value = "SELECT s FROM Supplier s WHERE :spec IS NULL OR LOWER(s.specialization) = LOWER(CAST(:spec AS string))",
           countQuery = "SELECT COUNT(s) FROM Supplier s WHERE :spec IS NULL OR LOWER(s.specialization) = LOWER(CAST(:spec AS string))")
    Page<Supplier> findPage(@Param("spec") String specialization, Pageable pageable);

    // читання з SQL-view (нативний запит + окремий countQuery для Page)
    @Query(value = "SELECT * FROM suppliers_fast_delivery ORDER BY delivery_days, id",
           countQuery = "SELECT COUNT(*) FROM suppliers_fast_delivery",
           nativeQuery = true)
    Page<Supplier> findFastDelivery(Pageable pageable);
}
