package com.motolink.friend.dto;

import com.motolink.friend.FriendshipState;
import com.motolink.user.dto.UserSummaryResponse;

import java.time.Instant;

// O cerere de prietenie. user = celalalt user, nu cel logat
public class FriendRequestResponse {

    private final Long id;
    private final UserSummaryResponse user;
    private final FriendshipState state;
    private final Instant createdAt;

    public FriendRequestResponse(Long id, UserSummaryResponse user, FriendshipState state,
                                 Instant createdAt) {
        this.id = id;
        this.user = user;
        this.state = state;
        this.createdAt = createdAt;
    }

    public Long getId() {
        return id;
    }

    public UserSummaryResponse getUser() {
        return user;
    }

    public FriendshipState getState() {
        return state;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }
}
