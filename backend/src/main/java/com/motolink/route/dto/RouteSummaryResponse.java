package com.motolink.route.dto;

import com.motolink.route.Difficulty;
import com.motolink.route.RoadCondition;
import com.motolink.route.RouteType;

public class RouteSummaryResponse {

    private final Long id;
    private final String name;
    private final String city;
    private final Double lengthKm;
    private final Integer durationMinutes;
    private final RouteType routeType;
    private final Difficulty difficulty;
    private final RoadCondition roadCondition;

    public RouteSummaryResponse(Long id, String name, String city, Double lengthKm,
                                Integer durationMinutes, RouteType routeType,
                                Difficulty difficulty, RoadCondition roadCondition) {
        this.id = id;
        this.name = name;
        this.city = city;
        this.lengthKm = lengthKm;
        this.durationMinutes = durationMinutes;
        this.routeType = routeType;
        this.difficulty = difficulty;
        this.roadCondition = roadCondition;
    }

    public Long getId() { return id; }
    public String getName() { return name; }
    public String getCity() { return city; }
    public Double getLengthKm() { return lengthKm; }
    public Integer getDurationMinutes() { return durationMinutes; }
    public RouteType getRouteType() { return routeType; }
    public Difficulty getDifficulty() { return difficulty; }
    public RoadCondition getRoadCondition() { return roadCondition; }
}