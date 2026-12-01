package com.example.demo.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Positive;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "expenses")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Expense {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Başlık boş olamaz")
    @Column(nullable = false)
    private String baslik;

    @NotNull(message = "Miktar boş olamaz")
    @Positive(message = "Miktar sıfırdan büyük olmalı")
    @Column(nullable = false)
    private BigDecimal miktar;

    @NotBlank(message = "Kategori boş olamaz")
    @Column(nullable = false)
    private String kategori;

    @NotNull(message = "Tarih boş olamaz")
    @PastOrPresent(message = "Tarih gelecekte olamaz")
    @Column(nullable = false)
    private LocalDate tarih;
}
