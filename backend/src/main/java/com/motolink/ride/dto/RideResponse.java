package com.motolink.ride.dto;

import java.time.Instant;

// O cursa de-a mea
public class RideResponse {

    private final Long id;
    private final boolean active;
    private final Instant startedAt;
    private final Instant endedAt;
    private final double distanceKm;
    private final Double latitude;
    private final Double longitude;
    private final Double speedKmh;
    private final Instant lastUpdateAt;

    public RideResponse(Long id, boolean active, Instant startedAt, Instant endedAt, double distanceKm,
                        Double latitude, Double longitude, Double speedKmh, Instant lastUpdateAt) {
        this.id = id;
        this.active = active;
        this.startedAt = startedAt;
        this.endedAt = endedAt;
        this.distanceKm = distanceKm;
        this.latitude = latitude;
        this.longitude = longitude;
        this.speedKmh = speedKmh;
        this.lastUpdateAt = lastUpdateAt;
    }

    public Long getId() {
        return id;
    }

    public boolean isActive() {
        return active;
    }

    public Instant getStartedAt() {
        return startedAt;
    }

    public Instant getEndedAt() {
        return endedAt;
    }

    public double getDistanceKm() {
        return distanceKm;
    }

    public Double getLatitude() {
        return latitude;
    }

    public Double getLongitude() {
        return longitude;
    }

    public Double getSpeedKmh() {
        return speedKmh;
    }

    public Instant getLastUpdateAt() {
        return lastUpdateAt;
    }
}
