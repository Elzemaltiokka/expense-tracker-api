package com.example.demo.service;

import com.example.demo.entity.Expense;
import com.example.demo.exception.ExpenseNotFoundException;
import com.example.demo.repository.ExpenseRepository;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.List;

@Service
public class ExpenseService {

    private final ExpenseRepository expenseRepository;

    public ExpenseService(ExpenseRepository expenseRepository) {
        this.expenseRepository = expenseRepository;
    }

    public List<Expense> getAllExpenses() {
        return expenseRepository.findAll();
    }

    public Expense getExpenseById(Long id) {
        return expenseRepository.findById(id)
                .orElseThrow(() -> new ExpenseNotFoundException(id));
    }

    public Expense addExpense(Expense expense) {
        expense.setId(null); // istekte id gelse bile var olan kayıt ezilmesin
        normalize(expense);
        return expenseRepository.save(expense);
    }

    public Expense updateExpense(Long id, Expense updatedExpense) {
        Expense existingExpense = getExpenseById(id);
        normalize(updatedExpense);
        existingExpense.setBaslik(updatedExpense.getBaslik());
        existingExpense.setMiktar(updatedExpense.getMiktar());
        existingExpense.setKategori(updatedExpense.getKategori());
        existingExpense.setTarih(updatedExpense.getTarih());
        return expenseRepository.save(existingExpense);
    }

    public List<Expense> getExpensesByCategory(String kategori) {
        return expenseRepository.findByKategoriIgnoreCase(kategori.trim());
    }

    public List<Expense> getExpensesBetween(LocalDate baslangic, LocalDate bitis) {
        if (baslangic.isAfter(bitis)) {
            throw new IllegalArgumentException("Başlangıç tarihi bitiş tarihinden sonra olamaz");
        }
        return expenseRepository.findByTarihBetweenOrderByTarihAsc(baslangic, bitis);
    }

    public BigDecimal getTotalAmount() {
        BigDecimal toplam = expenseRepository.sumAllMiktar();
        return (toplam != null ? toplam : BigDecimal.ZERO).setScale(2, RoundingMode.HALF_UP); // kayıt yokken de 0.00
    }

    public void deleteExpense(Long id) {
        getExpenseById(id); // kayıt yoksa burada ExpenseNotFoundException fırlar
        expenseRepository.deleteById(id);
    }

    // "Market " ile "Market" ayrı kategori sayılmasın, tutar da hep 2 ondalıkla dönsün (1E+3 yerine 1000.00)
    private void normalize(Expense expense) {
        expense.setBaslik(expense.getBaslik().trim());
        expense.setKategori(expense.getKategori().trim());
        expense.setMiktar(expense.getMiktar().setScale(2, RoundingMode.HALF_UP));
    }
}
