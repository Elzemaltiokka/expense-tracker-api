package com.example.demo.entity;

import com.example.demo.validation.MinDate;
import jakarta.persistence.*;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;
import java.math.BigDecimal;
import java.time.LocalDate;

// @Data yerine getter/setter, @Data'nın equals/hashCode'u JPA ile sorun çıkarabiliyor
@Entity
@Table(name = "expenses")
@Getter
@Setter
@ToString
@NoArgsConstructor
@AllArgsConstructor
public class Expense {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Başlık boş olamaz")
    @Size(max = 100, message = "Başlık en fazla 100 karakter olabilir")
    @Column(nullable = false, length = 100)
    private String baslik;

    @NotNull(message = "Miktar boş olamaz")
    @Positive(message = "Miktar sıfırdan büyük olmalı")
    @Digits(integer = 10, fraction = 2, message = "Miktar en fazla 10 tam ve 2 ondalık basamak içerebilir")
    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal miktar;

    @NotBlank(message = "Kategori boş olamaz")
    @Size(max = 50, message = "Kategori en fazla 50 karakter olabilir")
    @Column(nullable = false, length = 50)
    private String kategori;

    @NotNull(message = "Tarih boş olamaz")
    @PastOrPresent(message = "Tarih gelecekte olamaz")
    @MinDate("1900-01-01") // -0001 gibi yıllar veritabanına yanlış kaydediliyordu
    @Column(nullable = false)
    private LocalDate tarih;
}
