package com.ua.Brickmart.repository;

import com.ua.Brickmart.domain.Supplier;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface SupplierJpaRepository extends JpaRepository<Supplier, Long> {
    List<Supplier> findBySpecializationIgnoreCase(String specialization);
}
