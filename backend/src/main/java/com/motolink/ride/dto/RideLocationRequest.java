package com.motolink.ride.dto;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;

// Pozitia trimisa periodic de telefon; viteza lipseste daca GPS-ul nu o stie
public class RideLocationRequest {

    @NotNull(message = "Latitudinea este obligatorie")
    @DecimalMin(value = "-90", message = "Latitudine invalida")
    @DecimalMax(value = "90", message = "Latitudine invalida")
    private Double latitude;

    @NotNull(message = "Longitudinea este obligatorie")
    @DecimalMin(value = "-180", message = "Longitudine invalida")
    @DecimalMax(value = "180", message = "Longitudine invalida")
    private Double longitude;

    @PositiveOrZero(message = "Viteza nu poate fi negativa")
    private Double speedKmh;

    public RideLocationRequest() {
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

    public Double getSpeedKmh() {
        return speedKmh;
    }

    public void setSpeedKmh(Double speedKmh) {
        this.speedKmh = speedKmh;
    }
}
