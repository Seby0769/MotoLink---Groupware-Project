package com.motolink.community.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class CommentRequest {

    @NotBlank(message = "Textul este obligatoriu")
    @Size(max = 500, message = "Textul: cel mult 500 de caractere")
    private String text;

    public CommentRequest() {
    }

    public String getText() {
        return text;
    }

    public void setText(String text) {
        this.text = text;
    }
}
