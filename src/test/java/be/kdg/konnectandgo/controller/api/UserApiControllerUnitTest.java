package be.kdg.konnectandgo.controller.api;

import be.kdg.konnectandgo.service.UserService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@ActiveProfiles("test")
@AutoConfigureMockMvc
class UserApiControllerUnitTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private UserService userService;

    @Test
    void shouldReturnUnauthorizedWhenNotSignedIn() throws Exception {
        // Arrange

        // Act
        mockMvc.perform(patch("/api/users/{userId}/suspend", 1L))
                // Assert
                .andExpect(status().isUnauthorized());

        verify(userService, never()).suspendUser(any());
    }

    @Test
    @WithMockUser(roles = {"USER"})
    void shouldReturnForbiddenWhenUserRoleTriesToSuspend() throws Exception {
        // Arrange

        // Act
        mockMvc.perform(patch("/api/users/{userId}/suspend", 1L))
                // Assert
                .andExpect(status().isForbidden());

        verify(userService, never()).suspendUser(any());
    }

    @Test
    @WithMockUser(roles = {"MODERATOR"})
    void shouldReturnNoContentWhenModeratorSuspendsUser() throws Exception {
        // Arrange
        doNothing().when(userService).suspendUser(1L);

        // Act
        mockMvc.perform(patch("/api/users/{userId}/suspend", 1L))
                // Assert
                .andExpect(status().isNoContent());

        verify(userService).suspendUser(1L);
    }

    @Test
    @WithMockUser(roles = {"MODERATOR"})
    void shouldReturnNotFoundWhenSuspendingNonExistentUser() throws Exception {
        // Arrange
        doThrow(new IllegalArgumentException("User not found")).when(userService).suspendUser(999L);

        // Act
        mockMvc.perform(patch("/api/users/{userId}/suspend", 999L))
                // Assert
                .andExpect(status().isNotFound());
    }

    @Test
    @WithMockUser(roles = {"MODERATOR"})
    void shouldReturnNoContentWhenModeratorBlocksUser() throws Exception {
        // Arrange
        doNothing().when(userService).blockUser(1L);

        // Act
        mockMvc.perform(patch("/api/users/{userId}/block", 1L))
                // Assert
                .andExpect(status().isNoContent());

        verify(userService).blockUser(1L);
    }

}
