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
}
