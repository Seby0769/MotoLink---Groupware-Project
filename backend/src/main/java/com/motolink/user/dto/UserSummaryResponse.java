package com.motolink.user.dto;

import com.motolink.user.User;

// Varianta scurta a unui user, folosita in liste (prieteni, autori, participanti)
public class UserSummaryResponse {

    private final Long id;
    private final String username;
    private final String displayName;
    private final String motorcycle;
    private final String city;

    public UserSummaryResponse(Long id, String username, String displayName, String motorcycle,
                               String city) {
        this.id = id;
        this.username = username;
        this.displayName = displayName;
        this.motorcycle = motorcycle;
        this.city = city;
    }

    public static UserSummaryResponse from(User user) {
        return new UserSummaryResponse(user.getId(), user.getUsername(), user.getDisplayName(),
                user.getMotorcycle(), user.getCity());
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
}
