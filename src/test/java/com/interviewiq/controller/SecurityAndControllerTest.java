package com.interviewiq.controller;

import com.interviewiq.config.SecurityConfig;
import com.interviewiq.dto.analytics.DashboardResponse;
import com.interviewiq.entity.User;
import com.interviewiq.security.AuthenticatedUser;
import com.interviewiq.service.AuthService;
import com.interviewiq.service.DashboardService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(controllers = {AuthController.class, DashboardController.class})
@Import(SecurityConfig.class)
class SecurityAndControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private AuthService authService;

    @MockitoBean
    private DashboardService dashboardService;

    @Test
    void unauthenticatedApiRequestReturns401Json() throws Exception {
        mockMvc.perform(get("/api/dashboard"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.status").value(401))
                .andExpect(jsonPath("$.message").value("Authentication required. Please log in."));
    }

    @Test
    void registerRejectsInvalidEmailAndShortPassword() throws Exception {
        String invalidPayload = """
                {
                  "fullName": "A",
                  "email": "not-an-email",
                  "password": "123"
                }
                """;

        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(invalidPayload))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors.email").exists())
                .andExpect(jsonPath("$.fieldErrors.password").exists());
    }

    @Test
    void authenticatedUserCanFetchDashboard() throws Exception {
        User u = new User();
        u.setId(7L);
        u.setEmail("dev@example.com");
        u.setPasswordHash("hashed");
        u.setFullName("Dev User");
        AuthenticatedUser principal = new AuthenticatedUser(u);

        DashboardResponse dashboard = new DashboardResponse(
                "Dev User", "Java Developer", 2L, 7.8, "On Track",
                "Java Fundamentals", 8.5, "SQL", 5.2, 1L, List.of());

        when(dashboardService.getDashboard(7L)).thenReturn(dashboard);

        mockMvc.perform(get("/api/dashboard").with(user(principal)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.fullName").value("Dev User"))
                .andExpect(jsonPath("$.totalInterviewsCompleted").value(2))
                .andExpect(jsonPath("$.readinessIndicator").value("On Track"));
    }
}
