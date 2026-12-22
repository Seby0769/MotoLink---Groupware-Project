package com.motolink.spot;

import com.motolink.common.exception.NotFoundException;
import com.motolink.spot.dto.SpotDetailsResponse;
import com.motolink.spot.dto.SpotSummaryResponse;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class SpotService {

    private final SpotRepository spotRepository;

    public SpotService(SpotRepository spotRepository) {
        this.spotRepository = spotRepository;
    }

    @Transactional(readOnly = true)
    public List<SpotSummaryResponse> getAllSpots() {
        return spotRepository.findAll().stream()
                .map(this::toSummary)
                .toList();
    }

    @Transactional(readOnly = true)
    public SpotDetailsResponse getSpot(Long id) {
        Spot spot = spotRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Spotul nu exista"));
        return toDetails(spot);
    }

    private SpotSummaryResponse toSummary(Spot spot) {
        return new SpotSummaryResponse(
                spot.getId(),
                spot.getName(),
                spot.getCity(),
                spot.getLatitude(),
                spot.getLongitude());
    }

    private SpotDetailsResponse toDetails(Spot spot) {
        List<String> facilities = spot.getFacilities().stream()
                .map(Enum::name)
                .toList();
        String createdByUsername = spot.getCreatedBy() != null
                ? spot.getCreatedBy().getUsername()
                : null;

        return new SpotDetailsResponse(
                spot.getId(),
                spot.getName(),
                spot.getDescription(),
                spot.getCity(),
                spot.getLatitude(),
                spot.getLongitude(),
                facilities,
                spot.getParkingTotal(),
                spot.getParkingFree(),
                spot.getParkingFee(),
                spot.getParkingSurface(),
                spot.getParkingCctv(),
                spot.getParkingCovered(),
                createdByUsername,
                spot.getCreatedAt());
    }
}