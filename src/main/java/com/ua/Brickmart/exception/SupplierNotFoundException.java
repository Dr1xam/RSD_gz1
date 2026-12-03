package com.ua.Brickmart.exception;

public class SupplierNotFoundException extends RuntimeException {
    public SupplierNotFoundException(Long id) {
        super("Постачальника з id=" + id + " не знайдено");
    }
}
