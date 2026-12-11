package com.example.demo.controller;

import com.example.demo.entity.Expense;
import com.example.demo.service.ExpenseService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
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
@Tag(name = "Harcamalar", description = "Harcama ekleme, listeleme, güncelleme ve silme")
public class ExpenseController {

    private final ExpenseService expenseService;

    public ExpenseController(ExpenseService expenseService) {
        this.expenseService = expenseService;
    }

    // kategori verilirse sadece o kategori, verilmezse hepsi
    @Operation(summary = "Harcamaları listeler", description = "Kategori verilirse sadece o kategorideki harcamalar döner (büyük/küçük harf fark etmez).")
    @GetMapping
    public List<Expense> getAllExpenses(
            @Parameter(description = "İsteğe bağlı, ör. Market")
            @RequestParam(name = "kategori", required = false) String kategori) {
        if (kategori != null && !kategori.isBlank()) {
            return expenseService.getExpensesByCategory(kategori);
        }
        return expenseService.getAllExpenses();
    }

    @Operation(summary = "İki tarih arasındaki harcamaları listeler", description = "Tarihler dahil, eskiden yeniye sıralı döner.")
    @GetMapping("/tarih-araligi")
    public List<Expense> getExpensesBetween(
            @Parameter(description = "yyyy-MM-dd, ör. 2026-11-01")
            @RequestParam("baslangic") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate baslangic,
            @Parameter(description = "yyyy-MM-dd, ör. 2026-11-30")
            @RequestParam("bitis") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate bitis) {
        return expenseService.getExpensesBetween(baslangic, bitis);
    }

    @Operation(summary = "Toplam harcama tutarını verir")
    @GetMapping("/toplam")
    public Map<String, BigDecimal> getTotalAmount() {
        return Map.of("toplam", expenseService.getTotalAmount());
    }

    @Operation(summary = "Tek bir harcamayı getirir")
    @GetMapping("/{id}")
    public Expense getExpenseById(@PathVariable("id") Long id) {
        return expenseService.getExpenseById(id);
    }

    @Operation(summary = "Yeni harcama ekler", description = "Gövdede id gönderilse bile dikkate alınmaz, yeni kayıt oluşturulur.")
    @PostMapping
    public ResponseEntity<Expense> addExpense(@Valid @RequestBody Expense expense) {
        Expense savedExpense = expenseService.addExpense(expense);
        return ResponseEntity.status(HttpStatus.CREATED).body(savedExpense);
    }

    @Operation(summary = "Harcamayı günceller")
    @PutMapping("/{id}")
    public Expense updateExpense(@PathVariable("id") Long id, @Valid @RequestBody Expense expense) {
        return expenseService.updateExpense(id, expense);
    }

    @Operation(summary = "Harcamayı siler")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteExpense(@PathVariable("id") Long id) {
        expenseService.deleteExpense(id);
        return ResponseEntity.noContent().build();
    }
}
