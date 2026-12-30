package com.motolink.spot;

import com.motolink.common.TextUtils;
import com.motolink.common.exception.BadRequestException;
import com.motolink.common.exception.NotFoundException;
import com.motolink.favorite.FavoriteRepository;
import com.motolink.review.RatingStats;
import com.motolink.review.ReviewRepository;
import com.motolink.spot.dto.SpotDetailsResponse;
import com.motolink.spot.dto.SpotRequest;
import com.motolink.spot.dto.SpotSummaryResponse;
import com.motolink.user.UserRepository;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class SpotService {

    private final SpotRepository spotRepository;
    private final UserRepository userRepository;
    private final FavoriteRepository favoriteRepository;
    private final ReviewRepository reviewRepository;

    public SpotService(SpotRepository spotRepository, UserRepository userRepository,
                       FavoriteRepository favoriteRepository, ReviewRepository reviewRepository) {
        this.spotRepository = spotRepository;
        this.userRepository = userRepository;
        this.favoriteRepository = favoriteRepository;
        this.reviewRepository = reviewRepository;
    }

    // ---------- Citire ----------

    // Filtrele sunt optionale: search (text din nume sau oras) si facilities (le are pe toate)
    @Transactional(readOnly = true)
    public List<SpotSummaryResponse> getSpots(Long userId, String search, Set<Facility> facilities) {
        List<Spot> spots = spotRepository.findAll(matches(TextUtils.clean(search), facilities), Sort.by("id"));
        return toSummaries(spots, userId);
    }

    @Transactional(readOnly = true)
    public SpotDetailsResponse getSpot(Long userId, Long id) {
        return toDetails(findSpot(id), userId);
    }

    // Lista scurta, cu rating si favorite. Le citim o singura data pentru toata lista,
    // nu cate o interogare pentru fiecare element.
    @Transactional(readOnly = true)
    public List<SpotSummaryResponse> toSummaries(List<Spot> spots, Long userId) {
        List<Long> ids = spots.stream().map(Spot::getId).toList();
        Map<Long, RatingStats> ratings = reviewRepository.findSpotRatings(ids).stream()
                .collect(Collectors.toMap(RatingStats::getTargetId, stats -> stats));
        Set<Long> favoriteIds = favoriteRepository.findSpotIds(userId);
        return spots.stream()
                .map(spot -> toSummary(spot, ratings.get(spot.getId()), favoriteIds.contains(spot.getId())))
                .toList();
    }

    // ---------- Adaugare si modificare ----------

    @Transactional
    public SpotDetailsResponse createSpot(Long userId, SpotRequest request) {
        Spot spot = new Spot();
        spot.setCreatedBy(userRepository.getReferenceById(userId));
        applyRequest(spot, request);
        return toDetails(spotRepository.save(spot), userId);
    }

    @Transactional
    public SpotDetailsResponse updateSpot(Long userId, Long id, SpotRequest request) {
        Spot spot = findOwnSpot(userId, id);
        applyRequest(spot, request);
        return toDetails(spot, userId);
    }

    @Transactional
    public void deleteSpot(Long userId, Long id) {
        Spot spot = findOwnSpot(userId, id);
        // Intai ce depinde de spot, altfel baza de date refuza stergerea
        favoriteRepository.deleteBySpotId(id);
        reviewRepository.deleteBySpotId(id);
        spotRepository.delete(spot);
    }

    // Orice user poate raporta locurile libere, nu doar autorul spotului
    @Transactional
    public SpotDetailsResponse updateParking(Long userId, Long id, Integer parkingFree) {
        Spot spot = findSpot(id);
        checkParking(parkingFree, spot.getParkingTotal());
        spot.setParkingFree(parkingFree);
        spot.setParkingUpdatedAt(Instant.now());
        return toDetails(spot, userId);
    }

    // ---------- Metode ajutatoare ----------

    private Spot findSpot(Long id) {
        return spotRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Spotul nu exista"));
    }

    // Doar autorul poate modifica sau sterge; datele de test nu au autor
    private Spot findOwnSpot(Long userId, Long id) {
        Spot spot = findSpot(id);
        if (spot.getCreatedBy() == null || !spot.getCreatedBy().getId().equals(userId)) {
            throw new AccessDeniedException("Nu esti autorul");
        }
        return spot;
    }

    // Construieste conditia WHERE doar din filtrele primite
    private static Specification<Spot> matches(String search, Set<Facility> facilities) {
        return (root, query, builder) -> {
            List<Predicate> conditions = new ArrayList<>();
            if (search != null) {
                // % si _ au sens special in LIKE, deci le marcam cu ! ca sa fie text obisnuit
                String escaped = search.toLowerCase(Locale.ROOT)
                        .replace("!", "!!").replace("%", "!%").replace("_", "!_");
                String pattern = "%" + escaped + "%";
                conditions.add(builder.or(
                        builder.like(builder.lower(root.get("name")), pattern, '!'),
                        builder.like(builder.lower(root.get("city")), pattern, '!')));
            }
            if (facilities != null) {
                for (Facility facility : facilities) {
                    conditions.add(builder.isMember(facility, root.<Set<Facility>>get("facilities")));
                }
            }
            return builder.and(conditions.toArray(new Predicate[0]));
        };
    }

    private static void applyRequest(Spot spot, SpotRequest request) {
        checkParking(request.getParkingFree(), request.getParkingTotal());
        if (!Objects.equals(spot.getParkingFree(), request.getParkingFree())) {
            spot.setParkingUpdatedAt(request.getParkingFree() == null ? null : Instant.now());
        }
        spot.setName(TextUtils.clean(request.getName()));
        spot.setDescription(TextUtils.clean(request.getDescription()));
        spot.setCity(TextUtils.clean(request.getCity()));
        spot.setLatitude(request.getLatitude());
        spot.setLongitude(request.getLongitude());
        spot.setFacilities(request.getFacilities() == null ? new HashSet<>() : new HashSet<>(request.getFacilities()));
        spot.setParkingTotal(request.getParkingTotal());
        spot.setParkingFree(request.getParkingFree());
        spot.setParkingFee(TextUtils.clean(request.getParkingFee()));
        spot.setParkingSurface(TextUtils.clean(request.getParkingSurface()));
        spot.setParkingCctv(request.getParkingCctv());
        spot.setParkingCovered(request.getParkingCovered());
    }

    private static void checkParking(Integer free, Integer total) {
        if (free != null && (total == null || free > total)) {
            throw new BadRequestException("Locurile libere nu pot depasi totalul locurilor de parcare");
        }
    }

    private static SpotSummaryResponse toSummary(Spot spot, RatingStats rating, boolean favorite) {
        return new SpotSummaryResponse(
                spot.getId(),
                spot.getName(),
                spot.getCity(),
                spot.getLatitude(),
                spot.getLongitude(),
                rating == null ? null : rating.getAverage(),
                rating == null ? 0 : rating.getTotal(),
                favorite);
    }

    private SpotDetailsResponse toDetails(Spot spot, Long userId) {
        RatingStats rating = reviewRepository.findSpotRatings(List.of(spot.getId())).stream()
                .findFirst()
                .orElse(null);
        List<String> facilities = spot.getFacilities().stream()
                .map(Enum::name)
                .sorted()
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
                spot.getParkingUpdatedAt(),
                createdByUsername,
                spot.getCreatedAt(),
                rating == null ? null : rating.getAverage(),
                rating == null ? 0 : rating.getTotal(),
                favoriteRepository.existsByUserIdAndSpotId(userId, spot.getId()));
    }
}
