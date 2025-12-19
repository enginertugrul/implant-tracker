package com.avalansheee.patient_reminder_logger.util;

import com.avalansheee.patient_reminder_logger.exceptions.ServiceException;
import com.avalansheee.patient_reminder_logger.persistence.CustomPersistenceUnitInfo;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.EntityTransaction;
import org.hibernate.cfg.AvailableSettings;
import org.hibernate.jpa.HibernatePersistenceProvider;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;


import java.util.HashMap;
import java.util.Map;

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
                LOGGER.error("Exception occurred while rolling back transaction");
                throw new ServiceException("İşlemi geri sararken");
            }
        }
    }

    public static void shutdown() {
        if (emf != null) {
            emf.close();
        }
    }
}
