package be.kdg.konnectandgo.service;

import be.kdg.konnectandgo.TestHelper;
import be.kdg.konnectandgo.domain.UserRole;
import be.kdg.konnectandgo.repository.UserRepository;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@ActiveProfiles("test")
class UserServiceTest {

    @Autowired
    private UserService sut;

    @Autowired
    private TestHelper testHelper;

    @Autowired
    private UserRepository userRepository;

    @Test
    void shouldSuspendUser() {
        // Arrange
        var user = testHelper.createUser("orig-suspend", "suspend@student.kdg.be", UserRole.USER);

        // Act
        sut.suspendUser(user.getUserId());

        // Assert
        var updated = userRepository.findById(user.getUserId()).orElseThrow();
        assertTrue(updated.isSuspended());
        assertFalse(updated.isActive());
    }

    @Test
    void shouldBlockUser() {
        // Arrange
        var user = testHelper.createUser("orig-block", "block@student.kdg.be", UserRole.USER);

        // Act
        sut.blockUser(user.getUserId());

        // Assert
        var updated = userRepository.findById(user.getUserId()).orElseThrow();
        assertTrue(updated.isBlocked());
        assertFalse(updated.isActive());
    }

    @Test
    void shouldActivateUserAfterSuspension() {
        // Arrange
        var user = testHelper.createUser("orig-activate", "activate@student.kdg.be", UserRole.USER);
        sut.suspendUser(user.getUserId());

        // Act
        sut.activateUser(user.getUserId());

        // Assert
        var updated = userRepository.findById(user.getUserId()).orElseThrow();
        assertTrue(updated.isActive());
        assertFalse(updated.isSuspended());
        assertFalse(updated.isBlocked());
    }

    @Test
    void shouldUpdateUserRole() {
        // Arrange
        var user = testHelper.createUser("orig-role", "role@student.kdg.be", UserRole.USER);

        // Act
        var result = sut.updateUserRole(user.getUserId(), UserRole.MODERATOR);

        // Assert
        assertTrue(result);
        var updated = userRepository.findById(user.getUserId()).orElseThrow();
        assertEquals(UserRole.MODERATOR, updated.getRole());
    }

    @AfterEach
    void cleanUp() {
        testHelper.cleanUp();
    }
}
