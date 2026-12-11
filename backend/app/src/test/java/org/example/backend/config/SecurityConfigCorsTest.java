package org.example.backend.config;

import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.web.cors.CorsConfiguration;

import static org.assertj.core.api.Assertions.assertThat;

class SecurityConfigCorsTest {
    @Test
    void onlyTheCallogFrontendCanReadCredentialedApiResponsesInProduction() {
        String frontend = "https://callog.lumisia.dev";
        SecurityConfig security = new SecurityConfig(null, null);
        ReflectionTestUtils.setField(security, "frontendUrl", frontend);
        ReflectionTestUtils.setField(security, "allowLocalOrigins", false);
        CorsConfiguration cors = security.corsConfigurationSource()
                .getCorsConfiguration(new MockHttpServletRequest("OPTIONS", "/auth/reissue"));

        assertThat(cors).isNotNull();
        assertThat(cors.checkOrigin(frontend)).isEqualTo(frontend);
        assertThat(cors.checkOrigin("https://another.lumisia.dev")).isNull();
        assertThat(cors.checkOrigin("http://localhost:5173")).isNull();
        assertThat(cors.getAllowCredentials()).isTrue();
        assertThat(cors.getExposedHeaders()).contains("Authorization", "Content-Disposition");
    }
}
