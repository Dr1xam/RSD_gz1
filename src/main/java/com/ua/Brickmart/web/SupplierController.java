package com.ua.Brickmart.web;

import com.ua.Brickmart.service.SupplierService;
import com.ua.Brickmart.web.dto.SupplierCardDto;
import com.ua.Brickmart.web.dto.SupplierDetailDto;
import com.ua.Brickmart.web.dto.SupplierRequest;
import com.ua.Brickmart.web.dto.PageDto;
import jakarta.validation.Valid;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/suppliers")
public class SupplierController {

    private final SupplierService supplierService;

    public SupplierController(SupplierService supplierService) {
        this.supplierService = supplierService;
    }

    @GetMapping
    public List<SupplierCardDto> list(@RequestParam(required = false) String specialization) {
        return supplierService.findAll(specialization);
    }

    @GetMapping("/page")
    public PageDto<SupplierCardDto> page(@RequestParam(required = false) String specialization,
                                         Pageable pageable) {
        return supplierService.findPage(specialization, pageable);
    }

    @GetMapping("/fast-delivery")
    public PageDto<SupplierCardDto> fastDelivery(Pageable pageable) {
        return supplierService.findFastDelivery(pageable);
    }

    @GetMapping("/{id}")
    public SupplierDetailDto getOne(@PathVariable Long id) {
        return supplierService.findById(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public SupplierDetailDto create(@Valid @RequestBody SupplierRequest request) {
        return supplierService.create(request);
    }

    @PutMapping("/{id}")
    public SupplierDetailDto update(@PathVariable Long id, @Valid @RequestBody SupplierRequest request) {
        return supplierService.update(id, request);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        supplierService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
