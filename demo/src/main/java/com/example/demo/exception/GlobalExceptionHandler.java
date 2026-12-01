package com.example.demo.exception;

import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.FieldError;
import org.springframework.web.ErrorResponse;
import org.springframework.web.HttpMediaTypeNotAcceptableException;
import org.springframework.web.HttpMediaTypeNotSupportedException;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.servlet.NoHandlerFoundException;
import org.springframework.web.servlet.resource.NoResourceFoundException;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.LinkedHashMap;
import java.util.Map;

@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final DateTimeFormatter ZAMAN_FORMATI = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss");

    @ExceptionHandler(ExpenseNotFoundException.class)
    public ResponseEntity<Map<String, Object>> handleNotFound(ExpenseNotFoundException ex) {
        return buildResponse(HttpStatus.NOT_FOUND, ex.getMessage(), null);
    }

    // hangi alanın neden hatalı olduğunu da dönüyor
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, Object>> handleValidation(MethodArgumentNotValidException ex) {
        Map<String, String> fieldErrors = new LinkedHashMap<>();
        for (FieldError error : ex.getBindingResult().getFieldErrors()) {
            // bir alanda birden fazla kural bozulursa (ör. -1.555) hepsi yazılsın
            fieldErrors.merge(error.getField(), error.getDefaultMessage(), (once, sonra) -> once + ", " + sonra);
        }
        return buildResponse(HttpStatus.BAD_REQUEST, "Gönderilen bilgiler geçersiz", fieldErrors);
    }

    // ör. tarih yanlış formatta gelirse
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<Map<String, Object>> handleUnreadable(HttpMessageNotReadableException ex) {
        return buildResponse(HttpStatus.BAD_REQUEST,
                "İstek gövdesi okunamadı, JSON formatını kontrol edin (tarih: yyyy-MM-dd)", null);
    }

    // ör. tarih aralığında bitis gönderilmezse
    @ExceptionHandler(MissingServletRequestParameterException.class)
    public ResponseEntity<Map<String, Object>> handleMissingParameter(MissingServletRequestParameterException ex) {
        return buildResponse(HttpStatus.BAD_REQUEST,
                "Zorunlu parametre eksik: " + ex.getParameterName(), null);
    }

    // ör. id yerine yazı ya da yanlış formatta tarih gelirse
    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<Map<String, Object>> handleTypeMismatch(MethodArgumentTypeMismatchException ex) {
        return buildResponse(HttpStatus.BAD_REQUEST,
                "Geçersiz değer: " + ex.getName() + " (tarih: yyyy-MM-dd, id: sayı)", null);
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<Map<String, Object>> handleIllegalArgument(IllegalArgumentException ex) {
        return buildResponse(HttpStatus.BAD_REQUEST, ex.getMessage(), null);
    }

    // aşağıdaki üçü yazılmazsa Spring kendi İngilizce formatıyla cevap veriyor
    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
    public ResponseEntity<Map<String, Object>> handleMethodNotSupported(HttpRequestMethodNotSupportedException ex) {
        HttpStatus status = HttpStatus.METHOD_NOT_ALLOWED;
        HttpMethod[] desteklenenler = ex.getSupportedHttpMethods() != null
                ? ex.getSupportedHttpMethods().toArray(new HttpMethod[0]) : new HttpMethod[0];
        return ResponseEntity.status(status)
                .allow(desteklenenler)
                .contentType(MediaType.APPLICATION_JSON)
                .body(body(status, "Bu adres " + ex.getMethod() + " isteğini desteklemiyor", null));
    }

    @ExceptionHandler(HttpMediaTypeNotSupportedException.class)
    public ResponseEntity<Map<String, Object>> handleMediaTypeNotSupported(HttpMediaTypeNotSupportedException ex) {
        return buildResponse(HttpStatus.UNSUPPORTED_MEDIA_TYPE,
                "İstek gövdesi JSON olmalı (Content-Type: application/json)", null);
    }

    @ExceptionHandler({NoResourceFoundException.class, NoHandlerFoundException.class})
    public ResponseEntity<Map<String, Object>> handleUnknownPath(Exception ex) {
        return buildResponse(HttpStatus.NOT_FOUND, "Böyle bir adres yok", null);
    }

    // ör. Accept: application/xml gönderilirse
    @ExceptionHandler(HttpMediaTypeNotAcceptableException.class)
    public ResponseEntity<Map<String, Object>> handleNotAcceptable(HttpMediaTypeNotAcceptableException ex) {
        return buildResponse(HttpStatus.NOT_ACCEPTABLE,
                "Yanıt sadece JSON olarak verilebilir (Accept: application/json)", null);
    }

    // yukarıdakilere uymayan her hata (ör. veritabanı kapalıysa) da aynı formatta dönsün
    @ExceptionHandler(Exception.class)
    public ResponseEntity<Map<String, Object>> handleOther(Exception ex) {
        // Spring'in kendi hataları kendi durum koduyla dönsün
        HttpStatusCode status = ex instanceof ErrorResponse errorResponse
                ? errorResponse.getStatusCode() : HttpStatus.INTERNAL_SERVER_ERROR;
        if (status.is5xxServerError()) {
            log.error("Beklenmeyen hata", ex);
            return buildResponse(status, "Beklenmeyen bir hata oluştu", null);
        }
        return buildResponse(status, "İstek işlenemedi", null);
    }

    // içerik tipi baştan JSON veriliyor, yoksa Accept: text/html gibi isteklerde hata yanıtı yazılamıyordu
    private ResponseEntity<Map<String, Object>> buildResponse(HttpStatusCode status, String message,
                                                              Map<String, String> fieldErrors) {
        return ResponseEntity.status(status)
                .contentType(MediaType.APPLICATION_JSON)
                .body(body(status, message, fieldErrors));
    }

    private Map<String, Object> body(HttpStatusCode status, String message, Map<String, String> fieldErrors) {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("zaman", LocalDateTime.now().format(ZAMAN_FORMATI));
        body.put("durum", status.value());
        body.put("mesaj", message);
        if (fieldErrors != null) {
            body.put("hatalar", fieldErrors);
        }
        return body;
    }
}
