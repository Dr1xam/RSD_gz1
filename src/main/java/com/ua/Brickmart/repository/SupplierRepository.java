package com.ua.Brickmart.repository;

import com.ua.Brickmart.domain.Supplier;
import java.util.List;
import java.util.Optional;

public interface SupplierRepository {
    List<Supplier> findAll();
    Optional<Supplier> findById(Long id);
    Supplier save(Supplier supplier);
    List<Supplier> findBySpecialization(String specialization);
    boolean deleteById(Long id);
}
