package com.motolink.emergency.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

// Datele unui contact, la adaugare si la modificare
public class EmergencyContactRequest {

    @NotBlank(message = "Numele este obligatoriu")
    @Size(max = 50, message = "Numele: cel mult 50 de caractere")
    private String name;

    @NotBlank(message = "Telefonul este obligatoriu")
    @Pattern(regexp = "^\\+?[0-9 ]{3,19}$", message = "Numarul de telefon nu este valid")
    private String phone;

    @Size(max = 30, message = "Relatia: cel mult 30 de caractere")
    private String relation;

    public EmergencyContactRequest() {
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getRelation() {
        return relation;
    }

    public void setRelation(String relation) {
        this.relation = relation;
    }
}
