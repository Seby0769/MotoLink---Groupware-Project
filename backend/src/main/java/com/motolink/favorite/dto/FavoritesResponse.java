package com.motolink.favorite.dto;

import com.motolink.route.dto.RouteSummaryResponse;
import com.motolink.spot.dto.SpotSummaryResponse;

import java.util.List;

// Favoritele mele, cele mai noi primele
public class FavoritesResponse {

    private final List<SpotSummaryResponse> spots;
    private final List<RouteSummaryResponse> routes;

    public FavoritesResponse(List<SpotSummaryResponse> spots, List<RouteSummaryResponse> routes) {
        this.spots = spots;
        this.routes = routes;
    }

    public List<SpotSummaryResponse> getSpots() {
        return spots;
    }

    public List<RouteSummaryResponse> getRoutes() {
        return routes;
    }
}
