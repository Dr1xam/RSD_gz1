package com.ua.Brickmart.web.dto;

import java.math.BigDecimal;

public record SupplierCardDto(Long id, String companyName, String city,
                              BigDecimal rating, String specialization, String logoUrl) {
}
