package com.cms.config;

import java.sql.SQLException;
import java.util.Arrays;
import org.flywaydb.core.api.FlywayException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.context.event.ApplicationFailedEvent;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.ApplicationListener;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.env.Environment;

@Configuration
public class OperationalStartupLogger
        implements ApplicationListener<ApplicationReadyEvent> {

    private static final Logger log = LoggerFactory.getLogger(OperationalStartupLogger.class);

    private final Environment environment;

    public OperationalStartupLogger(Environment environment) {
        this.environment = environment;
    }

    @Override
    public void onApplicationEvent(ApplicationReadyEvent event) {
        String[] activeProfiles = environment.getActiveProfiles();
        String profiles = activeProfiles.length == 0 ? "default" : Arrays.toString(activeProfiles);
        String port = environment.getProperty("local.server.port",
                environment.getProperty("server.port", "unknown"));

        log.info("Application startup complete profiles={} port={}", profiles, port);
        log.info("Security initialization complete jwtConfigured={} corsOrigins={}",
                environment.containsProperty("app.jwt.secret"),
                environment.getProperty("app.cors.allowed-origins", ""));
    }

    @Configuration
    static class StartupFailureLogger implements ApplicationListener<ApplicationFailedEvent> {

        private static final Logger failureLog = LoggerFactory.getLogger(StartupFailureLogger.class);

        @Override
        public void onApplicationEvent(ApplicationFailedEvent event) {
            Throwable failure = event.getException();
            if (hasCause(failure, FlywayException.class)) {
                failureLog.error("Application startup failed during Flyway migration", failure);
                return;
            }
            if (hasCause(failure, SQLException.class) || messageContains(failure, "jdbc")) {
                failureLog.error("Application startup failed due to database connectivity", failure);
                return;
            }
            if (hasCause(failure, IllegalStateException.class)) {
                failureLog.error("Application startup failed due to invalid environment configuration", failure);
                return;
            }
            failureLog.error("Application startup failed", failure);
        }

        private boolean hasCause(Throwable throwable, Class<? extends Throwable> type) {
            Throwable current = throwable;
            while (current != null) {
                if (type.isInstance(current)) {
                    return true;
                }
                current = current.getCause();
            }
            return false;
        }

        private boolean messageContains(Throwable throwable, String value) {
            Throwable current = throwable;
            while (current != null) {
                String message = current.getMessage();
                if (message != null && message.toLowerCase().contains(value)) {
                    return true;
                }
                current = current.getCause();
            }
            return false;
        }
    }
}
