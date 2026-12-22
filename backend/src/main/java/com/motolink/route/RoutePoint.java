package com.motolink.route;

import jakarta.persistence.Embeddable;
import org.hibernate.Hibernate;

@Embeddable
public class RoutePoint {

    private Double latitude;
    private Double longitude;

    protected RoutePoint() {
    }

    public RoutePoint(Double latitude, Double longitude) {
        this.latitude = latitude;
        this.longitude = longitude;
    }

    public Double getLatitude() {
        return latitude;
    }

    public Double getLongitude() {
        return longitude;
    }
}