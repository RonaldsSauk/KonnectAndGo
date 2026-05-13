package be.kdg.konnectandgo.service;

import be.kdg.konnectandgo.domain.Review;
import be.kdg.konnectandgo.domain.ReviewType;
import be.kdg.konnectandgo.domain.TravelGroup;
import be.kdg.konnectandgo.domain.User;
import be.kdg.konnectandgo.repository.ReviewRepository;
import be.kdg.konnectandgo.repository.TravelGroupRepository;
import org.springframework.stereotype.Service;

@Service
public class ReviewService {

    private final ReviewRepository reviewRepository;
    private final UserService userService;
    private final TravelGroupRepository travelGroupRepository;

    public ReviewService(ReviewRepository reviewRepository, UserService userService, TravelGroupRepository travelGroupRepository) {
        this.reviewRepository = reviewRepository;
        this.userService = userService;
        this.travelGroupRepository = travelGroupRepository;
    }

    public String getStarRating(Long userId, ReviewType type) {
        return reviewRepository.findAverageRatingByRevieweeAndType(userId, type)
                .map(avg -> "⭐".repeat((int) Math.round(avg)))
                .orElse("No reviews yet");
    }

    public boolean hasReviewed(Long reviewerId, Long revieweeId) {
        return reviewRepository.existsByReviewerUserIdAndRevieweeUserId(reviewerId, revieweeId);
    }

    public boolean hasReviewedInGroup(Long reviewerId, Long revieweeId, Long travelGroupId) {
        return reviewRepository.existsByReviewerUserIdAndRevieweeUserIdAndTravelGroupId(reviewerId, revieweeId, travelGroupId);
    }

    public void submitReview(Long reviewerId, Long revieweeId, int rating, Long travelGroupId) {
        if (rating < 1 || rating > 5) {
            throw new IllegalArgumentException("Rating must be between 1 and 5");
        }

        if (hasReviewedInGroup(reviewerId, revieweeId, travelGroupId)) {
            return;
        }

        User reviewer = userService.getUserById(reviewerId)
                .orElseThrow(() -> new IllegalArgumentException("Reviewer not found"));
        User reviewee = userService.getUserById(revieweeId)
                .orElseThrow(() -> new IllegalArgumentException("Reviewee not found"));
        TravelGroup group = travelGroupRepository.findById(travelGroupId)
                .orElseThrow(() -> new IllegalArgumentException("Travel group not found"));

        Review review = new Review(reviewer, reviewee, rating, ReviewType.TRAVELLER, group);
        reviewRepository.save(review);
    }
}
