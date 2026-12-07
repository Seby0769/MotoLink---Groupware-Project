package com.motolink.common;

import java.time.Instant;
import java.util.Map;

// Formatul comun al tuturor erorilor trimise frontend-ului, ex:
// { "status": 409, "message": "Username-ul este deja folosit", "timestamp": "...", "fieldErrors": null }
// La erori de validare, fieldErrors contine campurile gresite: { "email": "Emailul nu este valid" }
public class ErrorResponse {

    private final int status;
    private final String message;
    private final Instant timestamp;
    private final Map<String, String> fieldErrors;

    public ErrorResponse(int status, String message, Map<String, String> fieldErrors) {
        this.status = status;
        this.message = message;
        this.timestamp = Instant.now();
        this.fieldErrors = fieldErrors;
    }

    public ErrorResponse(int status, String message) {
        this(status, message, null);
    }

    public int getStatus() {
        return status;
    }

    public String getMessage() {
        return message;
    }

    public Instant getTimestamp() {
        return timestamp;
    }

    public Map<String, String> getFieldErrors() {
        return fieldErrors;
    }
}
