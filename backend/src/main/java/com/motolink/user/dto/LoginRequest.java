package com.motolink.user.dto;

import jakarta.validation.constraints.NotBlank;

// Datele trimise la login: "login" poate fi username-ul SAU emailul
public class LoginRequest {

    @NotBlank(message = "Introdu username-ul sau emailul")
    private String login;

    @NotBlank(message = "Introdu parola")
    private String password;

    // Bifa "Tine-ma minte" (optionala; lipsa = nebifata)
    private boolean rememberMe;

    public LoginRequest() {
    }

    public String getLogin() {
        return login;
    }

    public void setLogin(String login) {
        this.login = login;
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
