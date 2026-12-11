package com.sds.util;

import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

/**
 * Provides JDBC connections to the SmartDeliveryDB MySQL database.
 * Configuration precedence:
 * 1. Environment variables (SDS_DB_URL, SDS_DB_USER, SDS_DB_PASSWORD)
 * 2. Local file (db.properties or config/db.properties) or classpath resource (/db.properties)
 * 3. Default local MySQL settings
 */
public class DatabaseConnection {
    private static final String DEFAULT_URL = "jdbc:mysql://localhost:3306/SmartDeliveryDB";
    private static final String DEFAULT_USER = "root";
    private static final String DEFAULT_PASSWORD = "";

    private static final String url;
    private static final String user;
    private static final String password;

    static {
        Properties props = loadProperties();
        url = resolveSetting("SDS_DB_URL", props.getProperty("db.url"), DEFAULT_URL, false);
        user = resolveSetting("SDS_DB_USER", props.getProperty("db.user"), DEFAULT_USER, false);
        password = resolveSetting("SDS_DB_PASSWORD", props.getProperty("db.password"), DEFAULT_PASSWORD, true);

        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            System.err.println("MySQL JDBC Driver not found.");
            LoggerUtil.error("MySQL JDBC Driver not found.", e);
        }
    }

    private static Properties loadProperties() {
        Properties props = new Properties();
        try (InputStream cpStream = DatabaseConnection.class.getResourceAsStream("/db.properties")) {
            if (cpStream != null) {
                props.load(cpStream);
            }
        } catch (IOException e) {
            LoggerUtil.warning("Could not read classpath db.properties: " + e.getMessage());
        }

        String[] filePaths = {"config/db.properties", "db.properties"};
        for (String path : filePaths) {
            try (InputStream fileStream = new FileInputStream(path)) {
                props.load(fileStream);
                break;
            } catch (IOException ignored) {
                // External config file is optional
            }
        }
        return props;
    }

    private static String resolveSetting(String envKey, String propValue, String defaultValue, boolean allowEmpty) {
        String envValue = System.getenv(envKey);
        if (isUsable(envValue, allowEmpty)) {
            return envValue;
        }
        if (isUsable(propValue, allowEmpty)) {
            return propValue;
        }
        return defaultValue;
    }

    private static boolean isUsable(String value, boolean allowEmpty) {
        if (value == null) {
            return false;
        }
        return allowEmpty || !value.trim().isEmpty();
    }

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(url, user, password);
    }
}
