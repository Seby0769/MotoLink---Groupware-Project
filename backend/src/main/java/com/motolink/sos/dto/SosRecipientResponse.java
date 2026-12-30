package com.motolink.sos.dto;

import com.motolink.user.dto.UserSummaryResponse;

import java.time.Instant;

public class SosRecipientResponse {

    private final UserSummaryResponse user;
    private final Instant seenAt;

    public SosRecipientResponse(UserSummaryResponse user, Instant seenAt) {
        this.user = user;
        this.seenAt = seenAt;
    }

    public UserSummaryResponse getUser() {
        return user;
    }

    public Instant getSeenAt() {
        return seenAt;
    }
}
