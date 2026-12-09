package com.motolink.route;

import com.motolink.common.exception.NotFoundException;
import com.motolink.route.dto.RouteDetailsResponse;
import com.motolink.route.dto.RoutePointResponse;
import com.motolink.route.dto.RouteSummaryResponse;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class RouteService {

    private final RouteRepository routeRepository;

    public RouteService(RouteRepository routeRepository) {
        this.routeRepository = routeRepository;
    }

    @Transactional(readOnly = true)
    public List<RouteSummaryResponse> getAllRoutes() {
        return routeRepository.findAll().stream()
                .map(this::toSummary)
                .toList();
    }

    @Transactional(readOnly = true)
    public RouteDetailsResponse getRoute(Long id) {
        Route route = routeRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Traseul nu exista"));
        return toDetails(route);
    }

    private RouteSummaryResponse toSummary(Route route) {
        return new RouteSummaryResponse(
                route.getId(),
                route.getName(),
                route.getCity(),
                route.getLengthKm(),
                route.getDurationMinutes(),
                route.getRouteType(),
                route.getDifficulty(),
                route.getRoadCondition());
    }

    private RouteDetailsResponse toDetails(Route route) {
        List<String> facilities = route.getFacilities().stream()
                .map(Enum::name)
                .toList();
        List<RoutePointResponse> points = route.getPoints().stream()
                .map(p -> new RoutePointResponse(p.getLatitude(), p.getLongitude()))
                .toList();
        String createdByUsername = route.getCreatedBy() != null
                ? route.getCreatedBy().getUsername()
                : null;

        return new RouteDetailsResponse(
                route.getId(),
                route.getName(),
                route.getDescription(),
                route.getCity(),
                route.getLengthKm(),
                route.getDurationMinutes(),
                route.getRouteType(),
                route.getDifficulty(),
                route.getRoadCondition(),
                facilities,
                points,
                createdByUsername,
                route.getCreatedAt());
    }
}