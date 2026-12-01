package com.example.demo.validation;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

// tarih verilen günden önce olamaz, ör. @MinDate("1900-01-01")
@Target(ElementType.FIELD)
@Retention(RetentionPolicy.RUNTIME)
@Constraint(validatedBy = MinDateValidator.class)
public @interface MinDate {

    String value();

    String message() default "Tarih {value} öncesi olamaz";

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};
}
