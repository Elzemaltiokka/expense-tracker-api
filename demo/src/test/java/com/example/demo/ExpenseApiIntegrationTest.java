package com.example.demo;

import com.example.demo.repository.ExpenseRepository;
import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

// controller'dan veritabanına kadar tüm akış birlikte deneniyor
@SpringBootTest
@AutoConfigureMockMvc
class ExpenseApiIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ExpenseRepository expenseRepository;

    @BeforeEach
    void temizle() {
        expenseRepository.deleteAll();
    }

    private long ekle(String json) throws Exception {
        String yanit = mockMvc.perform(post("/api/expenses").contentType(MediaType.APPLICATION_JSON).content(json))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        return ((Number) JsonPath.read(yanit, "$.id")).longValue();
    }

    @Test
    void ekleListeleGuncelleSilAkisi() throws Exception {
        long marketId = ekle("""
                {"baslik": "Market alışverişi", "miktar": 250.50, "kategori": "Market", "tarih": "2026-11-20"}
                """);
        ekle("""
                {"baslik": "Elektrik", "miktar": 400, "kategori": "Fatura", "tarih": "2026-11-05"}
                """);

        mockMvc.perform(get("/api/expenses"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)));

        mockMvc.perform(get("/api/expenses").param("kategori", "market"))
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].baslik").value("Market alışverişi"));

        mockMvc.perform(get("/api/expenses/tarih-araligi")
                        .param("baslangic", "2026-11-01")
                        .param("bitis", "2026-11-30"))
                .andExpect(jsonPath("$[0].baslik").value("Elektrik"))
                .andExpect(jsonPath("$[1].baslik").value("Market alışverişi"));

        mockMvc.perform(get("/api/expenses/toplam"))
                .andExpect(jsonPath("$.toplam").value(650.50));

        mockMvc.perform(put("/api/expenses/" + marketId).contentType(MediaType.APPLICATION_JSON).content("""
                        {"baslik": "Market (güncel)", "miktar": 300, "kategori": "Market", "tarih": "2026-11-21"}
                        """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(marketId))
                .andExpect(jsonPath("$.baslik").value("Market (güncel)"));

        mockMvc.perform(get("/api/expenses/toplam"))
                .andExpect(jsonPath("$.toplam").value(700));

        mockMvc.perform(delete("/api/expenses/" + marketId))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/api/expenses/" + marketId))
                .andExpect(status().isNotFound());
        assertThat(expenseRepository.count()).isEqualTo(1);
    }

    @Test
    void eklerkenGonderilenIdVarOlanKaydiEzmez() throws Exception {
        long ilkId = ekle("""
                {"baslik": "Market", "miktar": 100, "kategori": "Market", "tarih": "2026-11-20"}
                """);

        long ikinciId = ekle("""
                {"id": %d, "baslik": "Kira", "miktar": 5000, "kategori": "Ev", "tarih": "2026-11-01"}
                """.formatted(ilkId));

        assertThat(ikinciId).isNotEqualTo(ilkId);
        mockMvc.perform(get("/api/expenses/" + ilkId))
                .andExpect(jsonPath("$.baslik").value("Market"));
    }

    @Test
    void tutarHepIkiOndalikDonerVeBosluklarTemizlenir() throws Exception {
        mockMvc.perform(post("/api/expenses").contentType(MediaType.APPLICATION_JSON).content("""
                        {"baslik": "  Ayran ", "miktar": 20, "kategori": " İçecek ", "tarih": "2026-11-21"}
                        """))
                .andExpect(status().isCreated())
                .andExpect(content().string(containsString("\"miktar\":20.00")))
                .andExpect(jsonPath("$.baslik").value("Ayran"))
                .andExpect(jsonPath("$.kategori").value("İçecek"));

        mockMvc.perform(post("/api/expenses").contentType(MediaType.APPLICATION_JSON).content("""
                        {"baslik": "Su", "miktar": 1e3, "kategori": "İçecek", "tarih": "2026-11-21"}
                        """))
                .andExpect(content().string(containsString("\"miktar\":1000.00")));

        mockMvc.perform(get("/api/expenses").param("kategori", "İçecek "))
                .andExpect(jsonPath("$", hasSize(2)));
    }

    @Test
    void kayitYokkenToplamSifirDoner() throws Exception {
        mockMvc.perform(get("/api/expenses/toplam"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("\"toplam\":0.00")));
    }

    @Test
    void olmayanAdresIcinAyniFormatta404Doner() throws Exception {
        mockMvc.perform(get("/api/boyle-bir-adres-yok"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.durum").value(404))
                .andExpect(jsonPath("$.mesaj").exists());
    }

    @Test
    void cokUzunBaslikVeCokBuyukMiktar500Yerine400Doner() throws Exception {
        String uzunBaslik = "a".repeat(101);

        mockMvc.perform(post("/api/expenses").contentType(MediaType.APPLICATION_JSON).content("""
                        {"baslik": "%s", "miktar": 123456789012345, "kategori": "Diğer", "tarih": "2026-11-20"}
                        """.formatted(uzunBaslik)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.hatalar.baslik").exists())
                .andExpect(jsonPath("$.hatalar.miktar").exists());

        assertThat(expenseRepository.count()).isZero();
    }
}
