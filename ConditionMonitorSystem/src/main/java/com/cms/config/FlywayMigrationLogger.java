package com.cms.config;

import org.flywaydb.core.Flyway;
import org.flywaydb.core.api.MigrationInfo;
import org.flywaydb.core.api.MigrationInfoService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

@Component
public class FlywayMigrationLogger implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(FlywayMigrationLogger.class);

    private final Flyway flyway;

    public FlywayMigrationLogger(Flyway flyway) {
        this.flyway = flyway;
    }

    @Override
    public void run(ApplicationArguments args) {
        MigrationInfoService info = flyway.info();
        MigrationInfo current = info.current();
        MigrationInfo[] applied = info.applied();
        MigrationInfo[] pending = info.pending();

        log.info(
                "Flyway migration summary schemaVersion={} applied={} pending={}",
                current == null ? "none" : current.getVersion(),
                applied.length,
                pending.length
        );
    }
}
