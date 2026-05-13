package com.nhstrial.config;

/**
 * Names of the environment variables used to configure the database connection.
 *
 * <p>The application performs a fail-fast check at startup (see AppContextListener) and will
 * refuse to start if any of these variables are absent.
 */
public final class DatabaseConfig {

  public static final String ENV_DB_HOST = "DB_HOST";
  public static final String ENV_DB_PORT = "DB_PORT";
  public static final String ENV_DB_NAME = "DB_NAME";
  public static final String ENV_DB_USER = "DB_USER";
  public static final String ENV_DB_PASSWORD = "DB_PASSWORD";

  /** Attribute name under which the HikariDataSource is stored in ServletContext. */
  public static final String CTX_DATA_SOURCE = "dataSource";

  private DatabaseConfig() {}
}
