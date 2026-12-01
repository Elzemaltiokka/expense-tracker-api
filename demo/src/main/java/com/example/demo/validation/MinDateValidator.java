package com.example.demo.validation;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

import java.time.LocalDate;

public class MinDateValidator implements ConstraintValidator<MinDate, LocalDate> {

    private LocalDate enEskiTarih;

    @Override
    public void initialize(MinDate annotation) {
        enEskiTarih = LocalDate.parse(annotation.value());
    }

    @Override
    public boolean isValid(LocalDate tarih, ConstraintValidatorContext context) {
        return tarih == null || !tarih.isBefore(enEskiTarih); // boş olma durumuna @NotNull bakıyor
    }
}
