package com.motolink.user.dto;

import com.motolink.user.ExperienceLevel;
import jakarta.validation.constraints.Size;

// Editare profil (PUT): se trimit toate campurile; un camp lipsa sau gol sterge valoarea
public class UpdateProfileRequest {

    @Size(max = 50, message = "Numele afisat poate avea cel mult 50 de caractere")
    private String displayName;

    @Size(max = 50, message = "Motocicleta poate avea cel mult 50 de caractere")
    private String motorcycle;

    @Size(max = 50, message = "Orasul poate avea cel mult 50 de caractere")
    private String city;

    @Size(max = 300, message = "Descrierea poate avea cel mult 300 de caractere")
    private String bio;

    private ExperienceLevel experienceLevel;

    public UpdateProfileRequest() {
    }

    public String getDisplayName() {
        return displayName;
    }

    public void setDisplayName(String displayName) {
        this.displayName = displayName;
    }

    public String getMotorcycle() {
        return motorcycle;
    }

    public void setMotorcycle(String motorcycle) {
        this.motorcycle = motorcycle;
    }

    public String getCity() {
        return city;
    }

    public void setCity(String city) {
        this.city = city;
    }

    public String getBio() {
        return bio;
    }

    public void setBio(String bio) {
        this.bio = bio;
    }

    public ExperienceLevel getExperienceLevel() {
        return experienceLevel;
    }

    public void setExperienceLevel(ExperienceLevel experienceLevel) {
        this.experienceLevel = experienceLevel;
    }
}
