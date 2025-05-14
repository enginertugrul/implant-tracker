package com.avalansheee.patient_reminder_logger;

import java.io.IOException;
import java.io.InputStream;
import java.sql.*;
import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;
import java.util.Properties;


public class DatabaseConnector {





private static final Properties props = new Properties();
private static final HikariDataSource dataSource;

static {
    HikariDataSource tempDataSource = null;
    try (InputStream input = DatabaseConnector.class.getClassLoader().getResourceAsStream("config.properties")) {
        props.load(input);
        HikariConfig config = new HikariConfig();
        config.setJdbcUrl(props.getProperty("db.url"));
        config.setUsername(props.getProperty("db.user"));
        config.setPassword(props.getProperty("db.password"));
        config.setMaximumPoolSize(7);
        config.setMinimumIdle(2);
        config.setIdleTimeout(30000);
        config.setConnectionTimeout(30000);
        tempDataSource = new HikariDataSource(config);
    } catch (IOException ex) {
        ex.printStackTrace();
    }
    dataSource = tempDataSource;
}

public static Connection connect() throws SQLException {
    return dataSource.getConnection();
}




    public boolean isValidLogin(String username, String password) {
        String query = "SELECT * FROM users WHERE username = ? AND password = ?";
        try (Connection conn = connect();
             PreparedStatement stmt = conn.prepareStatement(query)) {
            stmt.setString(1, username);
            stmt.setString(2, password);
            ResultSet rs = stmt.executeQuery();
            return rs.next();
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }






}
