package com.motolink.review.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public class ReviewRequest {

    @NotNull(message = "Ratingul este obligatoriu")
    @Min(value = 1, message = "Ratingul este intre 1 si 5")
    @Max(value = 5, message = "Ratingul este intre 1 si 5")
    private Integer rating;

    @Size(max = 500, message = "Textul: cel mult 500 de caractere")
    private String text;

    public ReviewRequest() {
    }

    public Integer getRating() {
        return rating;
    }

    public void setRating(Integer rating) {
        this.rating = rating;
    }

    public String getText() {
        return text;
    }

    public void setText(String text) {
        this.text = text;
    }
}
