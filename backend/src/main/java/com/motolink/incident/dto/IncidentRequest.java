package com.motolink.incident.dto;

import com.motolink.incident.IncidentType;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public class IncidentRequest {

    @NotNull(message = "Tipul incidentului este obligatoriu")
    private IncidentType type;

    @Size(max = 500, message = "Descrierea: cel mult 500 de caractere")
    private String description;

    @NotNull(message = "Latitudinea este obligatorie")
    @DecimalMin(value = "-90", message = "Latitudine invalida")
    @DecimalMax(value = "90", message = "Latitudine invalida")
    private Double latitude;

    @NotNull(message = "Longitudinea este obligatorie")
    @DecimalMin(value = "-180", message = "Longitudine invalida")
    @DecimalMax(value = "180", message = "Longitudine invalida")
    private Double longitude;

    public IncidentRequest() {
    }

    public IncidentType getType() {
        return type;
    }

    public void setType(IncidentType type) {
        this.type = type;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public Double getLatitude() {
        return latitude;
    }

    public void setLatitude(Double latitude) {
        this.latitude = latitude;
    }

    public Double getLongitude() {
        return longitude;
    }

    public void setLongitude(Double longitude) {
        this.longitude = longitude;
    }
}
