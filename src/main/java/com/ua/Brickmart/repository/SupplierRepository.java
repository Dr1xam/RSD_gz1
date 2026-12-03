package com.ua.Brickmart.repository;

import com.ua.Brickmart.domain.Supplier;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Optional;

public interface SupplierRepository {
    List<Supplier> findAll();
    Optional<Supplier> findById(Long id);
    Supplier save(Supplier supplier);
    List<Supplier> findBySpecialization(String specialization);
    Page<Supplier> findPage(String specialization, Pageable pageable);
    Page<Supplier> findFastDelivery(Pageable pageable);
    boolean deleteById(Long id);
}
