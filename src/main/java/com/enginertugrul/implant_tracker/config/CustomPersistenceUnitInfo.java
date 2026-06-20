package com.enginertugrul.implant_tracker.config;
import jakarta.persistence.SharedCacheMode;
import jakarta.persistence.ValidationMode;
import jakarta.persistence.spi.ClassTransformer;
import jakarta.persistence.spi.PersistenceUnitInfo;
import jakarta.persistence.spi.PersistenceUnitTransactionType;



import javax.sql.DataSource;
import java.net.URL;
import java.util.List;
import java.util.Properties;


/**
 * Programmatic {@link jakarta.persistence.spi.PersistenceUnitInfo} implementation that supplies Hibernate and entity registration metadata.
 *
 * <p> Supplies a persistence unit name provided at construction time, declares resource-local transactions, and enumerates managed entity class names for the container factory created in {@link com.enginertugrul.implant_tracker.util.JPAUtil}.
 *
 * @apiNote Instantiate with the same persistence unit name expected by {@code JPAUtil} when building the {@code EntityManagerFactory}.
 *
 * @see com.enginertugrul.implant_tracker.util.JPAUtil
 * @see com.enginertugrul.implant_tracker.config.DatabaseConfig
 * @see org.hibernate.jpa.HibernatePersistenceProvider
 */
public class CustomPersistenceUnitInfo implements PersistenceUnitInfo {



    private final String persistenceUnitName;

    public CustomPersistenceUnitInfo(String persistenceUnitName) {
        this.persistenceUnitName = persistenceUnitName;
    }

    @Override
    public String getPersistenceUnitName() {
        return persistenceUnitName;
    }

    @Override
    public String getPersistenceProviderClassName() {
        return "org.hibernate.jpa.HibernatePersistenceProvider";
    }

    @Override
    public PersistenceUnitTransactionType getTransactionType() {
        return PersistenceUnitTransactionType.RESOURCE_LOCAL;
    }

    @Override
    public DataSource getJtaDataSource() {
        return null;
    }

    @Override
    public DataSource getNonJtaDataSource() {

        return DatabaseConfig.getDataSource();
    }

    @Override
    public List<String> getMappingFileNames() {
        return List.of();
    }

    @Override
    public List<URL> getJarFileUrls() {
        return List.of();
    }

    @Override
    public URL getPersistenceUnitRootUrl() {
        return null;
    }

    @Override
    public List<String> getManagedClassNames() {
        return List.of(
                "com.enginertugrul.implant_tracker.model.entity.Appointment",
                "com.enginertugrul.implant_tracker.model.entity.Patient",
                "com.enginertugrul.implant_tracker.model.entity.Admin");

    }

    @Override
    public boolean excludeUnlistedClasses() {
        return false;
    }

    @Override
    public SharedCacheMode getSharedCacheMode() {
        return null;
    }

    @Override
    public ValidationMode getValidationMode() {
        return null;
    }

    @Override
    public Properties getProperties() {
        return null;
    }

    @Override
    public String getPersistenceXMLSchemaVersion() {
        return "";
    }

    @Override
    public ClassLoader getClassLoader() {
        return null;
    }

    @Override
    public void addTransformer(ClassTransformer classTransformer) {

    }

    @Override
    public ClassLoader getNewTempClassLoader() {
        return null;
    }
}
