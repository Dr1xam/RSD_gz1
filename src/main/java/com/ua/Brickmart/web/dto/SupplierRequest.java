package com.ua.Brickmart.web.dto;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;

public record SupplierRequest(
        @NotBlank(message = "назва компанії обов'язкова") String companyName,
        @NotBlank(message = "місто обов'язкове") String city,
        String phone,
        @Email(message = "некоректний email") String email,
        @DecimalMin(value = "0.0", message = "рейтинг не менше 0")
        @DecimalMax(value = "5.0", message = "рейтинг не більше 5") BigDecimal rating,
        @Positive(message = "строк доставки має бути додатним") Integer deliveryDays,
        String logoUrl,
        @NotBlank(message = "спеціалізація обов'язкова") String specialization
) {}
