package com.expensetracker.config;

import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.web.servlet.config.annotation.CorsRegistration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;

class WebConfigTest {

    @Test
    void registersCorsMappingsWithoutFailingOnWhitespaceOrBlankValues() {
        WebConfig cfg = new WebConfig();
        ReflectionTestUtils.setField(cfg, "allowedOrigins", new String[]{" http://localhost:3000 ", " "});
        ReflectionTestUtils.setField(cfg, "allowedMethods", " GET , POST , ");
        ReflectionTestUtils.setField(cfg, "allowedHeaders", "Authorization,Content-Type");
        ReflectionTestUtils.setField(cfg, "allowCredentials", true);
        ReflectionTestUtils.setField(cfg, "maxAge", 3600L);

        CorsRegistry registry = new CorsRegistry() {
            @Override
            public CorsRegistration addMapping(String pathPattern) {
                return super.addMapping(pathPattern);
            }
        };
        assertDoesNotThrow(() -> cfg.addCorsMappings(registry));
    }
}
