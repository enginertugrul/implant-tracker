//package com.avalansheee.patient_reminder_logger;
//
//import java.io.IOException;
//import java.io.InputStream;
//import java.sql.*;
//import com.zaxxer.hikari.HikariConfig;
//import com.zaxxer.hikari.HikariDataSource;
//import org.flywaydb.core.Flyway;
//
//
//import java.util.Properties;
//
//
//public class DatabaseConnector {
//
//
//
//private static final Properties props = new Properties();
//public static final HikariDataSource dataSource;
////public static final Flyway flyway;
//
//static {
//    HikariDataSource tempDataSource = null;
//    try (InputStream input = DatabaseConnector.class.getClassLoader().getResourceAsStream("config.properties")) {
//        props.load(input);
//        HikariConfig config = new HikariConfig();
//        config.setJdbcUrl(props.getProperty("db.url"));
//        config.setUsername(props.getProperty("db.user"));
//        config.setPassword(props.getProperty("db.password"));
//        config.setMaximumPoolSize(10);
//        config.setMinimumIdle(2);
//        config.setIdleTimeout(30000);
//        config.setConnectionTimeout(30000);
//        tempDataSource = new HikariDataSource(config);
//    } catch (IOException ex) {
//        ex.printStackTrace();
//    }
//    dataSource = tempDataSource;
////    flyway = Flyway.configure().dataSource(dataSource).locations("classpath:migration").load();
//}
//
//public static Connection connect() throws SQLException {
//    return dataSource.getConnection();
//}
//
//
//
//
//
//
//
//}
