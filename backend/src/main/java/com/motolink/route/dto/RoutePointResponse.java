package com.motolink.route.dto;

public class RoutePointResponse {

    private final Double latitude;
    private final Double longitude;

    public RoutePointResponse(Double latitude, Double longitude) {
        this.latitude = latitude;
        this.longitude = longitude;
    }

    public Double getLatitude() { return latitude; }
    public Double getLongitude() { return longitude; }
}