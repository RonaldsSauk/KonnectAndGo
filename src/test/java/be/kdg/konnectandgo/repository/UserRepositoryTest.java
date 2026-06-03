package be.kdg.konnectandgo.repository;

import be.kdg.konnectandgo.TestHelper;
import be.kdg.konnectandgo.domain.UserRole;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.function.Executable;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.test.context.ActiveProfiles;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@ActiveProfiles("test")
class UserRepositoryTest {

    @Autowired
    private UserRepository sut;

    @Autowired
    private TestHelper testHelper;

    @Test
    void shouldFindUserByEmailIgnoreCase() {
        // Arrange
        testHelper.createUser("orig-1", "alice@student.kdg.be", UserRole.USER);

        // Act
        var result = sut.findByEmailIgnoreCase("ALICE@STUDENT.KDG.BE");

        // Assert
        assertTrue(result.isPresent());
        assertEquals("alice@student.kdg.be", result.get().getEmail());
    }

    @Test
    void shouldNotFindUserByWrongEmail() {
        // Arrange
        testHelper.createUser("orig-2", "bob@student.kdg.be", UserRole.USER);

        // Act
        var result = sut.findByEmailIgnoreCase("wrong@student.kdg.be");

        // Assert
        assertTrue(result.isEmpty());
    }

    @Test
    void shouldFindUserByOriginalId() {
        // Arrange
        testHelper.createUser("google-sub-abc", "charlie@student.kdg.be", UserRole.USER);

        // Act
        var result = sut.findByOriginalId("google-sub-abc");

        // Assert
        assertTrue(result.isPresent());
        assertEquals("google-sub-abc", result.get().getOriginalId());
    }

    @Test
    void shouldNotFindByNonExistentOriginalId() {
        // Arrange

        // Act
        var result = sut.findByOriginalId("nonexistent-id");

        // Assert
        assertTrue(result.isEmpty());
    }

    @Test
    void shouldNotAllowDuplicateEmails() {
        // Arrange
        testHelper.createUser("orig-3", "duplicate@student.kdg.be", UserRole.USER);

        // Act
        Executable action = () -> testHelper.createUser("orig-4", "duplicate@student.kdg.be", UserRole.USER);

        // Assert
        assertThrows(DataIntegrityViolationException.class, action);
    }

    @AfterEach
    void cleanUp() {
        testHelper.cleanUp();
    }
}
