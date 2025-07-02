package com.avalansheee.patient_reminder_logger.persistence;

import com.avalansheee.patient_reminder_logger.DatabaseConnector;
import com.zaxxer.hikari.HikariDataSource;
import jakarta.persistence.SharedCacheMode;
import jakarta.persistence.ValidationMode;
import jakarta.persistence.spi.ClassTransformer;
import jakarta.persistence.spi.PersistenceUnitInfo;


import jakarta.persistence.spi.PersistenceUnitTransactionType;
import org.hibernate.dialect.Database;


import javax.sql.DataSource;
import java.net.URL;
import java.util.List;
import java.util.Properties;


public class CustomPersistenceUnitInfo implements PersistenceUnitInfo {


    private static final Properties props = new Properties();

    private String persistenceUnitName;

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

//        HikariDataSource dataSource = new HikariDataSource();
//        dataSource.setJdbcUrl(props.getProperty("db.url"));
//        dataSource.setUsername(props.getProperty("db.user"));
//        dataSource.setPassword(props.getProperty("db.password"));
        return DatabaseConnector.dataSource;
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
//                "com.avalansheee.patient_reminder_logger.model.Appointment",
//                "com.avalansheee.patient_reminder_logger.model.Patient",
                "com.avalansheee.patient_reminder_logger.model.Admin");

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
