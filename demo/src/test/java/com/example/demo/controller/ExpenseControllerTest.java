package com.example.demo.controller;

import com.example.demo.entity.Expense;
import com.example.demo.exception.ExpenseNotFoundException;
import com.example.demo.exception.GlobalExceptionHandler;
import com.example.demo.service.ExpenseService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(MockitoExtension.class)
class ExpenseControllerTest {

    @Mock
    private ExpenseService expenseService;

    @InjectMocks
    private ExpenseController expenseController;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(expenseController)
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();
    }

    private Expense ornekHarcama() {
        return new Expense(1L, "Market alışverişi", new BigDecimal("250"), "Market", LocalDate.of(2026, 11, 20));
    }

    @Test
    void tumHarcamalariListeler() throws Exception {
        when(expenseService.getAllExpenses()).thenReturn(List.of(ornekHarcama()));

        mockMvc.perform(get("/api/expenses"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].baslik").value("Market alışverişi"))
                .andExpect(jsonPath("$[0].kategori").value("Market"));
    }

    @Test
    void kategoriParametresiVarsa_kategoriyeGoreFiltreler() throws Exception {
        when(expenseService.getExpensesByCategory("market")).thenReturn(List.of(ornekHarcama()));

        mockMvc.perform(get("/api/expenses").param("kategori", "market"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].kategori").value("Market"));
    }

    @Test
    void olmayanIdIcin404Doner() throws Exception {
        when(expenseService.getExpenseById(99L)).thenThrow(new ExpenseNotFoundException(99L));

        mockMvc.perform(get("/api/expenses/99"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.mesaj").value("Harcama bulunamadı, id: 99"));
    }

    @Test
    void gecerliHarcamaEklenince201Doner() throws Exception {
        when(expenseService.addExpense(any(Expense.class))).thenReturn(ornekHarcama());

        String json = """
                {"baslik": "Market alışverişi", "miktar": 250, "kategori": "Market", "tarih": "2026-11-20"}
                """;

        mockMvc.perform(post("/api/expenses").contentType(MediaType.APPLICATION_JSON).content(json))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1));
    }

    @Test
    void eksikBilgiyleEklemeYapilinca400Doner() throws Exception {
        String json = """
                {"baslik": "", "miktar": -10, "kategori": "Market", "tarih": "2026-11-20"}
                """;

        mockMvc.perform(post("/api/expenses").contentType(MediaType.APPLICATION_JSON).content(json))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.hatalar.baslik").exists())
                .andExpect(jsonPath("$.hatalar.miktar").exists());

        verify(expenseService, never()).addExpense(any());
    }

    @Test
    void silmeIslemi204Doner() throws Exception {
        mockMvc.perform(delete("/api/expenses/1"))
                .andExpect(status().isNoContent());

        verify(expenseService).deleteExpense(1L);
    }
}
