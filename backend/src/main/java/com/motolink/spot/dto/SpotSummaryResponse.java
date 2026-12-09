package com.motolink.spot.dto;

public class SpotSummaryResponse {

    private final Long id;
    private final String name;
    private final String city;
    private final Double latitude;
    private final Double longitude;

    public SpotSummaryResponse(Long id, String name, String city, Double latitude, Double longitude) {
        this.id = id;
        this.name = name;
        this.city = city;
        this.latitude = latitude;
        this.longitude = longitude;
    }

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getCity() {
        return city;
    }

    public Double getLatitude() {
        return latitude;
    }

    public Double getLongitude() {
        return longitude;
    }
}