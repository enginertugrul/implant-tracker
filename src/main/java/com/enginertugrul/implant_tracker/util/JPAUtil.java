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
 * <p>
 * Builds a container-managed {@code EntityManagerFactory} using {@link org.hibernate.jpa.HibernatePersistenceProvider} and
 * {@link com.enginertugrul.implant_tracker.config.CustomPersistenceUnitInfo} with Hibernate settings,
 * then exposes factory access and rollback helpers for transaction coordination.
 *
 * @implNote Each call to {@link #getEntityManagerFactory()} rebuilds and replaces the static factory reference rather than reusing an existing instance.
 *
 * @apiNote Application startup in {@link com.enginertugrul.implant_tracker.ImplantTrackerApp} should obtain the factory once
 * and pass it into services via {@link com.enginertugrul.implant_tracker.config.DependencyConfig}.
 *
 * @see com.enginertugrul.implant_tracker.config.CustomPersistenceUnitInfo
 * @see com.enginertugrul.implant_tracker.transaction.TransactionRunner
 * @see org.hibernate.jpa.HibernatePersistenceProvider
 */
public class JPAUtil {


    private static final Logger LOGGER = LoggerFactory.getLogger(JPAUtil.class);

    private static EntityManagerFactory emf;

    private static EntityManagerFactory buildEntityManagerFactory() {

        Map<String, Object> settings = new HashMap<>();

        settings.put(AvailableSettings.HBM2DDL_AUTO, "none");
//        settings.put(AvailableSettings.SHOW_SQL, "true");
        settings.put(AvailableSettings.FORMAT_SQL, "true");
//        settings.put(AvailableSettings.GENERATE_STATISTICS, "true");


        return new HibernatePersistenceProvider()
                .createContainerEntityManagerFactory(new CustomPersistenceUnitInfo("myPU"),settings);
    }

    public static EntityManagerFactory getEntityManagerFactory() {
        emf = buildEntityManagerFactory();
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

    public static void shutdown() {
        if (emf != null) {
            emf.close();
        }
    }
}
