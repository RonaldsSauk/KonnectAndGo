package be.kdg.konnectandgo.controller.mvc;

import be.kdg.konnectandgo.TestHelper;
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
class AdminControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private TestHelper testHelper;

    private be.kdg.konnectandgo.domain.User targetUser;

    @BeforeEach
    void setUp() {
        targetUser = testHelper.createUser("target-orig", "target@student.kdg.be", UserRole.USER);
    }

    @Test
    void shouldRedirectToLoginWhenNotSignedIn() throws Exception {
        // Arrange

        // Act
        mockMvc.perform(get("/admin"))
                .andDo(print())
                // Assert
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login"));
    }

    @Test
    @WithMockUser(roles = {"USER"})
    void shouldReturnForbiddenWhenUserRoleAccessesAdmin() throws Exception {
        // Arrange

        // Act
        mockMvc.perform(get("/admin"))
                .andDo(print())
                // Assert
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(roles = {"ADMIN"})
    void shouldReturnAdminDashboardWhenAdmin() throws Exception {
        // Arrange

        // Act
        mockMvc.perform(get("/admin"))
                .andDo(print())
                // Assert
                .andExpect(status().isOk())
                .andExpect(view().name("admin-dashboard"));
    }

    @Test
    @WithMockUser(roles = {"MODERATOR"})
    void shouldReturnForbiddenWhenModeratorTriesToChangeUserRole() throws Exception {
        // Arrange

        // Act
        mockMvc.perform(post("/admin/users/{userId}/role/{role}", targetUser.getUserId(), "ADMIN")
                        .with(csrf())
                )
                .andDo(print())
                // Assert
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(roles = {"ADMIN"})
    void shouldRedirectAfterUpdatingRoleWhenAdmin() throws Exception {
        // Arrange

        // Act
        mockMvc.perform(post("/admin/users/{userId}/role/{role}", targetUser.getUserId(), "MODERATOR")
                        .with(csrf())
                )
                .andDo(print())
                // Assert
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin/manage-users"));
    }

    @AfterEach
    void cleanUp() {
        testHelper.cleanUp();
    }
}
