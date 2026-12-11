package com.example.demo;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.forwardedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

// ana sayfadaki web arayüzü ve Swagger sayfası açılıyor mu
@SpringBootTest
@AutoConfigureMockMvc
class WebArayuzVeSwaggerTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void anaSayfaWebArayuzunuAcar() throws Exception {
        mockMvc.perform(get("/").accept(MediaType.TEXT_HTML))
                .andExpect(status().isOk())
                .andExpect(forwardedUrl("index.html"));

        mockMvc.perform(get("/index.html"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("<title>Gider Takip</title>")))
                .andExpect(content().string(containsString("/api/expenses")));
    }

    @Test
    void swaggerSayfasiVeApiTanimiAcilir() throws Exception {
        mockMvc.perform(get("/swagger-ui.html"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/swagger-ui/index.html"));

        mockMvc.perform(get("/v3/api-docs"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.info.title").value("Gider Takip API"))
                .andExpect(jsonPath("$.paths['/api/expenses'].get.summary").value("Harcamaları listeler"))
                .andExpect(jsonPath("$.paths['/api/expenses/toplam']").exists());
    }

    @Test
    void olmayanAdresYineJsonHataDoner() throws Exception {
        mockMvc.perform(get("/boyle-bir-sayfa-yok"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.mesaj").value("Böyle bir adres yok"));
    }
}
