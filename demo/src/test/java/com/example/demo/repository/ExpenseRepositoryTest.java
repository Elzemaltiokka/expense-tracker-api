package com.example.demo.repository;

import com.example.demo.entity.Expense;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

// sorgular H2 üzerinde deneniyor
@DataJpaTest
class ExpenseRepositoryTest {

    @Autowired
    private ExpenseRepository expenseRepository;

    private Expense harcama(String baslik, String miktar, String kategori, LocalDate tarih) {
        return expenseRepository.save(new Expense(null, baslik, new BigDecimal(miktar), kategori, tarih));
    }

    @Test
    void kategoriAramasiBuyukKucukHarfeDuyarsizdir() {
        harcama("Market alışverişi", "250.50", "Market", LocalDate.of(2026, 11, 20));
        harcama("Elektrik", "400.00", "Fatura", LocalDate.of(2026, 11, 22));

        List<Expense> sonuc = expenseRepository.findByKategoriIgnoreCase("market");

        assertThat(sonuc).extracting(Expense::getBaslik).containsExactly("Market alışverişi");
    }

    @Test
    void tarihAraligiSinirGunleriDahilVeTariheGoreSiralidir() {
        harcama("Kitap", "120.00", "Eğitim", LocalDate.of(2026, 11, 30));
        harcama("Ekim harcaması", "50.00", "Diğer", LocalDate.of(2026, 10, 31));
        harcama("Market", "250.50", "Market", LocalDate.of(2026, 11, 1));
        harcama("Elektrik", "400.00", "Fatura", LocalDate.of(2026, 11, 15));

        List<Expense> sonuc = expenseRepository.findByTarihBetweenOrderByTarihAsc(
                LocalDate.of(2026, 11, 1), LocalDate.of(2026, 11, 30));

        assertThat(sonuc).extracting(Expense::getBaslik).containsExactly("Market", "Elektrik", "Kitap");
    }

    @Test
    void toplamTumMiktarlarinToplaminiVerir() {
        harcama("Market", "250.50", "Market", LocalDate.of(2026, 11, 20));
        harcama("Elektrik", "400.25", "Fatura", LocalDate.of(2026, 11, 22));

        assertThat(expenseRepository.sumAllMiktar()).isEqualByComparingTo("650.75");
    }

    @Test
    void kayitYoksaToplamNullDoner() {
        assertThat(expenseRepository.sumAllMiktar()).isNull();
    }
}
