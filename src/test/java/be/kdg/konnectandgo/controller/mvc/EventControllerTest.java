package be.kdg.konnectandgo.controller.mvc;

import be.kdg.konnectandgo.TestHelper;
import be.kdg.konnectandgo.domain.EventType;
import be.kdg.konnectandgo.domain.UserRole;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@ActiveProfiles("test")
@AutoConfigureMockMvc
class EventControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private TestHelper testHelper;

    @BeforeEach
    void setUp() {
        testHelper.createUser("mvc-user-orig", "mvcuser@student.kdg.be", UserRole.USER);
    }

    @Test
    void shouldReturnEventsViewForPublicUser() throws Exception {
        // Arrange

        // Act
        mockMvc.perform(get("/events"))
                .andDo(print())
                // Assert
                .andExpect(status().isOk())
                .andExpect(view().name("events"));
    }

    @Test
    void shouldReturnEventViewForPublicUser() throws Exception {
        // Arrange
        var event = testHelper.createEvent(EventType.LECTURE, "KdG", "Public Event", null, true);

        // Act
        mockMvc.perform(get("/event").param("id", String.valueOf(event.getEventId())))
                .andDo(print())
                // Assert
                .andExpect(status().isOk())
                .andExpect(view().name("event"));
    }

    @Test
    void shouldRedirectToLoginForNewEventFormWhenNotSignedIn() throws Exception {
        // Arrange

        // Act
        mockMvc.perform(get("/new-event"))
                .andDo(print())
                // Assert
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login"));
    }

    @Test
    @WithMockUser
    void shouldReturnNewEventFormWhenAuthenticated() throws Exception {
        // Arrange

        // Act
        mockMvc.perform(get("/new-event"))
                .andDo(print())
                // Assert
                .andExpect(status().isOk())
                .andExpect(view().name("new-event"))
                .andExpect(model().attributeExists("newEventViewModel"));
    }

    @Test
    void shouldRedirectToLoginForNewEventPostWhenNotSignedIn() throws Exception {
        // Arrange

        // Act
        mockMvc.perform(post("/new-event")
                        .with(csrf())
                        .param("eventType", "LECTURE")
                        .param("hostedBy", "KdG")
                        .param("description", "Test")
                )
                .andDo(print())
                // Assert
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login"));
    }

    @AfterEach
    void cleanUp() {
        testHelper.cleanUp();
    }
}
