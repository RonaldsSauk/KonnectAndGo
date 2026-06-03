package be.kdg.konnectandgo.service;

import be.kdg.konnectandgo.TestHelper;
import be.kdg.konnectandgo.domain.ReviewType;
import be.kdg.konnectandgo.domain.UserRole;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@ActiveProfiles("test")
class ReviewServiceTest {

    @Autowired
    private ReviewService sut;

    @Autowired
    private TestHelper testHelper;

    @Test
    void shouldThrowForRatingBelowOne() {
        // Arrange

        // Act
        var exception = assertThrows(IllegalArgumentException.class,
                () -> sut.submitReview(1L, 2L, 0, 1L));

        // Assert
        assertEquals("Rating must be between 1 and 5", exception.getMessage());
    }

    @Test
    void shouldThrowForRatingAboveFive() {
        // Arrange

        // Act
        var exception = assertThrows(IllegalArgumentException.class,
                () -> sut.submitReview(1L, 2L, 6, 1L));

        // Assert
        assertEquals("Rating must be between 1 and 5", exception.getMessage());
    }

    @Test
    void shouldReturnNoReviewsYetForUserWithNoReviews() {
        // Arrange
        var user = testHelper.createUser("orig-review", "review@student.kdg.be", UserRole.USER);

        // Act
        var starRating = sut.getStarRating(user.getUserId(), ReviewType.TRAVELLER);

        // Assert
        assertEquals("No reviews yet", starRating);
    }

    @AfterEach
    void cleanUp() {
        testHelper.cleanUp();
    }
}
