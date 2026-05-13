package com.nhstrial.integration;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;
import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;
import org.flywaydb.core.Flyway;
import org.testcontainers.containers.PostgreSQLContainer;

/** Shared helper that creates a HikariCP pool and applies Flyway migrations for integration tests. */
class TestDatabaseHelper {

  private final HikariDataSource dataSource;

  TestDatabaseHelper(PostgreSQLContainer<?> container) {
    HikariConfig config = new HikariConfig();
    config.setJdbcUrl(container.getJdbcUrl());
    config.setUsername(container.getUsername());
    config.setPassword(container.getPassword());
    config.setMaximumPoolSize(5);
    this.dataSource = new HikariDataSource(config);
  }

  /** Cleans the schema and re-runs all Flyway migrations to give each test a fresh state. */
  void migrateAndReset() {
    Flyway flyway =
        Flyway.configure()
            .dataSource(dataSource)
            .locations("classpath:db/migration")
            .cleanDisabled(false)
            .load();
    flyway.clean();
    flyway.migrate();
  }

  HikariDataSource getDataSource() {
    return dataSource;
  }
}
