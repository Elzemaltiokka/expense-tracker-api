package com.example.demo.exception;

public class ExpenseNotFoundException extends RuntimeException {

    public ExpenseNotFoundException(Long id) {
        super("Harcama bulunamadı, id: " + id);
    }
}
