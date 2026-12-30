package com.motolink.ride.dto;

import com.motolink.user.dto.UserSummaryResponse;

// Cursa unui prieten. Se trimite si prin WebSocket; ride.active = false inseamna ca s-a oprit.
public class FriendRideResponse {

    private final UserSummaryResponse user;
    private final RideResponse ride;

    public FriendRideResponse(UserSummaryResponse user, RideResponse ride) {
        this.user = user;
        this.ride = ride;
    }

    public UserSummaryResponse getUser() {
        return user;
    }

    public RideResponse getRide() {
        return ride;
    }
}
