package com.motolink.spot.dto;

import java.time.Instant;
import java.util.List;

public class SpotDetailsResponse {

    private final Long id;
    private final String name;
    private final String description;
    private final String city;
    private final Double latitude;
    private final Double longitude;
    private final List<String> facilities;
    private final Integer parkingTotal;
    private final Integer parkingFree;
    private final String parkingFee;
    private final String parkingSurface;
    private final Boolean parkingCctv;
    private final Boolean parkingCovered;
    private final String createdByUsername;
    private final Instant createdAt;

    public SpotDetailsResponse(Long id, String name, String description, String city,
                               Double latitude, Double longitude, List<String> facilities,
                               Integer parkingTotal, Integer parkingFree, String parkingFee,
                               String parkingSurface, Boolean parkingCctv, Boolean parkingCovered,
                               String createdByUsername, Instant createdAt) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.city = city;
        this.latitude = latitude;
        this.longitude = longitude;
        this.facilities = facilities;
        this.parkingTotal = parkingTotal;
        this.parkingFree = parkingFree;
        this.parkingFee = parkingFee;
        this.parkingSurface = parkingSurface;
        this.parkingCctv = parkingCctv;
        this.parkingCovered = parkingCovered;
        this.createdByUsername = createdByUsername;
        this.createdAt = createdAt;
    }

    public Long getId() { return id; }
    public String getName() { return name; }
    public String getDescription() { return description; }
    public String getCity() { return city; }
    public Double getLatitude() { return latitude; }
    public Double getLongitude() { return longitude; }
    public List<String> getFacilities() { return facilities; }
    public Integer getParkingTotal() { return parkingTotal; }
    public Integer getParkingFree() { return parkingFree; }
    public String getParkingFee() { return parkingFee; }
    public String getParkingSurface() { return parkingSurface; }
    public Boolean getParkingCctv() { return parkingCctv; }
    public Boolean getParkingCovered() { return parkingCovered; }
    public String getCreatedByUsername() { return createdByUsername; }
    public Instant getCreatedAt() { return createdAt; }
}