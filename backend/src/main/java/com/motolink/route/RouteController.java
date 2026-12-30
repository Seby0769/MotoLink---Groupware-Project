package com.motolink.route;

import com.motolink.route.dto.RouteDetailsResponse;
import com.motolink.route.dto.RouteRequest;
import com.motolink.route.dto.RouteSummaryResponse;
import com.motolink.security.CurrentUser;
import com.motolink.spot.Facility;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Set;

@RestController
@RequestMapping("/api/routes")
public class RouteController {

    private final RouteService routeService;

    public RouteController(RouteService routeService) {
        this.routeService = routeService;
    }

    // Toate filtrele sunt optionale, ex.
    // /api/routes?types=TWISTY,SCENIC&difficulties=BEGINNER&maxLengthKm=120&facilities=FUEL
    @GetMapping
    public List<RouteSummaryResponse> getRoutes(@AuthenticationPrincipal CurrentUser currentUser,
                    @RequestParam(required = false) Set<RouteType> types,
                    @RequestParam(required = false) Set<Difficulty> difficulties,
                    @RequestParam(required = false) Set<RoadCondition> roadConditions,
                    @RequestParam(required = false) Double maxLengthKm,
                    @RequestParam(required = false) Set<Facility> facilities) {
        return routeService.getRoutes(currentUser.getId(), types, difficulties, roadConditions,
                maxLengthKm, facilities);
    }

    @GetMapping("/{id}")
    public RouteDetailsResponse getRoute(@AuthenticationPrincipal CurrentUser currentUser, @PathVariable Long id) {
        return routeService.getRoute(currentUser.getId(), id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public RouteDetailsResponse createRoute(@AuthenticationPrincipal CurrentUser currentUser,
                                          @Valid @RequestBody RouteRequest request) {
        return routeService.createRoute(currentUser.getId(), request);
    }

    // Modificarea si stergerea: doar autorul (altfel 403)
    @PutMapping("/{id}")
    public RouteDetailsResponse updateRoute(@AuthenticationPrincipal CurrentUser currentUser, @PathVariable Long id,
                                          @Valid @RequestBody RouteRequest request) {
        return routeService.updateRoute(currentUser.getId(), id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteRoute(@AuthenticationPrincipal CurrentUser currentUser, @PathVariable Long id) {
        routeService.deleteRoute(currentUser.getId(), id);
    }
}
