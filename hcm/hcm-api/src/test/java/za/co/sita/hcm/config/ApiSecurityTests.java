package za.co.sita.hcm.config;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Assertions;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import za.co.sita.hcm.dashboard.DashboardController;
import za.co.sita.hcm.employee.EmployeeController;
import za.co.sita.hcm.employee.EmployeeRepository;
import za.co.sita.hcm.onboarding.OnboardingRepository;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(controllers = {DashboardController.class, EmployeeController.class})
@Import(SecurityConfig.class)
@TestPropertySource(properties = {
        "hcm.security.api-keys.read-only=test-read-key-not-for-production-32-bytes-minimum",
        "hcm.security.api-keys.read-write=test-write-key-not-for-production-32-bytes-minimum",
        "hcm.security.oauth2.enabled=true",
        "hcm.security.oauth2.issuer-uri=https://identity.example.invalid/issuer",
        "hcm.security.oauth2.jwk-set-uri=https://identity.example.invalid/jwks",
        "hcm.security.oauth2.audience=hcm-api",
        "hcm.security.swagger.enabled=false"
})
class ApiSecurityTests {
    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private EmployeeRepository employees;

    @MockitoBean
    private OnboardingRepository onboardings;

    @Test
    void apiRejectsRequestsWithoutAnApiKey() throws Exception {
        mockMvc.perform(get("/api/v1/dashboard"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void apiRejectsInvalidApiKeys() throws Exception {
        mockMvc.perform(get("/api/v1/dashboard").header("X-API-Key", "invalid-key"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void refusesWeakConfiguredApiKeys() {
        Assertions.assertThrows(IllegalStateException.class,
                () -> new SecurityConfig.ApiKeyAuthenticationFilter("short", "", false));
    }

    @Test
    void documentationEndpointsAreDisabledByDefault() throws Exception {
        mockMvc.perform(get("/v3/api-docs")
                        .header("X-API-Key", "test-write-key-not-for-production-32-bytes-minimum"))
                .andExpect(status().isForbidden());
    }

    @Test
    void readKeyCanAccessReadEndpoints() throws Exception {
        when(employees.count()).thenReturn(0L);
        when(employees.findByStatusOrderByJoinDateAsc(org.mockito.ArgumentMatchers.any())).thenReturn(java.util.List.of());
        when(onboardings.findAll()).thenReturn(java.util.List.of());

        mockMvc.perform(get("/api/v1/dashboard")
                        .header("X-API-Key", "test-read-key-not-for-production-32-bytes-minimum"))
                .andExpect(status().isOk());
    }

    @Test
    void readKeyCannotPerformWriteOperations() throws Exception {
        mockMvc.perform(post("/api/v1/employees")
                        .header("X-API-Key", "test-read-key-not-for-production-32-bytes-minimum")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isForbidden());
    }

    @Test
    void writeKeyCanAccessWriteOperations() throws Exception {
        when(employees.existsByEmployeeNumber("SEC-TEST")).thenReturn(false);
        when(employees.existsByEmail("security-test@example.invalid")).thenReturn(false);

        mockMvc.perform(post("/api/v1/employees")
                        .header("X-API-Key", "test-write-key-not-for-production-32-bytes-minimum")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "employeeNumber": "SEC-TEST",
                                  "firstName": "Test",
                                  "lastName": "User",
                                  "email": "security-test@example.invalid",
                                  "jobTitle": "Test role",
                                  "department": "Test",
                                  "joinDate": "2026-10-12"
                                }
                                """))
                .andExpect(status().isCreated());
    }

    @Test
    void jwtWithReadScopeCanAccessReadEndpoints() throws Exception {
        when(employees.count()).thenReturn(0L);
        when(employees.findByStatusOrderByJoinDateAsc(org.mockito.ArgumentMatchers.any())).thenReturn(java.util.List.of());
        when(onboardings.findAll()).thenReturn(java.util.List.of());

        mockMvc.perform(get("/api/v1/dashboard")
                        .with(jwt().authorities(new SimpleGrantedAuthority("SCOPE_HCM_READ"))))
                .andExpect(status().isOk());
    }

    @Test
    void jwtWithReadScopeCannotPerformWriteOperations() throws Exception {
        mockMvc.perform(post("/api/v1/employees")
                        .with(jwt().authorities(new SimpleGrantedAuthority("SCOPE_HCM_READ")))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isForbidden());
    }

    @Test
    void jwtWithWriteScopeCanPerformWriteOperations() throws Exception {
        when(employees.existsByEmployeeNumber("SEC-TEST")).thenReturn(false);
        when(employees.existsByEmail("security-test@example.invalid")).thenReturn(false);

        mockMvc.perform(post("/api/v1/employees")
                        .with(jwt().authorities(new SimpleGrantedAuthority("SCOPE_HCM_WRITE")))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "employeeNumber": "SEC-TEST",
                                  "firstName": "Test",
                                  "lastName": "User",
                                  "email": "security-test@example.invalid",
                                  "jobTitle": "Test role",
                                  "department": "Test",
                                  "joinDate": "2026-10-12"
                                }
                                """))
                .andExpect(status().isCreated());
    }
}
