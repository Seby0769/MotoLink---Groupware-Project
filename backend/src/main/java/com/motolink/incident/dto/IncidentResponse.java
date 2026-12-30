package com.motolink.incident.dto;

import com.motolink.incident.IncidentType;

import java.time.Instant;

public class IncidentResponse {

    private final Long id;
    private final IncidentType type;
    private final String description;
    private final Double latitude;
    private final Double longitude;
    private final String reportedByUsername;
    private final Instant createdAt;
    private final Instant resolvedAt;

    public IncidentResponse(Long id, IncidentType type, String description, Double latitude,
                            Double longitude, String reportedByUsername, Instant createdAt,
                            Instant resolvedAt) {
        this.id = id;
        this.type = type;
        this.description = description;
        this.latitude = latitude;
        this.longitude = longitude;
        this.reportedByUsername = reportedByUsername;
        this.createdAt = createdAt;
        this.resolvedAt = resolvedAt;
    }

    public Long getId() {
        return id;
    }

    public IncidentType getType() {
        return type;
    }

    public String getDescription() {
        return description;
    }

    public Double getLatitude() {
        return latitude;
    }

    public Double getLongitude() {
        return longitude;
    }

    public String getReportedByUsername() {
        return reportedByUsername;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public Instant getResolvedAt() {
        return resolvedAt;
    }
}
