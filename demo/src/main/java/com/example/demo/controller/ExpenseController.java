package com.example.demo.controller;

import com.example.demo.entity.Expense;
import com.example.demo.service.ExpenseService;
import jakarta.validation.Valid;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/expenses")
public class ExpenseController {

    private final ExpenseService expenseService;

    public ExpenseController(ExpenseService expenseService) {
        this.expenseService = expenseService;
    }

    // kategori verilirse sadece o kategori, verilmezse hepsi
    @GetMapping
    public List<Expense> getAllExpenses(@RequestParam(name = "kategori", required = false) String kategori) {
        if (kategori != null && !kategori.isBlank()) {
            return expenseService.getExpensesByCategory(kategori);
        }
        return expenseService.getAllExpenses();
    }

    @GetMapping("/tarih-araligi")
    public List<Expense> getExpensesBetween(
            @RequestParam("baslangic") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate baslangic,
            @RequestParam("bitis") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate bitis) {
        return expenseService.getExpensesBetween(baslangic, bitis);
    }

    @GetMapping("/toplam")
    public Map<String, BigDecimal> getTotalAmount() {
        return Map.of("toplam", expenseService.getTotalAmount());
    }

    @GetMapping("/{id}")
    public Expense getExpenseById(@PathVariable("id") Long id) {
        return expenseService.getExpenseById(id);
    }

    @PostMapping
    public ResponseEntity<Expense> addExpense(@Valid @RequestBody Expense expense) {
        Expense savedExpense = expenseService.addExpense(expense);
        return ResponseEntity.status(HttpStatus.CREATED).body(savedExpense);
    }

    @PutMapping("/{id}")
    public Expense updateExpense(@PathVariable("id") Long id, @Valid @RequestBody Expense expense) {
        return expenseService.updateExpense(id, expense);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteExpense(@PathVariable("id") Long id) {
        expenseService.deleteExpense(id);
        return ResponseEntity.noContent().build();
    }
}
