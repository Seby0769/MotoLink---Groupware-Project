package com.motolink.review;

import com.motolink.common.TextUtils;
import com.motolink.common.exception.ConflictException;
import com.motolink.common.exception.NotFoundException;
import com.motolink.review.dto.ReviewRequest;
import com.motolink.review.dto.ReviewResponse;
import com.motolink.route.Route;
import com.motolink.route.RouteRepository;
import com.motolink.spot.Spot;
import com.motolink.spot.SpotRepository;
import com.motolink.user.UserRepository;
import com.motolink.user.dto.UserSummaryResponse;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ReviewService {

    private final ReviewRepository reviewRepository;
    private final UserRepository userRepository;
    private final SpotRepository spotRepository;
    private final RouteRepository routeRepository;

    public ReviewService(ReviewRepository reviewRepository, UserRepository userRepository,
                         SpotRepository spotRepository, RouteRepository routeRepository) {
        this.reviewRepository = reviewRepository;
        this.userRepository = userRepository;
        this.spotRepository = spotRepository;
        this.routeRepository = routeRepository;
    }

    // ---------- Spoturi ----------

    @Transactional(readOnly = true)
    public List<ReviewResponse> getSpotReviews(Long spotId) {
        findSpot(spotId);
        return reviewRepository.findBySpotIdOrderByIdDesc(spotId).stream()
                .map(ReviewService::toResponse)
                .toList();
    }

    @Transactional
    public ReviewResponse addSpotReview(Long userId, Long spotId, ReviewRequest request) {
        Spot spot = findSpot(spotId);
        if (reviewRepository.existsByAuthorIdAndSpotId(userId, spotId)) {
            throw new ConflictException("Ai scris deja o recenzie aici");
        }
        return save(new Review(userRepository.getReferenceById(userId), spot), request);
    }

    // ---------- Trasee ----------

    @Transactional(readOnly = true)
    public List<ReviewResponse> getRouteReviews(Long routeId) {
        findRoute(routeId);
        return reviewRepository.findByRouteIdOrderByIdDesc(routeId).stream()
                .map(ReviewService::toResponse)
                .toList();
    }

    @Transactional
    public ReviewResponse addRouteReview(Long userId, Long routeId, ReviewRequest request) {
        Route route = findRoute(routeId);
        if (reviewRepository.existsByAuthorIdAndRouteId(userId, routeId)) {
            throw new ConflictException("Ai scris deja o recenzie aici");
        }
        return save(new Review(userRepository.getReferenceById(userId), route), request);
    }

    // ---------- Recenzia mea ----------

    @Transactional
    public ReviewResponse updateReview(Long userId, Long reviewId, ReviewRequest request) {
        return save(findOwnReview(userId, reviewId), request);
    }

    @Transactional
    public void deleteReview(Long userId, Long reviewId) {
        reviewRepository.delete(findOwnReview(userId, reviewId));
    }

    // ---------- Metode ajutatoare ----------

    private Spot findSpot(Long spotId) {
        return spotRepository.findById(spotId)
                .orElseThrow(() -> new NotFoundException("Spotul nu exista"));
    }

    private Route findRoute(Long routeId) {
        return routeRepository.findById(routeId)
                .orElseThrow(() -> new NotFoundException("Traseul nu exista"));
    }

    private Review findOwnReview(Long userId, Long reviewId) {
        Review review = reviewRepository.findById(reviewId)
                .orElseThrow(() -> new NotFoundException("Recenzia nu exista"));
        if (!review.getAuthor().getId().equals(userId)) {
            throw new AccessDeniedException("Nu este recenzia ta");
        }
        return review;
    }

    private ReviewResponse save(Review review, ReviewRequest request) {
        review.setRating(request.getRating());
        review.setText(TextUtils.clean(request.getText()));
        return toResponse(reviewRepository.save(review));
    }

    private static ReviewResponse toResponse(Review review) {
        return new ReviewResponse(review.getId(), UserSummaryResponse.from(review.getAuthor()),
                review.getRating(), review.getText(), review.getCreatedAt());
    }
}
