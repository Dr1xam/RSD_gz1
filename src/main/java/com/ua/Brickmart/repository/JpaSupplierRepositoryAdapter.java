package com.ua.Brickmart.repository;

import com.ua.Brickmart.domain.Supplier;
import org.springframework.context.annotation.Primary;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
@Primary
public class JpaSupplierRepositoryAdapter implements SupplierRepository {

    private final SupplierJpaRepository jpa;

    public JpaSupplierRepositoryAdapter(SupplierJpaRepository jpa) {
        this.jpa = jpa;
    }

    @Override
    public List<Supplier> findAll() {
        return jpa.findAll();
    }

    @Override
    public Optional<Supplier> findById(Long id) {
        return jpa.findById(id);
    }

    @Override
    public Supplier save(Supplier supplier) {
        return jpa.save(supplier);
    }

    @Override
    public List<Supplier> findBySpecialization(String specialization) {
        return jpa.findBySpecializationIgnoreCase(specialization);
    }

    @Override
    public Page<Supplier> findPage(String specialization, Pageable pageable) {
        return jpa.findPage(specialization, pageable);
    }

    @Override
    public Page<Supplier> findFastDelivery(Pageable pageable) {
        return jpa.findFastDelivery(pageable);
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
