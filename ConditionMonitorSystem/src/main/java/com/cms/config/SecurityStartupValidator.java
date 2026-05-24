package com.cms.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class SecurityStartupValidator {

    private static final Logger log = LoggerFactory.getLogger(SecurityStartupValidator.class);
    private static final String LOCAL_ENVIRONMENT = "local";
    private static final String LOCAL_JWT_SECRET = "local-dev-only-jwt-secret-change-me-32-bytes";
    private static final String LOCAL_ADMIN_PASSWORD = "local-admin-change-me";

    @Bean
    ApplicationRunner securitySettingsValidator(
            @Value("${app.environment:local}") String environment,
            @Value("${app.jwt.secret}") String jwtSecret,
            @Value("${app.admin.default-password}") String adminPassword,
            @Value("${app.admin.bootstrap-enabled:false}") boolean adminBootstrapEnabled
    ) {
        return args -> {
            if (LOCAL_ENVIRONMENT.equalsIgnoreCase(environment)) {
                log.info("Security startup validation complete environment={} strict=false", environment);
                return;
            }
            if (LOCAL_JWT_SECRET.equals(jwtSecret)) {
                throw new IllegalStateException("JWT_SECRET must be set outside local development");
            }
            if (adminBootstrapEnabled && LOCAL_ADMIN_PASSWORD.equals(adminPassword)) {
                throw new IllegalStateException("ADMIN_DEFAULT_PASSWORD must be set outside local development");
            }
            log.info("Security startup validation complete environment={} strict=true", environment);
        };
    }
}
