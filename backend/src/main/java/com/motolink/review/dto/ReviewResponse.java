package com.motolink.review.dto;

import com.motolink.user.dto.UserSummaryResponse;

import java.time.Instant;

public class ReviewResponse {

    private final Long id;
    private final UserSummaryResponse author;
    private final Integer rating;
    private final String text;
    private final Instant createdAt;

    public ReviewResponse(Long id, UserSummaryResponse author, Integer rating, String text,
                          Instant createdAt) {
        this.id = id;
        this.author = author;
        this.rating = rating;
        this.text = text;
        this.createdAt = createdAt;
    }

    public Long getId() {
        return id;
    }

    public UserSummaryResponse getAuthor() {
        return author;
    }

    public Integer getRating() {
        return rating;
    }

    public String getText() {
        return text;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }
}
