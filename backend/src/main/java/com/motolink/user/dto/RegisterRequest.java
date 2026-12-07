package com.motolink.user.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

// Datele trimise de frontend la inregistrare (doar contul, restul profilului vine ulterior)
public class RegisterRequest {

    @NotBlank(message = "Username-ul este obligatoriu")
    @Size(min = 3, max = 30, message = "Username-ul trebuie sa aiba intre 3 si 30 de caractere")
    @Pattern(regexp = "^[a-zA-Z0-9._]+$", message = "Username-ul poate contine doar litere, cifre, punct si underscore")
    private String username;

    @NotBlank(message = "Emailul este obligatoriu")
    @Email(message = "Emailul nu este valid")
    @Size(max = 100, message = "Emailul poate avea cel mult 100 de caractere")
    private String email;

    // Maximum 72: BCrypt foloseste doar primii 72 de bytes ai parolei
    @NotBlank(message = "Parola este obligatorie")
    @Size(min = 8, max = 72, message = "Parola trebuie sa aiba intre 8 si 72 de caractere")
    private String password;

    // Bifa "Tine-ma minte" (optionala; lipsa = nebifata). Userul e logat automat dupa inregistrare.
    private boolean rememberMe;

    public RegisterRequest() {
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public boolean isRememberMe() {
        return rememberMe;
    }

    public void setRememberMe(boolean rememberMe) {
        this.rememberMe = rememberMe;
    }
}
