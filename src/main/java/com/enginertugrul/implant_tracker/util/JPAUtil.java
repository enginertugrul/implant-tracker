package com.enginertugrul.implant_tracker.util;

import com.enginertugrul.implant_tracker.config.CustomPersistenceUnitInfo;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.EntityTransaction;
import org.hibernate.cfg.AvailableSettings;
import org.hibernate.jpa.HibernatePersistenceProvider;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import java.util.HashMap;
import java.util.Map;


/**
 * Manages creation and shutdown of the JPA {@link jakarta.persistence.EntityManagerFactory} and transaction rollback utilities.
 *
 * <p>{@link #init()} builds one {@code EntityManagerFactory} using {@link org.hibernate.jpa.HibernatePersistenceProvider} and
 * {@link com.enginertugrul.implant_tracker.config.CustomPersistenceUnitInfo} with Hibernate settings;
 * {@link #getEntityManagerFactory()} returns the same instance afterwards.
 *
 * <p>Thread safety: {@code init()} is synchronized and the factory is published through a {@code volatile} field, so
 * other threads see it after {@code init()} has returned.
 *
 * @implNote Initialization is an explicit call instead of a lazy first access, so the slow Hibernate startup runs at a
 * known place and never by accident on the JavaFX application thread.
 *
 * @apiNote {@link com.enginertugrul.implant_tracker.ImplantTrackerApp} calls {@code init()} once at startup, passes the
 * factory to {@link com.enginertugrul.implant_tracker.config.DependencyConfig}, and calls {@link #shutdown()} when the
 * application stops.
 *
 * @see com.enginertugrul.implant_tracker.config.DatabaseConfig
 * @see com.enginertugrul.implant_tracker.config.CustomPersistenceUnitInfo
 * @see com.enginertugrul.implant_tracker.transaction.TransactionRunner
 * @see org.hibernate.jpa.HibernatePersistenceProvider
 */
public class JPAUtil {


    private static final Logger LOGGER = LoggerFactory.getLogger(JPAUtil.class);

    private static volatile EntityManagerFactory emf;



    /**
     * Builds the {@code EntityManagerFactory}.
     *
     * @throws IllegalStateException if the factory already exists, or
     *         {@link com.enginertugrul.implant_tracker.config.DatabaseConfig#init} has not completed successfully yet
     */
    public static synchronized void init() {
        if (emf != null) {
            throw new IllegalStateException("JPAUtil.init() has already been called");
        }
        emf = buildEntityManagerFactory();
    }


    private static EntityManagerFactory buildEntityManagerFactory() {

        Map<String, Object> settings = new HashMap<>();

        settings.put(AvailableSettings.HBM2DDL_AUTO, "none");
//        settings.put(AvailableSettings.SHOW_SQL, "true");
        settings.put(AvailableSettings.FORMAT_SQL, "true");
//        settings.put(AvailableSettings.GENERATE_STATISTICS, "true");


        return new HibernatePersistenceProvider()
                .createContainerEntityManagerFactory(new CustomPersistenceUnitInfo("myPU"),settings);
    }



    /**
     * Returns the shared {@code EntityManagerFactory}.
     *
     * @return the instance created by {@link #init()}; never {@code null}
     * @throws IllegalStateException if {@code init()} has not completed successfully yet
     */
    public static EntityManagerFactory getEntityManagerFactory() {
        if (emf == null) {
            throw new IllegalStateException("JPAUtil.init() has not completed successfully");
        }
        return emf;
    }



    public static void rollBackTransaction(EntityTransaction tx) {
        if (tx != null && tx.isActive()) {
            try {
                tx.rollback();
            } catch (Exception e) {
                LOGGER.error("Exception occurred while rolling back transaction" ,e);
            }
        }
    }


    /**
     * Closes the {@code EntityManagerFactory}. Does nothing if it was never created or is already closed.
     */
    public static void shutdown() {
        if (emf != null && emf.isOpen()) {
            emf.close();
        }
    }
}
