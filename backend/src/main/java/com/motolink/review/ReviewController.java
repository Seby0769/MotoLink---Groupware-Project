package com.motolink.review;

import com.motolink.review.dto.ReviewRequest;
import com.motolink.review.dto.ReviewResponse;
import com.motolink.security.CurrentUser;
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
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api")
public class ReviewController {

    private final ReviewService reviewService;

    public ReviewController(ReviewService reviewService) {
        this.reviewService = reviewService;
    }

    @GetMapping("/spots/{spotId}/reviews")
    public List<ReviewResponse> getSpotReviews(@PathVariable Long spotId) {
        return reviewService.getSpotReviews(spotId);
    }

    @PostMapping("/spots/{spotId}/reviews")
    @ResponseStatus(HttpStatus.CREATED)
    public ReviewResponse addSpotReview(@AuthenticationPrincipal CurrentUser currentUser,
                                        @PathVariable Long spotId,
                                        @Valid @RequestBody ReviewRequest request) {
        return reviewService.addSpotReview(currentUser.getId(), spotId, request);
    }

    @GetMapping("/routes/{routeId}/reviews")
    public List<ReviewResponse> getRouteReviews(@PathVariable Long routeId) {
        return reviewService.getRouteReviews(routeId);
    }

    @PostMapping("/routes/{routeId}/reviews")
    @ResponseStatus(HttpStatus.CREATED)
    public ReviewResponse addRouteReview(@AuthenticationPrincipal CurrentUser currentUser,
                                        @PathVariable Long routeId,
                                        @Valid @RequestBody ReviewRequest request) {
        return reviewService.addRouteReview(currentUser.getId(), routeId, request);
    }

    @PutMapping("/reviews/{id}")
    public ReviewResponse updateReview(@AuthenticationPrincipal CurrentUser currentUser, @PathVariable Long id,
                                       @Valid @RequestBody ReviewRequest request) {
        return reviewService.updateReview(currentUser.getId(), id, request);
    }

    @DeleteMapping("/reviews/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteReview(@AuthenticationPrincipal CurrentUser currentUser, @PathVariable Long id) {
        reviewService.deleteReview(currentUser.getId(), id);
    }
}
