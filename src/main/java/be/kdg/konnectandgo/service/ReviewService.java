package be.kdg.konnectandgo.service;

import be.kdg.konnectandgo.domain.ReviewType;
import be.kdg.konnectandgo.repository.ReviewRepository;
import org.springframework.stereotype.Service;

@Service
public class ReviewService {

    private final ReviewRepository reviewRepository;

    public ReviewService(ReviewRepository reviewRepository) {
        this.reviewRepository = reviewRepository;
    }

    public String getStarRating(Long userId, ReviewType type) {
        return reviewRepository.findAverageRatingByRevieweeAndType(userId, type)
                .map(avg -> "⭐".repeat((int) Math.round(avg)))
                .orElse("No reviews yet");
    }
}
