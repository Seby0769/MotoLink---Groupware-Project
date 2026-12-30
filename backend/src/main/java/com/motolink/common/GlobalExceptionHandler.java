package com.motolink.common;

import com.motolink.common.exception.BadRequestException;
import com.motolink.common.exception.ConflictException;
import com.motolink.common.exception.NotFoundException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.csrf.CsrfException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.multipart.MaxUploadSizeExceededException;

import java.util.LinkedHashMap;
import java.util.Map;

// Prinde exceptiile aruncate din orice Controller/Service si le transforma
// intr-un raspuns JSON cu formatul ErrorResponse. Un singur loc pentru toata aplicatia.
@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    // ---------- Exceptiile noastre ----------

    @ExceptionHandler(NotFoundException.class)
    public ResponseEntity<ErrorResponse> handleNotFound(NotFoundException ex) {
        return build(HttpStatus.NOT_FOUND, ex.getMessage());
    }

    @ExceptionHandler(ConflictException.class)
    public ResponseEntity<ErrorResponse> handleConflict(ConflictException ex) {
        return build(HttpStatus.CONFLICT, ex.getMessage());
    }

    @ExceptionHandler(BadRequestException.class)
    public ResponseEntity<ErrorResponse> handleBadRequest(BadRequestException ex) {
        return build(HttpStatus.BAD_REQUEST, ex.getMessage());
    }

    // Baza de date a refuzat salvarea (ex. valoare unica trimisa de doua ori in acelasi moment)
    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<ErrorResponse> handleDataIntegrity(DataIntegrityViolationException ex) {
        log.warn("Constrangere incalcata in baza de date", ex);
        return build(HttpStatus.CONFLICT, "Operatia intra in conflict cu datele existente");
    }

    // ---------- Erori produse de Spring cand datele primite sunt gresite ----------

    // @Valid a gasit campuri invalide (ex. email fara @, parola prea scurta)
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponse> handleValidation(MethodArgumentNotValidException ex) {
        Map<String, String> fieldErrors = new LinkedHashMap<>();
        for (FieldError error : ex.getBindingResult().getFieldErrors()) {
            fieldErrors.putIfAbsent(error.getField(), error.getDefaultMessage());
        }
        ErrorResponse body = new ErrorResponse(400, "Datele trimise nu sunt valide", fieldErrors);
        return ResponseEntity.badRequest().body(body);
    }

    // JSON gresit sau valoare necunoscuta (ex. experienceLevel = "EXPERT")
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ErrorResponse> handleUnreadable(HttpMessageNotReadableException ex) {
        return build(HttpStatus.BAD_REQUEST, "Corpul cererii nu este un JSON valid sau contine valori necunoscute");
    }

    // Ex. /api/users/abc in loc de /api/users/5
    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<ErrorResponse> handleTypeMismatch(MethodArgumentTypeMismatchException ex) {
        return build(HttpStatus.BAD_REQUEST, "Valoare invalida pentru '" + ex.getName() + "'");
    }

    // Fisier peste limita din application.properties (2 MB)
    @ExceptionHandler(MaxUploadSizeExceededException.class)
    public ResponseEntity<ErrorResponse> handleMaxUpload(MaxUploadSizeExceededException ex) {
        return build(HttpStatus.BAD_REQUEST, "Imaginea poate avea cel mult 2 MB");
    }

    // ---------- Securitate (ajung aici si din SecurityConfig) ----------

    // Login cu username/email sau parola gresite. Mesajul nu spune care dintre ele e gresit,
    // ca sa nu se poata afla ce conturi exista.
    @ExceptionHandler(BadCredentialsException.class)
    public ResponseEntity<ErrorResponse> handleBadCredentials(BadCredentialsException ex) {
        return build(HttpStatus.UNAUTHORIZED, "Username/email sau parola gresita");
    }

    // Cerere catre /api/** fara a fi logat
    @ExceptionHandler(AuthenticationException.class)
    public ResponseEntity<ErrorResponse> handleUnauthenticated(AuthenticationException ex) {
        return build(HttpStatus.UNAUTHORIZED, "Trebuie sa fii autentificat");
    }

    // Token CSRF lipsa sau gresit (CsrfException e un tip de AccessDeniedException)
    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<ErrorResponse> handleAccessDenied(AccessDeniedException ex) {
        if (ex instanceof CsrfException) {
            return build(HttpStatus.FORBIDDEN, "Token CSRF lipsa sau invalid");
        }
        return build(HttpStatus.FORBIDDEN, "Nu ai acces la aceasta resursa");
    }

    // ---------- Orice alta eroare ----------

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> handleOther(Exception ex) {
        // Erorile proprii ale Spring MVC (ex. 404 pe o adresa inexistenta, 405 metoda gresita)
        // isi stiu deja codul HTTP; il pastram.
        if (ex instanceof org.springframework.web.ErrorResponse springError) {
            HttpStatusCode status = springError.getStatusCode();
            return build(status, springError.getBody().getDetail());
        }
        // Eroare neprevazuta: o scriem in log ca s-o putem depana, dar nu trimitem detalii afara
        log.error("Eroare neprevazuta", ex);
        return build(HttpStatus.INTERNAL_SERVER_ERROR, "A aparut o eroare interna");
    }

    private static ResponseEntity<ErrorResponse> build(HttpStatusCode status, String message) {
        return ResponseEntity.status(status).body(new ErrorResponse(status.value(), message));
    }
}
