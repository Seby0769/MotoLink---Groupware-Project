package com.motolink.ride.dto;

import com.motolink.route.dto.RoutePointResponse;

import java.util.List;

// O cursa de-a mea, cu traseul parcurs
public class RideDetailsResponse {

    private final RideResponse ride;
    private final List<RoutePointResponse> points;

    public RideDetailsResponse(RideResponse ride, List<RoutePointResponse> points) {
        this.ride = ride;
        this.points = points;
    }

    public RideResponse getRide() {
        return ride;
    }

    public List<RoutePointResponse> getPoints() {
        return points;
    }
}
