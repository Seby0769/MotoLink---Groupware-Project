package com.motolink.sos.dto;

import com.motolink.sos.SosType;
import com.motolink.user.dto.UserSummaryResponse;

import java.time.Instant;

// Alerta unui prieten, asa cum o vede cel anuntat (fara contactele lui de urgenta)
public class ReceivedSosAlertResponse {

    private final Long id;
    private final UserSummaryResponse user;
    private final SosType type;
    private final Double latitude;
    private final Double longitude;
    private final boolean active;
    private final Instant createdAt;
    private final Instant closedAt;
    private final Instant seenAt;

    public ReceivedSosAlertResponse(Long id, UserSummaryResponse user, SosType type, Double latitude,
                                    Double longitude, boolean active, Instant createdAt, Instant closedAt,
                                    Instant seenAt) {
        this.id = id;
        this.user = user;
        this.type = type;
        this.latitude = latitude;
        this.longitude = longitude;
        this.active = active;
        this.createdAt = createdAt;
        this.closedAt = closedAt;
        this.seenAt = seenAt;
    }

    public Long getId() {
        return id;
    }

    public UserSummaryResponse getUser() {
        return user;
    }

    public SosType getType() {
        return type;
    }

    public Double getLatitude() {
        return latitude;
    }

    public Double getLongitude() {
        return longitude;
    }

    public boolean isActive() {
        return active;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public Instant getClosedAt() {
        return closedAt;
    }

    public Instant getSeenAt() {
        return seenAt;
    }
}
