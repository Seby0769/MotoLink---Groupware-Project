package com.motolink.route.dto;

import com.motolink.route.Difficulty;
import com.motolink.route.RoadCondition;
import com.motolink.route.RouteType;
import com.motolink.spot.Facility;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.util.List;
import java.util.Set;

// Datele unui traseu, la adaugare si la modificare. Punctele vin in ordinea parcurgerii.
public class RouteRequest {

    @NotBlank(message = "Numele este obligatoriu")
    @Size(max = 100, message = "Numele: cel mult 100 de caractere")
    private String name;

    @Size(max = 500, message = "Descrierea: cel mult 500 de caractere")
    private String description;

    @Size(max = 50, message = "Orasul: cel mult 50 de caractere")
    private String city;

    @NotNull(message = "Lungimea este obligatorie")
    @Positive(message = "Valoarea trebuie sa fie mai mare ca 0")
    private Double lengthKm;

    @NotNull(message = "Durata este obligatorie")
    @Positive(message = "Valoarea trebuie sa fie mai mare ca 0")
    private Integer durationMinutes;

    @NotNull(message = "Tipul este obligatoriu")
    private RouteType routeType;

    @NotNull(message = "Dificultatea este obligatorie")
    private Difficulty difficulty;

    @NotNull(message = "Starea asfaltului este obligatorie")
    private RoadCondition roadCondition;

    private Set<@NotNull(message = "Facilitate invalida") Facility> facilities;

    @Valid
    @NotNull(message = "Punctele traseului sunt obligatorii")
    @Size(min = 2, max = 1000, message = "Traseul trebuie sa aiba intre 2 si 1000 de puncte")
    private List<@NotNull(message = "Punct invalid") RoutePointRequest> points;

    public RouteRequest() {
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

    public Double getLengthKm() {
        return lengthKm;
    }

    public void setLengthKm(Double lengthKm) {
        this.lengthKm = lengthKm;
    }

    public Integer getDurationMinutes() {
        return durationMinutes;
    }

    public void setDurationMinutes(Integer durationMinutes) {
        this.durationMinutes = durationMinutes;
    }

    public RouteType getRouteType() {
        return routeType;
    }

    public void setRouteType(RouteType routeType) {
        this.routeType = routeType;
    }

    public Difficulty getDifficulty() {
        return difficulty;
    }

    public void setDifficulty(Difficulty difficulty) {
        this.difficulty = difficulty;
    }

    public RoadCondition getRoadCondition() {
        return roadCondition;
    }

    public void setRoadCondition(RoadCondition roadCondition) {
        this.roadCondition = roadCondition;
    }

    public Set<Facility> getFacilities() {
        return facilities;
    }

    public void setFacilities(Set<Facility> facilities) {
        this.facilities = facilities;
    }

    public List<@NotNull(message = "Punct invalid") RoutePointRequest> getPoints() {
        return points;
    }

    public void setPoints(List<@NotNull(message = "Punct invalid") RoutePointRequest> points) {
        this.points = points;
    }
}
