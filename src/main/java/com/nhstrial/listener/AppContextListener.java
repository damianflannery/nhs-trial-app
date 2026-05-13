package com.nhstrial.listener;

import com.nhstrial.config.DatabaseConfig;
import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;
import jakarta.servlet.ServletContext;
import jakarta.servlet.ServletContextEvent;
import jakarta.servlet.ServletContextListener;
import jakarta.servlet.annotation.WebListener;
import java.util.ArrayList;
import java.util.List;
import org.flywaydb.core.Flyway;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Initialises the application on startup:
 *
 * <ol>
 *   <li>Reads required environment variables, failing fast if any are missing.
 *   <li>Creates a HikariCP connection pool and stores it in the ServletContext.
 *   <li>Runs Flyway schema migrations.
 * </ol>
 *
 * On shutdown, the pool is closed gracefully.
 */
@WebListener
public class AppContextListener implements ServletContextListener {

  private static final Logger log = LoggerFactory.getLogger(AppContextListener.class);

  private HikariDataSource dataSource;

  @Override
  public void contextInitialized(ServletContextEvent sce) {
    log.info("Application starting – checking required environment variables");

    String host = requireEnv(DatabaseConfig.ENV_DB_HOST);
    String port = requireEnv(DatabaseConfig.ENV_DB_PORT);
    String name = requireEnv(DatabaseConfig.ENV_DB_NAME);
    String user = requireEnv(DatabaseConfig.ENV_DB_USER);
    String password = requireEnv(DatabaseConfig.ENV_DB_PASSWORD);

    String jdbcUrl = String.format("jdbc:postgresql://%s:%s/%s", host, port, name);
    log.info("Connecting to database at {}:{}/{}", host, port, name);

    HikariConfig hikariConfig = new HikariConfig();
    hikariConfig.setJdbcUrl(jdbcUrl);
    hikariConfig.setDriverClassName("org.postgresql.Driver");
    hikariConfig.setUsername(user);
    hikariConfig.setPassword(password);
    hikariConfig.setMaximumPoolSize(10);
    hikariConfig.setMinimumIdle(2);
    hikariConfig.setConnectionTimeout(30_000);
    hikariConfig.setPoolName("nhs-trial-pool");

    dataSource = new HikariDataSource(hikariConfig);

    runMigrations(dataSource);

    ServletContext ctx = sce.getServletContext();
    ctx.setAttribute(DatabaseConfig.CTX_DATA_SOURCE, dataSource);
    log.info("Application started successfully");
  }

  @Override
  public void contextDestroyed(ServletContextEvent sce) {
    if (dataSource != null && !dataSource.isClosed()) {
      dataSource.close();
      log.info("HikariCP pool closed");
    }
  }

  // -------------------------------------------------------------------------

  private void runMigrations(HikariDataSource ds) {
    log.info("Running Flyway migrations");
    Flyway flyway =
        Flyway.configure()
            .dataSource(ds)
            .locations("classpath:db/migration")
            .validateOnMigrate(true)
            .load();
    flyway.migrate();
    log.info("Flyway migrations complete");
  }

  /** Reads an environment variable or throws an IllegalStateException if absent. */
  private static String requireEnv(String name) {
    String value = System.getenv(name);
    if (value == null || value.isBlank()) {
      throw new IllegalStateException(
          "Required environment variable '" + name + "' is not set. Refusing to start.");
    }
    return value;
  }
}
