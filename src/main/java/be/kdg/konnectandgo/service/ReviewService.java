package be.kdg.konnectandgo.service;

import be.kdg.konnectandgo.domain.Review;
import be.kdg.konnectandgo.domain.ReviewType;
import be.kdg.konnectandgo.domain.TravelGroup;
import be.kdg.konnectandgo.domain.TravelGroupMember;
import be.kdg.konnectandgo.domain.User;
import be.kdg.konnectandgo.repository.ReviewRepository;
import be.kdg.konnectandgo.repository.TravelGroupRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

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

    public boolean hasReviewedInGroup(Long reviewerId, Long revieweeId, Long travelGroupId) {
        return reviewRepository.existsByReviewerUserIdAndRevieweeUserIdAndTravelGroupId(reviewerId, revieweeId, travelGroupId);
    }

    @Transactional(readOnly = true)
    public Map<TravelGroup, List<User>> getReviewableGroupsForUser(Long userId) {
        List<TravelGroup> finishedGroups = travelGroupRepository.findFinishedGroupsByMemberUserId(userId)
                .stream()
                .filter(g -> g.getMembers().stream()
                        .anyMatch(m -> m.getUser().getUserId().equals(userId)
                                && !Boolean.FALSE.equals(m.getConfirmed())))
                .toList();

        Map<TravelGroup, List<User>> reviewableGroups = new HashMap<>();
        for (TravelGroup group : finishedGroups) {
            List<User> membersToReview = group.getMembers().stream()
                    .map(TravelGroupMember::getUser)
                    .filter(u -> !u.getUserId().equals(userId))
                    .filter(u -> !hasReviewedInGroup(userId, u.getUserId(), group.getTravelGroupId()))
                    .collect(Collectors.toList());
            if (!membersToReview.isEmpty()) {
                reviewableGroups.put(group, membersToReview);
            }
        }
        return reviewableGroups;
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
