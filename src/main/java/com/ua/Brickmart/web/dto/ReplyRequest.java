package com.ua.Brickmart.web.dto;

import jakarta.validation.constraints.NotBlank;

public record ReplyRequest(
        @NotBlank(message = "автор обов'язковий") String author,
        @NotBlank(message = "текст відповіді обов'язковий") String text
) {}
