package com.motolink.spot;

import com.motolink.security.CurrentUser;
import com.motolink.spot.dto.ParkingUpdateRequest;
import com.motolink.spot.dto.SpotDetailsResponse;
import com.motolink.spot.dto.SpotRequest;
import com.motolink.spot.dto.SpotSummaryResponse;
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
@RequestMapping("/api/spots")
public class SpotController {

    private final SpotService spotService;

    public SpotController(SpotService spotService) {
        this.spotService = spotService;
    }

    // Toate filtrele sunt optionale, ex.
    // /api/spots?search=bicaz&facilities=CAFE,TOILET
    @GetMapping
    public List<SpotSummaryResponse> getSpots(@AuthenticationPrincipal CurrentUser currentUser,
                    @RequestParam(required = false) String search,
                    @RequestParam(required = false) Set<Facility> facilities) {
        return spotService.getSpots(currentUser.getId(), search, facilities);
    }

    @GetMapping("/{id}")
    public SpotDetailsResponse getSpot(@AuthenticationPrincipal CurrentUser currentUser, @PathVariable Long id) {
        return spotService.getSpot(currentUser.getId(), id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public SpotDetailsResponse createSpot(@AuthenticationPrincipal CurrentUser currentUser,
                                          @Valid @RequestBody SpotRequest request) {
        return spotService.createSpot(currentUser.getId(), request);
    }

    // Modificarea si stergerea: doar autorul (altfel 403)
    @PutMapping("/{id}")
    public SpotDetailsResponse updateSpot(@AuthenticationPrincipal CurrentUser currentUser, @PathVariable Long id,
                                          @Valid @RequestBody SpotRequest request) {
        return spotService.updateSpot(currentUser.getId(), id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteSpot(@AuthenticationPrincipal CurrentUser currentUser, @PathVariable Long id) {
        spotService.deleteSpot(currentUser.getId(), id);
    }

    @PutMapping("/{id}/parking")
    public SpotDetailsResponse updateParking(@AuthenticationPrincipal CurrentUser currentUser, @PathVariable Long id,
                                             @Valid @RequestBody ParkingUpdateRequest request) {
        return spotService.updateParking(currentUser.getId(), id, request.getParkingFree());
    }
}
