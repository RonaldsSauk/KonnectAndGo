package be.kdg.konnectandgo.controller.api;

import be.kdg.konnectandgo.TestHelper;
import be.kdg.konnectandgo.domain.EventType;
import be.kdg.konnectandgo.domain.UserRole;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@ActiveProfiles("test")
@AutoConfigureMockMvc
class EventApiControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private TestHelper testHelper;

    @BeforeEach
    void setUp() {
        testHelper.createUser("mod-orig", "mod@student.kdg.be", UserRole.MODERATOR);
        testHelper.createUser("user-orig", "user@student.kdg.be", UserRole.USER);
    }

    @Test
    @WithMockUser
    void shouldReturnNotFoundWhenEventDoesNotExist() throws Exception {
        // Arrange

        // Act
        mockMvc.perform(get("/api/events/{eventId}", 9999)
                        .accept(MediaType.APPLICATION_JSON))
                .andDo(print())
                // Assert
                .andExpect(status().isNotFound());
    }

    @Test
    @WithMockUser
    void shouldReturnOkWithEventWhenEventExists() throws Exception {
        // Arrange
        var event = testHelper.createEvent(EventType.LECTURE, "KdG", "Guest Lecture", null, true);

        // Act
        mockMvc.perform(get("/api/events/{eventId}", event.getEventId())
                        .accept(MediaType.APPLICATION_JSON))
                .andDo(print())
                // Assert
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.eventId").value(event.getEventId()))
                .andExpect(jsonPath("$.hostedBy").value("KdG"))
                .andExpect(jsonPath("$.description").value("Guest Lecture"));
    }

    @Test
    @WithMockUser
    void shouldReturnNoContentWhenNoEventsExist() throws Exception {
        // Arrange

        // Act
        mockMvc.perform(get("/api/events")
                        .accept(MediaType.APPLICATION_JSON))
                .andDo(print())
                // Assert
                .andExpect(status().isNoContent());
    }

    @Test
    @WithMockUser
    void shouldReturnOkWithAllEventsWhenEventsExist() throws Exception {
        // Arrange
        testHelper.createEvent(EventType.LECTURE, "KdG", "Lecture", null, true);
        testHelper.createEvent(EventType.PARTY, "Social", "Party", null, false);

        // Act
        mockMvc.perform(get("/api/events")
                        .accept(MediaType.APPLICATION_JSON))
                .andDo(print())
                // Assert
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2));
    }

    @Test
    void shouldReturnUnauthorizedWhenCreatingEventNotSignedIn() throws Exception {
        // Arrange

        // Act
        mockMvc.perform(post("/api/events")
                        .accept(MediaType.APPLICATION_JSON)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "eventType": "LECTURE",
                                    "hostedBy": "KdG",
                                    "description": "Test Event"
                                }
                                """))
                .andDo(print())
                // Assert
                .andExpect(status().isUnauthorized());
    }

    @Test
    @WithMockUser
    void shouldReturnCreatedWhenCreatingValidEvent() throws Exception {
        // Arrange

        // Act
        mockMvc.perform(post("/api/events")
                        .accept(MediaType.APPLICATION_JSON)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "eventType": "LECTURE",
                                    "hostedBy": "KdG",
                                    "description": "Guest Lecture",
                                    "location": {"address": "Test St", "latitude": 51.2, "longitude": 4.4},
                                    "startTime": "2027-01-01T10:00:00",
                                    "endTime": "2027-01-01T12:00:00"
                                }
                                """))
                .andDo(print())
                // Assert
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.eventId").isNumber())
                .andExpect(jsonPath("$.hostedBy").value("KdG"))
                .andExpect(jsonPath("$.description").value("Guest Lecture"));
    }

    @Test
    @WithMockUser
    void shouldReturnBadRequestWhenCreatingEventWithMissingFields() throws Exception {
        // Arrange

        // Act
        mockMvc.perform(post("/api/events")
                        .accept(MediaType.APPLICATION_JSON)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "description": "Incomplete Event"
                                }
                                """))
                .andDo(print())
                // Assert
                .andExpect(status().isBadRequest());
    }

    @Test
    @WithMockUser(roles = {"USER"})
    void shouldReturnForbiddenWhenNonModeratorTriesToVerifyEvent() throws Exception {
        // Arrange
        var event = testHelper.createEvent(EventType.LECTURE, "KdG", "To Verify", null, false);

        // Act
        mockMvc.perform(patch("/api/events/{eventId}/verify", event.getEventId()))
                .andDo(print())
                // Assert
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(roles = {"MODERATOR"})
    void shouldReturnNoContentWhenModeratorVerifiesExistingEvent() throws Exception {
        // Arrange
        var event = testHelper.createEvent(EventType.LECTURE, "KdG", "To Verify", null, false);

        // Act
        mockMvc.perform(patch("/api/events/{eventId}/verify", event.getEventId()))
                .andDo(print())
                // Assert
                .andExpect(status().isNoContent());
    }

    @Test
    @WithMockUser(roles = {"MODERATOR"})
    void shouldReturnNotFoundWhenVerifyingNonExistentEvent() throws Exception {
        // Arrange

        // Act
        mockMvc.perform(patch("/api/events/{eventId}/verify", 9999))
                .andDo(print())
                // Assert
                .andExpect(status().isNotFound());
    }

    @AfterEach
    void cleanUp() {
        testHelper.cleanUp();
    }
}
