package com.enginertugrul.implant_tracker.config;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;
import org.flywaydb.core.Flyway;

import javax.sql.DataSource;
import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.util.Properties;


/**
 * Configures the application database connection pool and Flyway migrations from {@code config.properties}.
 *
 * <p>{@link #init()} creates a {@link com.zaxxer.hikari.HikariDataSource} and a {@link org.flywaydb.core.Flyway}
 * instance; the getters expose them afterwards.
 *
 * <p>Thread safety: {@code init()} is synchronized and both instances are published through {@code volatile} fields, so
 * other threads see them after {@code init()} has returned.
 *
 * @apiNote {@link com.enginertugrul.implant_tracker.ImplantTrackerApp} calls {@code init()} once at startup, then
 * {@link #getFlyway()} for migrations, and {@link #closeDataSource()} during shutdown.
 *
 * @implNote Initialization is an explicit call instead of a static initializer, so a failure reaches the caller as a
 * normal exception and not as an {@link ExceptionInInitializerError}.
 *
 * @see com.enginertugrul.implant_tracker.util.JPAUtil
 * @see com.enginertugrul.implant_tracker.config.CustomPersistenceUnitInfo
 */
public class DatabaseConfig {

    private static volatile HikariDataSource dataSource;
    private static volatile Flyway flyway;

    /**
     * Creates the connection pool and the Flyway instance, and opens a first database connection.
     *
     * @throws IllegalStateException if the connection pool already exists
     * @throws UncheckedIOException if the configuration cannot be read
     * @throws com.zaxxer.hikari.pool.HikariPool.PoolInitializationException if the database cannot be reached or
     *         refuses the connection; the cause is usually a {@link java.sql.SQLException}
     */
    public static synchronized void init() {
        if (dataSource != null) {
            throw new IllegalStateException("DatabaseConfig.init() has already been called");
        }
        dataSource = createDataSource(loadProperties());
        flyway = createFlyway(dataSource);
    }

    private static Properties loadProperties() {
        try (InputStream input = DatabaseConfig.class.getClassLoader().getResourceAsStream("config.properties")) {
            Properties props = new Properties();
            props.load(input);
            return props;
        } catch (IOException ex) {
            throw new UncheckedIOException("Failed to load database configuration", ex);
        }
    }

    private static HikariDataSource createDataSource(Properties props) {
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

    private static Flyway createFlyway(DataSource dataSource) {
        return Flyway.configure()
                .dataSource(dataSource)
                .locations("db/migration")
                .load();
    }

    /**
     * Returns the connection pool.
     *
     * @return the data source created by {@link #init()}; never {@code null}
     * @throws IllegalStateException if {@code init()} has not completed successfully yet
     */
    public static DataSource getDataSource() {
        return requireInitialized(dataSource);
    }

    /**
     * Returns the Flyway instance that runs the schema migrations.
     *
     * @return the instance created by {@link #init()}; never {@code null}
     * @throws IllegalStateException if {@code init()} has not completed successfully yet
     */
    public static Flyway getFlyway() {
        return requireInitialized(flyway);
    }

    /**
     * Closes the connection pool. Does nothing if the pool was never created or is already closed.
     */
    public static void closeDataSource() {
        if (dataSource != null && !dataSource.isClosed()) {
            dataSource.close();
        }
    }

    private static <T> T requireInitialized(T value) {
        if (value == null) {
            throw new IllegalStateException("DatabaseConfig.init() has not completed successfully");
        }
        return value;
    }

}