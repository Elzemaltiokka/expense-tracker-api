package com.example.demo.repository;

import com.example.demo.entity.Expense;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Repository
public interface ExpenseRepository extends JpaRepository<Expense, Long> {

    List<Expense> findByKategoriIgnoreCase(String kategori);

    List<Expense> findByTarihBetweenOrderByTarihAsc(LocalDate baslangic, LocalDate bitis);

    // hiç kayıt yoksa null dönüyor, service tarafında 0 yapılıyor
    @Query("SELECT SUM(e.miktar) FROM Expense e")
    BigDecimal sumAllMiktar();
}
