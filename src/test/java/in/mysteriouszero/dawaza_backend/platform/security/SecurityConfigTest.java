package in.mysteriouszero.dawaza_backend.platform.security;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.options;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import in.mysteriouszero.dawaza_backend.platform.api.GlobalExceptionHandler;
import in.mysteriouszero.dawaza_backend.platform.api.HealthController;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(HealthController.class)
@Import({SecurityConfig.class, GlobalExceptionHandler.class})
@ActiveProfiles("test")
class SecurityConfigTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private JwtDecoder jwtDecoder;

    @Test
    void protectedEndpointRejectsUnauthenticatedWithProblemDetail() throws Exception {
        mockMvc.perform(get("/api/v1/protected-resource"))
            .andExpect(status().isUnauthorized())
            .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
            .andExpect(jsonPath("$.title").value("Unauthorized"))
            .andExpect(jsonPath("$.status").value(401));
    }

    @Test
    void protectedEndpointAllowsAuthenticatedJwtRequests() throws Exception {
        mockMvc.perform(get("/api/v1/protected-resource").with(jwt()))
            .andExpect(status().isNotFound());
    }

    @Test
    void actuatorAdminEndpointRejectsNonAdminWithProblemDetail() throws Exception {
        mockMvc.perform(get("/actuator/env")
                .with(jwt().authorities(new SimpleGrantedAuthority("ROLE_CUSTOMER"))))
            .andExpect(status().isForbidden())
            .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
            .andExpect(jsonPath("$.title").value("Forbidden"))
            .andExpect(jsonPath("$.status").value(403));
    }

    @Test
    void unsafeMethodWithoutCsrfIsRejectedForCookieSessions() throws Exception {
        mockMvc.perform(post("/api/v1/protected-resource").with(user("customer").roles("CUSTOMER")))
            .andExpect(status().isForbidden())
            .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON));
    }

    @Test
    void unsafeMethodWithCsrfTokenIsAcceptedForCookieSessions() throws Exception {
        mockMvc.perform(post("/api/v1/protected-resource").with(user("customer").roles("CUSTOMER")).with(csrf()))
            .andExpect(status().isNotFound());
    }

    @Test
    void unsafeMethodWithBearerJwtBypassesCsrf() throws Exception {
        mockMvc.perform(post("/api/v1/protected-resource").with(jwt()))
            .andExpect(status().isNotFound());
    }

    @Test
    void corsAllowsConfiguredFrontendOriginAndXsrfHeader() throws Exception {
        mockMvc.perform(options("/api/v1/health")
                .header("Origin", "http://localhost:5173")
                .header("Access-Control-Request-Method", "POST")
                .header("Access-Control-Request-Headers", "X-XSRF-TOKEN,Content-Type"))
            .andExpect(status().isOk())
            .andExpect(header().string("Access-Control-Allow-Origin", "http://localhost:5173"));
    }

    @Test
    void corsRejectsUnconfiguredOrigin() throws Exception {
        mockMvc.perform(options("/api/v1/health")
                .header("Origin", "https://evil.example.com")
                .header("Access-Control-Request-Method", "GET"))
            .andExpect(status().isForbidden());
    }
}
