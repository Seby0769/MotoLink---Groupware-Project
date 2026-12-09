package com.motolink.spot;

import com.motolink.spot.dto.SpotDetailsResponse;
import com.motolink.spot.dto.SpotSummaryResponse;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/spots")
public class SpotController {

    private final SpotService spotService;

    public SpotController(SpotService spotService) {
        this.spotService = spotService;
    }

    @GetMapping
    public List<SpotSummaryResponse> getAllSpots() {
        return spotService.getAllSpots();
    }

    @GetMapping("/{id}")
    public SpotDetailsResponse getSpot(@PathVariable Long id) {
        return spotService.getSpot(id);
    }
}