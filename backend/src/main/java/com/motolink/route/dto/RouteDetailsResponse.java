package com.motolink.route.dto;

import com.motolink.route.Difficulty;
import com.motolink.route.RoadCondition;
import com.motolink.route.RouteType;

import java.time.Instant;
import java.util.List;

public class RouteDetailsResponse {

    private final Long id;
    private final String name;
    private final String description;
    private final String city;
    private final Double lengthKm;
    private final Integer durationMinutes;
    private final RouteType routeType;
    private final Difficulty difficulty;
    private final RoadCondition roadCondition;
    private final List<String> facilities;
    private final List<RoutePointResponse> points;
    private final String createdByUsername;
    private final Instant createdAt;
    private final Double averageRating;
    private final long reviewCount;
    private final boolean favorite;

    public RouteDetailsResponse(Long id, String name, String description, String city, Double lengthKm,
                                Integer durationMinutes, RouteType routeType, Difficulty difficulty,
                                RoadCondition roadCondition, List<String> facilities,
                                List<RoutePointResponse> points, String createdByUsername, Instant createdAt,
                                Double averageRating, long reviewCount, boolean favorite) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.city = city;
        this.lengthKm = lengthKm;
        this.durationMinutes = durationMinutes;
        this.routeType = routeType;
        this.difficulty = difficulty;
        this.roadCondition = roadCondition;
        this.facilities = facilities;
        this.points = points;
        this.createdByUsername = createdByUsername;
        this.createdAt = createdAt;
        this.averageRating = averageRating;
        this.reviewCount = reviewCount;
        this.favorite = favorite;
    }

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getDescription() {
        return description;
    }

    public String getCity() {
        return city;
    }

    public Double getLengthKm() {
        return lengthKm;
    }

    public Integer getDurationMinutes() {
        return durationMinutes;
    }

    public RouteType getRouteType() {
        return routeType;
    }

    public Difficulty getDifficulty() {
        return difficulty;
    }

    public RoadCondition getRoadCondition() {
        return roadCondition;
    }

    public List<String> getFacilities() {
        return facilities;
    }

    public List<RoutePointResponse> getPoints() {
        return points;
    }

    public String getCreatedByUsername() {
        return createdByUsername;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public Double getAverageRating() {
        return averageRating;
    }

    public long getReviewCount() {
        return reviewCount;
    }

    public boolean isFavorite() {
        return favorite;
    }
}
