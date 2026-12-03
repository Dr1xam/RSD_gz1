package com.ua.Brickmart.service;

import com.ua.Brickmart.web.dto.SupplierCardDto;
import com.ua.Brickmart.web.dto.SupplierDetailDto;
import com.ua.Brickmart.web.dto.SupplierRequest;
import com.ua.Brickmart.web.dto.PageDto;
import org.springframework.data.domain.Pageable;
import java.util.List;

public interface SupplierService {
    SupplierDetailDto findById(Long id);
    List<SupplierCardDto> findAll(String specialization);
    PageDto<SupplierCardDto> findPage(String specialization, Pageable pageable);
    PageDto<SupplierCardDto> findFastDelivery(Pageable pageable);
    SupplierDetailDto create(SupplierRequest request);
    SupplierDetailDto update(Long id, SupplierRequest request);
    void delete(Long id);
}
