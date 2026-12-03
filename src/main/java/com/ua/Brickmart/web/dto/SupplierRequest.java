package com.ua.Brickmart.web.dto;

import java.math.BigDecimal;

public record SupplierRequest(
        String companyName, String city, String phone, String email,
        BigDecimal rating, Integer deliveryDays, String logoUrl, String specialization
) {}
