package com.motolink.user;

import com.motolink.favorite.FavoriteRepository;
import com.motolink.friend.FriendshipRepository;
import com.motolink.ride.RideRepository;
import com.motolink.route.RouteRepository;
import com.motolink.user.dto.UserStatsResponse;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

// Cifrele din pagina de profil, adunate din mai multe module
@Service
public class UserStatsService {

    private final FriendshipRepository friendshipRepository;
    private final RouteRepository routeRepository;
    private final FavoriteRepository favoriteRepository;
    private final RideRepository rideRepository;

    public UserStatsService(FriendshipRepository friendshipRepository, RouteRepository routeRepository,
                            FavoriteRepository favoriteRepository, RideRepository rideRepository) {
        this.friendshipRepository = friendshipRepository;
        this.routeRepository = routeRepository;
        this.favoriteRepository = favoriteRepository;
        this.rideRepository = rideRepository;
    }

    @Transactional(readOnly = true)
    public UserStatsResponse getStats(Long userId) {
        return new UserStatsResponse(
                friendshipRepository.countFriends(userId),
                routeRepository.countByCreatedById(userId),
                favoriteRepository.countByUserId(userId),
                rideRepository.countByUserIdAndEndedAtIsNotNull(userId),
                rideRepository.sumDistanceMeters(userId) / 1000);
    }
}
