package com.motolink.spot.dto;

import com.motolink.spot.Facility;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

import java.util.Set;

// Datele unui spot, la adaugare si la modificare
public class SpotRequest {

    @NotBlank(message = "Numele este obligatoriu")
    @Size(max = 100, message = "Numele: cel mult 100 de caractere")
    private String name;

    @Size(max = 500, message = "Descrierea: cel mult 500 de caractere")
    private String description;

    @Size(max = 50, message = "Orasul: cel mult 50 de caractere")
    private String city;

    @NotNull(message = "Latitudinea este obligatorie")
    @DecimalMin(value = "-90", message = "Latitudine invalida")
    @DecimalMax(value = "90", message = "Latitudine invalida")
    private Double latitude;

    @NotNull(message = "Longitudinea este obligatorie")
    @DecimalMin(value = "-180", message = "Longitudine invalida")
    @DecimalMax(value = "180", message = "Longitudine invalida")
    private Double longitude;

    private Set<@NotNull(message = "Facilitate invalida") Facility> facilities;

    @PositiveOrZero(message = "Valoarea nu poate fi negativa")
    private Integer parkingTotal;

    @PositiveOrZero(message = "Valoarea nu poate fi negativa")
    private Integer parkingFree;

    @Size(max = 50, message = "Tariful: cel mult 50 de caractere")
    private String parkingFee;

    @Size(max = 50, message = "Suprafata: cel mult 50 de caractere")
    private String parkingSurface;

    private Boolean parkingCctv;

    private Boolean parkingCovered;

    public SpotRequest() {
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getCity() {
        return city;
    }

    public void setCity(String city) {
        this.city = city;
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

    public Set<Facility> getFacilities() {
        return facilities;
    }

    public void setFacilities(Set<Facility> facilities) {
        this.facilities = facilities;
    }

    public Integer getParkingTotal() {
        return parkingTotal;
    }

    public void setParkingTotal(Integer parkingTotal) {
        this.parkingTotal = parkingTotal;
    }

    public Integer getParkingFree() {
        return parkingFree;
    }

    public void setParkingFree(Integer parkingFree) {
        this.parkingFree = parkingFree;
    }

    public String getParkingFee() {
        return parkingFee;
    }

    public void setParkingFee(String parkingFee) {
        this.parkingFee = parkingFee;
    }

    public String getParkingSurface() {
        return parkingSurface;
    }

    public void setParkingSurface(String parkingSurface) {
        this.parkingSurface = parkingSurface;
    }

    public Boolean getParkingCctv() {
        return parkingCctv;
    }

    public void setParkingCctv(Boolean parkingCctv) {
        this.parkingCctv = parkingCctv;
    }

    public Boolean getParkingCovered() {
        return parkingCovered;
    }

    public void setParkingCovered(Boolean parkingCovered) {
        this.parkingCovered = parkingCovered;
    }
}
