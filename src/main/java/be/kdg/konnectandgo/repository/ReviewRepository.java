package be.kdg.konnectandgo.repository;

import be.kdg.konnectandgo.domain.Review;
import be.kdg.konnectandgo.domain.ReviewType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface ReviewRepository extends JpaRepository<Review, Long> {

    @Query("SELECT AVG(r.rating) FROM Review r WHERE r.reviewee.userId = :userId AND r.reviewType = :type")
    Optional<Double> findAverageRatingByRevieweeAndType(@Param("userId") Long userId, @Param("type") ReviewType type);

    @Query("SELECT COUNT(r) > 0 FROM Review r WHERE r.reviewer.userId = :reviewerId AND r.reviewee.userId = :revieweeId")
    boolean existsByReviewerUserIdAndRevieweeUserId(@Param("reviewerId") Long reviewerId, @Param("revieweeId") Long revieweeId);

    @Query("SELECT COUNT(r) > 0 FROM Review r WHERE r.reviewer.userId = :reviewerId AND r.reviewee.userId = :revieweeId AND r.travelGroup.travelGroupId = :travelGroupId")
    boolean existsByReviewerUserIdAndRevieweeUserIdAndTravelGroupId(@Param("reviewerId") Long reviewerId, @Param("revieweeId") Long revieweeId, @Param("travelGroupId") Long travelGroupId);
}
