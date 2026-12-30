package com.motolink.favorite;

import com.motolink.common.exception.NotFoundException;
import com.motolink.favorite.dto.FavoritesResponse;
import com.motolink.route.Route;
import com.motolink.route.RouteRepository;
import com.motolink.route.RouteService;
import com.motolink.spot.Spot;
import com.motolink.spot.SpotRepository;
import com.motolink.spot.SpotService;
import com.motolink.user.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class FavoriteService {

    private final FavoriteRepository favoriteRepository;
    private final UserRepository userRepository;
    private final SpotRepository spotRepository;
    private final RouteRepository routeRepository;
    private final SpotService spotService;
    private final RouteService routeService;

    public FavoriteService(FavoriteRepository favoriteRepository, UserRepository userRepository,
                           SpotRepository spotRepository, RouteRepository routeRepository,
                           SpotService spotService, RouteService routeService) {
        this.favoriteRepository = favoriteRepository;
        this.userRepository = userRepository;
        this.spotRepository = spotRepository;
        this.routeRepository = routeRepository;
        this.spotService = spotService;
        this.routeService = routeService;
    }

    @Transactional(readOnly = true)
    public FavoritesResponse getFavorites(Long userId) {
        return new FavoritesResponse(
                spotService.toSummaries(favoriteRepository.findSpots(userId), userId),
                routeService.toSummaries(favoriteRepository.findRoutes(userId), userId));
    }

    // Daca e deja la favorite, nu se schimba nimic
    @Transactional
    public void addSpot(Long userId, Long spotId) {
        Spot spot = spotRepository.findById(spotId)
                .orElseThrow(() -> new NotFoundException("Spotul nu exista"));
        if (!favoriteRepository.existsByUserIdAndSpotId(userId, spotId)) {
            favoriteRepository.save(new Favorite(userRepository.getReferenceById(userId), spot));
        }
    }

    @Transactional
    public void removeSpot(Long userId, Long spotId) {
        favoriteRepository.deleteByUserIdAndSpotId(userId, spotId);
    }

    // Daca e deja la favorite, nu se schimba nimic
    @Transactional
    public void addRoute(Long userId, Long routeId) {
        Route route = routeRepository.findById(routeId)
                .orElseThrow(() -> new NotFoundException("Traseul nu exista"));
        if (!favoriteRepository.existsByUserIdAndRouteId(userId, routeId)) {
            favoriteRepository.save(new Favorite(userRepository.getReferenceById(userId), route));
        }
    }

    @Transactional
    public void removeRoute(Long userId, Long routeId) {
        favoriteRepository.deleteByUserIdAndRouteId(userId, routeId);
    }
}
