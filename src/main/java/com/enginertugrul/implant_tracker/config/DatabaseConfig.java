package com.enginertugrul.implant_tracker.config;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;
import org.flywaydb.core.Flyway;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.sql.DataSource;
import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;


/**
 * <p>Configures the application database connection pool and Flyway migrations from {@code config.properties}.
 *
 * <p>Initializes a {@link com.zaxxer.hikari.HikariDataSource} and a {@link org.flywaydb.core.Flyway} instance during class loading, then exposes them for application startup and shutdown coordination.
 *
 * @apiNote Callers such as {@link com.enginertugrul.implant_tracker.ImplantTrackerApp}
 * should invoke {@link #getFlyway()} for migrations and {@link #closeDataSource()} during shutdown.
 *
 * @see com.enginertugrul.implant_tracker.util.JPAUtil
 * @see com.enginertugrul.implant_tracker.config.CustomPersistenceUnitInfo
 * @see org.flywaydb.core.Flyway
 */
public class DatabaseConfig {

    private static final Logger LOGGER = LoggerFactory.getLogger(DatabaseConfig.class);
    private static final Properties props = new Properties();
    private static final HikariDataSource dataSource;
    private static final Flyway flyway;

    static {
        try (InputStream input = DatabaseConfig.class.getClassLoader().getResourceAsStream("config.properties")) {
            props.load(input);
            dataSource = createDataSource();
            flyway = createFlyway();
        } catch (IOException ex) {
            LOGGER.error("Failed to load database config", ex);
            throw new RuntimeException("Failed to load database configuration", ex);
        }
    }

    private static HikariDataSource createDataSource() {
        HikariConfig config = new HikariConfig();
        config.setJdbcUrl(props.getProperty("db.url"));
        config.setUsername(props.getProperty("db.user"));
        config.setPassword(props.getProperty("db.password"));
        config.setMaximumPoolSize(10);
        config.setMinimumIdle(5);
        config.setIdleTimeout(300000);
        config.setConnectionTimeout(300000);
        return new HikariDataSource(config);
    }

    private static Flyway createFlyway() {
        return Flyway.configure()
                .dataSource(DatabaseConfig.dataSource)
                .locations("db/migration")
                .load();
    }

    public static DataSource getDataSource() {
        return dataSource;
    }

    public static Flyway getFlyway() {
        return flyway;
    }

    public static void closeDataSource() {
        if (dataSource != null && !dataSource.isClosed()) {
            dataSource.close();
        }
    }



}
