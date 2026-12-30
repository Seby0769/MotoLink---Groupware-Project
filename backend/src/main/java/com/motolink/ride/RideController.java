package com.motolink.ride;

import com.motolink.ride.dto.FriendRideResponse;
import com.motolink.ride.dto.RideDetailsResponse;
import com.motolink.ride.dto.RideLocationRequest;
import com.motolink.ride.dto.RideResponse;
import com.motolink.security.CurrentUser;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/rides")
public class RideController {

    private final RideService rideService;

    public RideController(RideService rideService) {
        this.rideService = rideService;
    }

    // ---------- Cursa mea ----------

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public RideResponse start(@AuthenticationPrincipal CurrentUser currentUser) {
        return rideService.start(currentUser.getId());
    }

    // 404 daca nu am o cursa activa
    @GetMapping("/current")
    public RideResponse getCurrent(@AuthenticationPrincipal CurrentUser currentUser) {
        return rideService.getCurrent(currentUser.getId());
    }

    @PostMapping("/current/location")
    public RideResponse updateLocation(@AuthenticationPrincipal CurrentUser currentUser,
                                       @Valid @RequestBody RideLocationRequest request) {
        return rideService.updateLocation(currentUser.getId(), request);
    }

    @PostMapping("/current/stop")
    public RideResponse stop(@AuthenticationPrincipal CurrentUser currentUser) {
        return rideService.stop(currentUser.getId());
    }

    // ---------- Istoric ----------

    @GetMapping
    public List<RideResponse> getHistory(@AuthenticationPrincipal CurrentUser currentUser) {
        return rideService.getHistory(currentUser.getId());
    }

    @GetMapping("/{id}")
    public RideDetailsResponse getRide(@AuthenticationPrincipal CurrentUser currentUser, @PathVariable Long id) {
        return rideService.getRide(currentUser.getId(), id);
    }

    // ---------- Prietenii aflati acum pe drum ----------

    @GetMapping("/friends")
    public List<FriendRideResponse> getFriendsRides(@AuthenticationPrincipal CurrentUser currentUser) {
        return rideService.getFriendsRides(currentUser.getId());
    }
}
