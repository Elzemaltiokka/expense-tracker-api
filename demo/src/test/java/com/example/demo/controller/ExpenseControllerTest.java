package com.example.demo.controller;

import ch.qos.logback.classic.Level;
import ch.qos.logback.classic.Logger;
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
import org.slf4j.LoggerFactory;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.hamcrest.Matchers.containsString;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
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
    void ucOndalikBasamakliMiktarla400Doner() throws Exception {
        String json = """
                {"baslik": "Kahve", "miktar": 45.505, "kategori": "Yemek", "tarih": "2026-11-20"}
                """;

        mockMvc.perform(post("/api/expenses").contentType(MediaType.APPLICATION_JSON).content(json))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.hatalar.miktar").exists());

        verify(expenseService, never()).addExpense(any());
    }

    @Test
    void ayniAlandaIkiKuralBozulursaIkiMesajDaDoner() throws Exception {
        String json = """
                {"baslik": "Kahve", "miktar": -1.555, "kategori": "Yemek", "tarih": "2026-11-20"}
                """;

        mockMvc.perform(post("/api/expenses").contentType(MediaType.APPLICATION_JSON).content(json))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.hatalar.miktar").value(containsString("Miktar sıfırdan büyük olmalı")))
                .andExpect(jsonPath("$.hatalar.miktar").value(containsString("en fazla 10 tam ve 2 ondalık")));
    }

    @Test
    void gelecekTarihliHarcamaIcin400Doner() throws Exception {
        String json = """
                {"baslik": "Kira", "miktar": 100, "kategori": "Ev", "tarih": "%s"}
                """.formatted(LocalDate.now().plusDays(1));

        mockMvc.perform(post("/api/expenses").contentType(MediaType.APPLICATION_JSON).content(json))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.hatalar.tarih").value("Tarih gelecekte olamaz"));
    }

    @Test
    void cokEskiVeyaEksiYilliTarihIcin400Doner() throws Exception {
        for (String tarih : List.of("1899-12-31", "-0001-01-01")) {
            String json = """
                    {"baslik": "Eski", "miktar": 10, "kategori": "Diğer", "tarih": "%s"}
                    """.formatted(tarih);

            mockMvc.perform(post("/api/expenses").contentType(MediaType.APPLICATION_JSON).content(json))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.hatalar.tarih").value("Tarih 1900-01-01 öncesi olamaz"));
        }
        verify(expenseService, never()).addExpense(any());
    }

    @Test
    void enEskiIzinVerilenTarihKabulEdilir() throws Exception {
        when(expenseService.addExpense(any(Expense.class))).thenReturn(ornekHarcama());

        String json = """
                {"baslik": "Eski", "miktar": 10, "kategori": "Diğer", "tarih": "1900-01-01"}
                """;

        mockMvc.perform(post("/api/expenses").contentType(MediaType.APPLICATION_JSON).content(json))
                .andExpect(status().isCreated());
    }

    @Test
    void bozukJsonIcin400Doner() throws Exception {
        String json = """
                {"baslik": "Kahve", "miktar": 45, "kategori": "Yemek", "tarih": "20-11-2026"}
                """;

        mockMvc.perform(post("/api/expenses").contentType(MediaType.APPLICATION_JSON).content(json))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.durum").value(400));
    }

    @Test
    void guncellemeIslemi200Doner() throws Exception {
        Expense guncel = new Expense(1L, "Fatura", new BigDecimal("400"), "Fatura", LocalDate.of(2026, 11, 25));
        when(expenseService.updateExpense(eq(1L), any(Expense.class))).thenReturn(guncel);

        String json = """
                {"baslik": "Fatura", "miktar": 400, "kategori": "Fatura", "tarih": "2026-11-25"}
                """;

        mockMvc.perform(put("/api/expenses/1").contentType(MediaType.APPLICATION_JSON).content(json))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.baslik").value("Fatura"))
                .andExpect(jsonPath("$.tarih").value("2026-11-25"));
    }

    @Test
    void olmayanHarcamaGuncellenince404Doner() throws Exception {
        when(expenseService.updateExpense(eq(99L), any(Expense.class))).thenThrow(new ExpenseNotFoundException(99L));

        String json = """
                {"baslik": "Fatura", "miktar": 400, "kategori": "Fatura", "tarih": "2026-11-25"}
                """;

        mockMvc.perform(put("/api/expenses/99").contentType(MediaType.APPLICATION_JSON).content(json))
                .andExpect(status().isNotFound());
    }

    @Test
    void toplamTutariDoner() throws Exception {
        when(expenseService.getTotalAmount()).thenReturn(new BigDecimal("650.50"));

        mockMvc.perform(get("/api/expenses/toplam"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.toplam").value(650.50));
    }

    @Test
    void tarihAraligindakiHarcamalariDoner() throws Exception {
        when(expenseService.getExpensesBetween(LocalDate.of(2026, 11, 1), LocalDate.of(2026, 11, 30)))
                .thenReturn(List.of(ornekHarcama()));

        mockMvc.perform(get("/api/expenses/tarih-araligi")
                        .param("baslangic", "2026-11-01")
                        .param("bitis", "2026-11-30"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].tarih").value("2026-11-20"));
    }

    @Test
    void tarihAraligindaParametreEksikseAnlasilir400Doner() throws Exception {
        mockMvc.perform(get("/api/expenses/tarih-araligi").param("baslangic", "2026-11-01"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.mesaj").value("Zorunlu parametre eksik: bitis"));
    }

    @Test
    void tarihFormatiYanlissaAnlasilir400Doner() throws Exception {
        mockMvc.perform(get("/api/expenses/tarih-araligi")
                        .param("baslangic", "01.11.2026")
                        .param("bitis", "2026-11-30"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.durum").value(400))
                .andExpect(jsonPath("$.mesaj").value(containsString("baslangic")));
    }

    @Test
    void baslangicBitistenSonraysa400Doner() throws Exception {
        when(expenseService.getExpensesBetween(any(), any()))
                .thenThrow(new IllegalArgumentException("Başlangıç tarihi bitiş tarihinden sonra olamaz"));

        mockMvc.perform(get("/api/expenses/tarih-araligi")
                        .param("baslangic", "2026-12-01")
                        .param("bitis", "2026-11-01"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.mesaj").value("Başlangıç tarihi bitiş tarihinden sonra olamaz"));
    }

    @Test
    void sayiOlmayanIdIcinAnlasilir400Doner() throws Exception {
        mockMvc.perform(get("/api/expenses/abc"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.durum").value(400));
    }

    @Test
    void desteklenmeyenMetotIcinAyniFormatta405Doner() throws Exception {
        mockMvc.perform(patch("/api/expenses/1").contentType(MediaType.APPLICATION_JSON).content("{}"))
                .andExpect(status().isMethodNotAllowed())
                .andExpect(header().exists("Allow"))
                .andExpect(jsonPath("$.durum").value(405))
                .andExpect(jsonPath("$.mesaj").exists());
    }

    @Test
    void jsonOlmayanGovdeIcinAyniFormatta415Doner() throws Exception {
        mockMvc.perform(post("/api/expenses").contentType(MediaType.TEXT_PLAIN).content("merhaba"))
                .andExpect(status().isUnsupportedMediaType())
                .andExpect(jsonPath("$.durum").value(415))
                .andExpect(jsonPath("$.mesaj").exists());
    }

    @Test
    void sadeceHtmlKabulEdenIstemciyeDeJsonHataDoner() throws Exception {
        when(expenseService.getExpenseById(99L)).thenThrow(new ExpenseNotFoundException(99L));

        mockMvc.perform(get("/api/expenses/99").accept(MediaType.TEXT_HTML))
                .andExpect(status().isNotFound())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.durum").value(404));
    }

    @Test
    void jsonDisindaYanitIstenirse406Doner() throws Exception {
        mockMvc.perform(get("/api/expenses").accept(MediaType.APPLICATION_XML))
                .andExpect(status().isNotAcceptable())
                .andExpect(jsonPath("$.durum").value(406))
                .andExpect(jsonPath("$.mesaj").exists());
    }

    @Test
    void beklenmeyenHatadaAyniFormatta500Doner() throws Exception {
        when(expenseService.getAllExpenses()).thenThrow(new RuntimeException("test icin bilerek firlatilan hata"));

        // bilerek fırlatılan hata test çıktısında ERROR olarak görünmesin
        Logger logger = (Logger) LoggerFactory.getLogger(GlobalExceptionHandler.class);
        Level oncekiSeviye = logger.getLevel();
        logger.setLevel(Level.OFF);
        try {
            mockMvc.perform(get("/api/expenses"))
                    .andExpect(status().isInternalServerError())
                    .andExpect(jsonPath("$.durum").value(500))
                    .andExpect(jsonPath("$.mesaj").value("Beklenmeyen bir hata oluştu"));
        } finally {
            logger.setLevel(oncekiSeviye);
        }
    }

    @Test
    void silmeIslemi204Doner() throws Exception {
        mockMvc.perform(delete("/api/expenses/1"))
                .andExpect(status().isNoContent());

        verify(expenseService).deleteExpense(1L);
    }
}
