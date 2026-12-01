package com.example.demo.service;

import com.example.demo.entity.Expense;
import com.example.demo.exception.ExpenseNotFoundException;
import com.example.demo.repository.ExpenseRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ExpenseServiceTest {

    @Mock
    private ExpenseRepository expenseRepository;

    @InjectMocks
    private ExpenseService expenseService;

    private Expense ornekHarcama() {
        return new Expense(1L, "Market alışverişi", new BigDecimal("250.50"), "Market", LocalDate.of(2026, 11, 20));
    }

    @Test
    void getExpenseById_kayitVarsa_harcamayiDoner() {
        when(expenseRepository.findById(1L)).thenReturn(Optional.of(ornekHarcama()));

        Expense sonuc = expenseService.getExpenseById(1L);

        assertThat(sonuc.getBaslik()).isEqualTo("Market alışverişi");
    }

    @Test
    void getExpenseById_kayitYoksa_exceptionFirlatir() {
        when(expenseRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> expenseService.getExpenseById(99L))
                .isInstanceOf(ExpenseNotFoundException.class)
                .hasMessageContaining("99");
    }

    @Test
    void addExpense_istekteIdGelseBile_yeniKayitOlusturur() {
        when(expenseRepository.save(any(Expense.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Expense sonuc = expenseService.addExpense(ornekHarcama()); // ornekHarcama id=1 ile geliyor

        assertThat(sonuc.getId()).isNull();
    }

    @Test
    void addExpense_bosluklarTemizlenir_miktarIkiOndalikOlur() {
        when(expenseRepository.save(any(Expense.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Expense gelen = new Expense(null, "  Kahve ", new BigDecimal("1E+3"), " Yemek ", LocalDate.of(2026, 11, 20));
        Expense sonuc = expenseService.addExpense(gelen);

        assertThat(sonuc.getBaslik()).isEqualTo("Kahve");
        assertThat(sonuc.getKategori()).isEqualTo("Yemek");
        assertThat(sonuc.getMiktar().toPlainString()).isEqualTo("1000.00");
    }

    @Test
    void getExpensesByCategory_bastakiSondakiBosluguKirpar() {
        expenseService.getExpensesByCategory(" Market ");

        verify(expenseRepository).findByKategoriIgnoreCase("Market");
    }

    @Test
    void updateExpense_alanlariGunceller() {
        when(expenseRepository.findById(1L)).thenReturn(Optional.of(ornekHarcama()));
        when(expenseRepository.save(any(Expense.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Expense yeniBilgiler = new Expense(null, "Fatura", new BigDecimal("400.00"), "Fatura", LocalDate.of(2026, 11, 25));
        Expense sonuc = expenseService.updateExpense(1L, yeniBilgiler);

        assertThat(sonuc.getId()).isEqualTo(1L);
        assertThat(sonuc.getBaslik()).isEqualTo("Fatura");
        assertThat(sonuc.getMiktar()).isEqualByComparingTo("400.00");
        assertThat(sonuc.getTarih()).isEqualTo(LocalDate.of(2026, 11, 25));
    }

    @Test
    void deleteExpense_kayitYoksa_silmeYapilmaz() {
        when(expenseRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> expenseService.deleteExpense(99L))
                .isInstanceOf(ExpenseNotFoundException.class);
        verify(expenseRepository, never()).deleteById(any());
    }

    @Test
    void getExpensesBetween_baslangicBitistenSonraysa_hataVerir() {
        assertThatThrownBy(() -> expenseService.getExpensesBetween(
                LocalDate.of(2026, 12, 1), LocalDate.of(2026, 11, 1)))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void getTotalAmount_kayitYoksa_sifirDoner() {
        when(expenseRepository.sumAllMiktar()).thenReturn(null);

        assertThat(expenseService.getTotalAmount()).isEqualByComparingTo(BigDecimal.ZERO);
    }
}
