package com.motolink.route;

import com.motolink.common.TextUtils;
import com.motolink.common.exception.NotFoundException;
import com.motolink.favorite.FavoriteRepository;
import com.motolink.review.RatingStats;
import com.motolink.review.ReviewRepository;
import com.motolink.route.dto.RouteDetailsResponse;
import com.motolink.route.dto.RoutePointResponse;
import com.motolink.route.dto.RouteRequest;
import com.motolink.route.dto.RouteSummaryResponse;
import com.motolink.spot.Facility;
import com.motolink.user.UserRepository;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class RouteService {

    private final RouteRepository routeRepository;
    private final UserRepository userRepository;
    private final FavoriteRepository favoriteRepository;
    private final ReviewRepository reviewRepository;

    public RouteService(RouteRepository routeRepository, UserRepository userRepository,
                       FavoriteRepository favoriteRepository, ReviewRepository reviewRepository) {
        this.routeRepository = routeRepository;
        this.userRepository = userRepository;
        this.favoriteRepository = favoriteRepository;
        this.reviewRepository = reviewRepository;
    }

    // ---------- Citire ----------

    // Filtrele sunt optionale; un filtru null sau gol inseamna "orice valoare"
    @Transactional(readOnly = true)
    public List<RouteSummaryResponse> getRoutes(Long userId, Set<RouteType> types, Set<Difficulty> difficulties,
                                                Set<RoadCondition> roadConditions, Double maxLengthKm,
                                                Set<Facility> facilities) {
        List<Route> routes = routeRepository.findAll(
                matches(types, difficulties, roadConditions, maxLengthKm, facilities), Sort.by("id"));
        return toSummaries(routes, userId);
    }

    @Transactional(readOnly = true)
    public RouteDetailsResponse getRoute(Long userId, Long id) {
        return toDetails(findRoute(id), userId);
    }

    // Lista scurta, cu rating si favorite. Le citim o singura data pentru toata lista,
    // nu cate o interogare pentru fiecare element.
    @Transactional(readOnly = true)
    public List<RouteSummaryResponse> toSummaries(List<Route> routes, Long userId) {
        List<Long> ids = routes.stream().map(Route::getId).toList();
        Map<Long, RatingStats> ratings = reviewRepository.findRouteRatings(ids).stream()
                .collect(Collectors.toMap(RatingStats::getTargetId, stats -> stats));
        Set<Long> favoriteIds = favoriteRepository.findRouteIds(userId);
        return routes.stream()
                .map(route -> toSummary(route, ratings.get(route.getId()), favoriteIds.contains(route.getId())))
                .toList();
    }

    // ---------- Adaugare si modificare ----------

    @Transactional
    public RouteDetailsResponse createRoute(Long userId, RouteRequest request) {
        Route route = new Route();
        route.setCreatedBy(userRepository.getReferenceById(userId));
        applyRequest(route, request);
        return toDetails(routeRepository.save(route), userId);
    }

    @Transactional
    public RouteDetailsResponse updateRoute(Long userId, Long id, RouteRequest request) {
        Route route = findOwnRoute(userId, id);
        applyRequest(route, request);
        return toDetails(route, userId);
    }

    @Transactional
    public void deleteRoute(Long userId, Long id) {
        Route route = findOwnRoute(userId, id);
        // Intai ce depinde de traseu, altfel baza de date refuza stergerea
        favoriteRepository.deleteByRouteId(id);
        reviewRepository.deleteByRouteId(id);
        routeRepository.delete(route);
    }

    // ---------- Metode ajutatoare ----------

    private Route findRoute(Long id) {
        return routeRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Traseul nu exista"));
    }

    // Doar autorul poate modifica sau sterge; datele de test nu au autor
    private Route findOwnRoute(Long userId, Long id) {
        Route route = findRoute(id);
        if (route.getCreatedBy() == null || !route.getCreatedBy().getId().equals(userId)) {
            throw new AccessDeniedException("Nu esti autorul");
        }
        return route;
    }

    // Construieste conditia WHERE doar din filtrele primite. La tip, dificultate si asfalt
    // ajunge sa se potriveasca una dintre valori; facilitatile trebuie sa existe toate.
    private static Specification<Route> matches(Set<RouteType> types, Set<Difficulty> difficulties,
                                                Set<RoadCondition> roadConditions, Double maxLengthKm,
                                                Set<Facility> facilities) {
        return (root, query, builder) -> {
            List<Predicate> conditions = new ArrayList<>();
            if (types != null && !types.isEmpty()) {
                conditions.add(root.get("routeType").in(types));
            }
            if (difficulties != null && !difficulties.isEmpty()) {
                conditions.add(root.get("difficulty").in(difficulties));
            }
            if (roadConditions != null && !roadConditions.isEmpty()) {
                conditions.add(root.get("roadCondition").in(roadConditions));
            }
            if (maxLengthKm != null) {
                conditions.add(builder.lessThanOrEqualTo(root.<Double>get("lengthKm"), maxLengthKm));
            }
            if (facilities != null) {
                for (Facility facility : facilities) {
                    conditions.add(builder.isMember(facility, root.<Set<Facility>>get("facilities")));
                }
            }
            return builder.and(conditions.toArray(new Predicate[0]));
        };
    }

    private static void applyRequest(Route route, RouteRequest request) {
        route.setName(TextUtils.clean(request.getName()));
        route.setDescription(TextUtils.clean(request.getDescription()));
        route.setCity(TextUtils.clean(request.getCity()));
        route.setLengthKm(request.getLengthKm());
        route.setDurationMinutes(request.getDurationMinutes());
        route.setRouteType(request.getRouteType());
        route.setDifficulty(request.getDifficulty());
        route.setRoadCondition(request.getRoadCondition());
        route.setFacilities(request.getFacilities() == null ? new HashSet<>() : new HashSet<>(request.getFacilities()));
        route.setPoints(request.getPoints().stream()
                .map(point -> new RoutePoint(point.getLatitude(), point.getLongitude()))
                .collect(Collectors.toCollection(ArrayList::new)));
    }

    private static RouteSummaryResponse toSummary(Route route, RatingStats rating, boolean favorite) {
        return new RouteSummaryResponse(
                route.getId(),
                route.getName(),
                route.getCity(),
                route.getLengthKm(),
                route.getDurationMinutes(),
                route.getRouteType(),
                route.getDifficulty(),
                route.getRoadCondition(),
                rating == null ? null : rating.getAverage(),
                rating == null ? 0 : rating.getTotal(),
                favorite);
    }

    private RouteDetailsResponse toDetails(Route route, Long userId) {
        RatingStats rating = reviewRepository.findRouteRatings(List.of(route.getId())).stream()
                .findFirst()
                .orElse(null);
        List<String> facilities = route.getFacilities().stream()
                .map(Enum::name)
                .sorted()
                .toList();
        List<RoutePointResponse> points = route.getPoints().stream()
                .map(point -> new RoutePointResponse(point.getLatitude(), point.getLongitude()))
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
                route.getCreatedAt(),
                rating == null ? null : rating.getAverage(),
                rating == null ? 0 : rating.getTotal(),
                favoriteRepository.existsByUserIdAndRouteId(userId, route.getId()));
    }
}
