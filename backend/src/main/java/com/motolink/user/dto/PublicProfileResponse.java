package com.motolink.user.dto;

import com.motolink.user.ExperienceLevel;

// Profilul vazut de ALTI useri: fara email si fara date de cont
public class PublicProfileResponse {

    private final Long id;
    private final String username;
    private final String displayName;
    private final String motorcycle;
    private final String city;
    private final String bio;
    private final ExperienceLevel experienceLevel;

    public PublicProfileResponse(Long id, String username, String displayName,
                                 String motorcycle, String city, String bio,
                                 ExperienceLevel experienceLevel) {
        this.id = id;
        this.username = username;
        this.displayName = displayName;
        this.motorcycle = motorcycle;
        this.city = city;
        this.bio = bio;
        this.experienceLevel = experienceLevel;
    }

    public Long getId() {
        return id;
    }

    public String getUsername() {
        return username;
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
}
