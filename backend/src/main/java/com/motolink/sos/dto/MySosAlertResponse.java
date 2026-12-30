package com.motolink.sos.dto;

import com.motolink.emergency.dto.EmergencyContactResponse;
import com.motolink.sos.SosType;

import java.time.Instant;
import java.util.List;

// Alerta mea: cine a fost anuntat, cine a vazut-o si pe cine pot suna
public class MySosAlertResponse {

    private final Long id;
    private final SosType type;
    private final Double latitude;
    private final Double longitude;
    private final boolean active;
    private final Instant createdAt;
    private final Instant closedAt;
    private final List<SosRecipientResponse> recipients;
    private final List<EmergencyContactResponse> emergencyContacts;

    public MySosAlertResponse(Long id, SosType type, Double latitude, Double longitude, boolean active,
                              Instant createdAt, Instant closedAt, List<SosRecipientResponse> recipients,
                              List<EmergencyContactResponse> emergencyContacts) {
        this.id = id;
        this.type = type;
        this.latitude = latitude;
        this.longitude = longitude;
        this.active = active;
        this.createdAt = createdAt;
        this.closedAt = closedAt;
        this.recipients = recipients;
        this.emergencyContacts = emergencyContacts;
    }

    public Long getId() {
        return id;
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

    public List<SosRecipientResponse> getRecipients() {
        return recipients;
    }

    public List<EmergencyContactResponse> getEmergencyContacts() {
        return emergencyContacts;
    }
}
