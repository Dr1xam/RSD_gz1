package com.ua.Brickmart.service;

import com.ua.Brickmart.web.dto.SupplierCardDto;
import com.ua.Brickmart.web.dto.SupplierDetailDto;
import com.ua.Brickmart.web.dto.SupplierRequest;
import java.util.List;

public interface SupplierService {
    SupplierDetailDto findById(Long id);
    List<SupplierCardDto> findAll(String specialization);
    SupplierDetailDto create(SupplierRequest request);
    SupplierDetailDto update(Long id, SupplierRequest request);
    void delete(Long id);
}
