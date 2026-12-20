package com.company.platform.security;

import com.company.platform.shared.security.CorsProperties;
import com.company.platform.shared.security.JwtAuthenticationFilter;
import com.company.platform.shared.security.JwtProperties;
import com.company.platform.shared.security.JwtTokenProvider;
import com.company.platform.shared.security.RestAccessDeniedHandler;
import com.company.platform.shared.security.RestAuthenticationEntryPoint;
import com.company.platform.shared.security.SecurityConfig;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.Clock;
import java.util.Set;
import java.util.UUID;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(controllers = SecurityConfigMvcTest.ProbeController.class)
@Import({
        SecurityConfig.class,
        JwtAuthenticationFilter.class,
        JwtTokenProvider.class,
        RestAuthenticationEntryPoint.class,
        RestAccessDeniedHandler.class,
        SecurityConfigMvcTest.TestConfig.class,
        SecurityConfigMvcTest.ProbeController.class
})
@TestPropertySource(properties = {
        "app.security.jwt.secret=bG9jYWwtZGV2LW9ubHktc2VjcmV0LWtleS1jaGFuZ2UtYmVmb3JlLXByb2QtMTIzNDU2Nzg5MA==",
        "app.security.jwt.issuer=enterprise-platform",
        "app.security.jwt.access-token-ttl-seconds=900",
        "app.security.jwt.refresh-token-ttl-seconds=604800",
        "app.security.cors.allowed-origins=http://localhost:3000"
})
class SecurityConfigMvcTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private JwtTokenProvider tokenProvider;

    @Test
    void unauthenticatedAccessToProtectedEndpointReturns401() throws Exception {
        mockMvc.perform(get("/api/v1/probe/secure"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void authenticatedUserWithoutAdminRoleGets403OnAdminEndpoint() throws Exception {
        String token = tokenProvider.generateAccessToken(UUID.randomUUID(), "user@company.com", Set.of("ROLE_USER"), Set.of());
        mockMvc.perform(get("/api/v1/probe/admin").header("Authorization", "Bearer " + token))
                .andExpect(status().isForbidden());
    }

    @Test
    void authenticatedAdminCanAccessAdminEndpoint() throws Exception {
        String token = tokenProvider.generateAccessToken(UUID.randomUUID(), "admin@company.com", Set.of("ROLE_ADMIN"), Set.of("audit:read"));
        mockMvc.perform(get("/api/v1/probe/admin").header("Authorization", "Bearer " + token))
                .andExpect(status().isOk());
    }

    @Configuration
    @EnableConfigurationProperties({JwtProperties.class, CorsProperties.class})
    static class TestConfig {
        @Bean
        Clock clock() {
            return Clock.systemUTC();
        }
    }

    @RestController
    static class ProbeController {
        @GetMapping("/api/v1/probe/secure")
        String secure() {
            return "ok";
        }

        @GetMapping("/api/v1/probe/admin")
        @PreAuthorize("hasRole('ADMIN')")
        String admin() {
            return "admin-ok";
        }
    }
}
