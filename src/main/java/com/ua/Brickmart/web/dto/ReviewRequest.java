package com.ua.Brickmart.web.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.util.List;

public record ReviewRequest(
        @NotBlank(message = "автор обов'язковий") String author,
        @NotNull(message = "оцінка обов'язкова")
        @Min(value = 1, message = "оцінка від 1 до 5")
        @Max(value = 5, message = "оцінка від 1 до 5") Integer rating,
        @NotBlank(message = "текст відгуку обов'язковий") String text,
        List<String> tags
) {}
