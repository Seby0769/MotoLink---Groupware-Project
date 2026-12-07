package com.motolink.user.dto;

import com.motolink.user.ExperienceLevel;

import java.time.Instant;

// Profilul propriu: tot ce vede userul despre el insusi (inclusiv emailul, fara parola)
public class MyProfileResponse {

    private final Long id;
    private final String username;
    private final String email;
    private final String displayName;
    private final String motorcycle;
    private final String city;
    private final String bio;
    private final ExperienceLevel experienceLevel;
    private final Instant createdAt;

    public MyProfileResponse(Long id, String username, String email, String displayName,
                             String motorcycle, String city, String bio,
                             ExperienceLevel experienceLevel, Instant createdAt) {
        this.id = id;
        this.username = username;
        this.email = email;
        this.displayName = displayName;
        this.motorcycle = motorcycle;
        this.city = city;
        this.bio = bio;
        this.experienceLevel = experienceLevel;
        this.createdAt = createdAt;
    }

    public Long getId() {
        return id;
    }

    public String getUsername() {
        return username;
    }

    public String getEmail() {
        return email;
    }

    public String getDisplayName() {
        return displayName;
    }

    public String getMotorcycle() {
        return motorcycle;
    }

    public String getCity() {
        return city;
    }

    public String getBio() {
        return bio;
    }

    public ExperienceLevel getExperienceLevel() {
        return experienceLevel;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }
}
