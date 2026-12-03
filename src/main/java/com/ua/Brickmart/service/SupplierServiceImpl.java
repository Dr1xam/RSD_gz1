package com.ua.Brickmart.service;

import com.ua.Brickmart.domain.Supplier;
import com.ua.Brickmart.exception.SupplierNotFoundException;
import com.ua.Brickmart.repository.SupplierRepository;
import com.ua.Brickmart.service.mapper.SupplierMapper;
import com.ua.Brickmart.web.dto.SupplierCardDto;
import com.ua.Brickmart.web.dto.SupplierDetailDto;
import com.ua.Brickmart.web.dto.SupplierRequest;
import com.ua.Brickmart.web.dto.PageDto;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class SupplierServiceImpl implements SupplierService {

    private final SupplierRepository repository;
    private final SupplierMapper mapper;

    public SupplierServiceImpl(SupplierRepository repository, SupplierMapper mapper) {
        this.repository = repository;
        this.mapper = mapper;
    }

    @Override
    public SupplierDetailDto findById(Long id) {
        Supplier supplier = repository.findById(id)
                .orElseThrow(() -> new SupplierNotFoundException(id));
        return mapper.toDetail(supplier);
    }

    @Override
    public List<SupplierCardDto> findAll(String specialization) {
        List<Supplier> suppliers = (specialization == null || specialization.isBlank())
                ? repository.findAll()
                : repository.findBySpecialization(specialization);
        return suppliers.stream().map(mapper::toCard).toList();
    }

    @Override
    public PageDto<SupplierCardDto> findPage(String specialization, Pageable pageable) {
        String filter = (specialization == null || specialization.isBlank()) ? null : specialization;
        return toPageDto(repository.findPage(filter, pageable));
    }

    @Override
    public PageDto<SupplierCardDto> findFastDelivery(Pageable pageable) {
        // порядок задано у view-запиті, тому сортування з запиту не передаємо
        return toPageDto(repository.findFastDelivery(
                PageRequest.of(pageable.getPageNumber(), pageable.getPageSize())));
    }

    private PageDto<SupplierCardDto> toPageDto(Page<Supplier> page) {
        return new PageDto<>(page.getContent().stream().map(mapper::toCard).toList(),
                page.getNumber(), page.getSize(), page.getTotalElements(), page.getTotalPages());
    }

    @Override
    @Transactional
    public SupplierDetailDto create(SupplierRequest request) {
        Supplier supplier = mapper.toDomain(request);
        supplier.setId(null);
        return mapper.toDetail(repository.save(supplier));
    }

    @Override
    @Transactional
    public SupplierDetailDto update(Long id, SupplierRequest request) {
        repository.findById(id).orElseThrow(() -> new SupplierNotFoundException(id));
        Supplier supplier = mapper.toDomain(request);
        supplier.setId(id);
        return mapper.toDetail(repository.save(supplier));
    }

    @Override
    @Transactional
    public void delete(Long id) {
        if (!repository.deleteById(id)) {
            throw new SupplierNotFoundException(id);
        }
    }
}
