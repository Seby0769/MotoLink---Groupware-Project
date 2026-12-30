package com.motolink.community.dto;

import com.motolink.user.dto.UserSummaryResponse;

import java.time.Instant;

// photo = true: imaginea se ia de la GET /api/posts/{id}/photo
public class PostResponse {

    private final Long id;
    private final UserSummaryResponse author;
    private final String text;
    private final boolean photo;
    private final long likeCount;
    private final long commentCount;
    private final boolean likedByMe;
    private final Instant createdAt;

    public PostResponse(Long id, UserSummaryResponse author, String text, boolean photo, long likeCount,
                        long commentCount, boolean likedByMe, Instant createdAt) {
        this.id = id;
        this.author = author;
        this.text = text;
        this.photo = photo;
        this.likeCount = likeCount;
        this.commentCount = commentCount;
        this.likedByMe = likedByMe;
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

    public boolean isPhoto() {
        return photo;
    }

    public long getLikeCount() {
        return likeCount;
    }

    public long getCommentCount() {
        return commentCount;
    }

    public boolean isLikedByMe() {
        return likedByMe;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }
}
