package com.motolink.sos.dto;

import com.motolink.sos.SosType;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;

public class SosRequest {

    @NotNull(message = "Tipul urgentei este obligatoriu")
    private SosType type;

    @NotNull(message = "Latitudinea este obligatorie")
    @DecimalMin(value = "-90", message = "Latitudine invalida")
    @DecimalMax(value = "90", message = "Latitudine invalida")
    private Double latitude;

    @NotNull(message = "Longitudinea este obligatorie")
    @DecimalMin(value = "-180", message = "Longitudine invalida")
    @DecimalMax(value = "180", message = "Longitudine invalida")
    private Double longitude;

    public SosRequest() {
    }

    public SosType getType() {
        return type;
    }

    public void setType(SosType type) {
        this.type = type;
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
