package com.motolink.ride;

import com.motolink.common.exception.ConflictException;
import com.motolink.common.exception.NotFoundException;
import com.motolink.friend.FriendService;
import com.motolink.notification.NotificationService;
import com.motolink.ride.dto.FriendRideResponse;
import com.motolink.ride.dto.RideDetailsResponse;
import com.motolink.ride.dto.RideLocationRequest;
import com.motolink.ride.dto.RideResponse;
import com.motolink.route.dto.RoutePointResponse;
import com.motolink.user.User;
import com.motolink.user.UserRepository;
import com.motolink.user.dto.UserSummaryResponse;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class RideService {

    private static final String RIDES_CHANNEL = "/queue/rides";

    private final RideRepository rideRepository;
    private final RidePointRepository ridePointRepository;
    private final UserRepository userRepository;
    private final FriendService friendService;
    private final NotificationService notificationService;

    public RideService(RideRepository rideRepository, RidePointRepository ridePointRepository,
                       UserRepository userRepository, FriendService friendService,
                       NotificationService notificationService) {
        this.rideRepository = rideRepository;
        this.ridePointRepository = ridePointRepository;
        this.userRepository = userRepository;
        this.friendService = friendService;
        this.notificationService = notificationService;
    }

    // ---------- Cursa mea ----------

    @Transactional
    public RideResponse start(Long userId) {
        User user = lockUser(userId);
        if (rideRepository.findByUserIdAndEndedAtIsNull(userId).isPresent()) {
            throw new ConflictException("Ai deja o cursa activa");
        }
        return notifyFriends(rideRepository.save(new Ride(user)));
    }

    @Transactional
    public RideResponse updateLocation(Long userId, RideLocationRequest request) {
        lockUser(userId);
        Ride ride = findActive(userId);
        ride.moveTo(request.getLatitude(), request.getLongitude(), request.getSpeedKmh());
        ridePointRepository.save(new RidePoint(ride, request.getLatitude(), request.getLongitude()));
        return notifyFriends(ride);
    }

    @Transactional
    public RideResponse stop(Long userId) {
        lockUser(userId);
        Ride ride = findActive(userId);
        ride.end();
        return notifyFriends(ride);
    }

    @Transactional(readOnly = true)
    public RideResponse getCurrent(Long userId) {
        return toResponse(findActive(userId));
    }

    // Cursele terminate, cele mai noi primele
    @Transactional(readOnly = true)
    public List<RideResponse> getHistory(Long userId) {
        return rideRepository.findByUserIdAndEndedAtIsNotNullOrderByIdDesc(userId).stream()
                .map(RideService::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public RideDetailsResponse getRide(Long userId, Long rideId) {
        Ride ride = rideRepository.findByIdAndUserId(rideId, userId)
                .orElseThrow(() -> new NotFoundException("Cursa nu exista"));
        List<RoutePointResponse> points = ridePointRepository.findByRideIdOrderById(rideId).stream()
                .map(point -> new RoutePointResponse(point.getLatitude(), point.getLongitude()))
                .toList();
        return new RideDetailsResponse(toResponse(ride), points);
    }

    // ---------- Cursele prietenilor ----------

    @Transactional(readOnly = true)
    public List<FriendRideResponse> getFriendsRides(Long userId) {
        List<Long> friendIds = friendService.findFriends(userId).stream().map(User::getId).toList();
        return rideRepository.findByUserIdInAndEndedAtIsNull(friendIds).stream()
                .map(ride -> new FriendRideResponse(UserSummaryResponse.from(ride.getUser()), toResponse(ride)))
                .toList();
    }

    // ---------- Metode ajutatoare ----------

    // Cererile aceluiasi user se executa pe rand (vezi UserRepository.findByIdForUpdate)
    private User lockUser(Long userId) {
        return userRepository.findByIdForUpdate(userId)
                .orElseThrow(() -> new NotFoundException("Userul nu exista"));
    }

    private Ride findActive(Long userId) {
        return rideRepository.findByUserIdAndEndedAtIsNull(userId)
                .orElseThrow(() -> new NotFoundException("Nu ai o cursa activa"));
    }

    private RideResponse notifyFriends(Ride ride) {
        RideResponse response = toResponse(ride);
        User user = ride.getUser();
        notificationService.sendAfterCommit(friendService.findFriends(user.getId()), RIDES_CHANNEL,
                new FriendRideResponse(UserSummaryResponse.from(user), response));
        return response;
    }

    private static RideResponse toResponse(Ride ride) {
        return new RideResponse(ride.getId(), ride.isActive(), ride.getStartedAt(), ride.getEndedAt(),
                ride.getDistanceMeters() / 1000, ride.getLatitude(), ride.getLongitude(),
                ride.getSpeedKmh(), ride.getLastUpdateAt());
    }
}
