package com.motolink.community.dto;

import com.motolink.user.dto.UserSummaryResponse;

import java.time.Instant;

public class CommentResponse {

    private final Long id;
    private final UserSummaryResponse author;
    private final String text;
    private final Instant createdAt;

    public CommentResponse(Long id, UserSummaryResponse author, String text, Instant createdAt) {
        this.id = id;
        this.author = author;
        this.text = text;
        this.createdAt = createdAt;
    }

    public Long getId() {
        return id;
    }

    public UserSummaryResponse getAuthor() {
        return author;
    }

    public String getText() {
        return text;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }
}
