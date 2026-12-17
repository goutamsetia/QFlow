package com.qflow.database;

public class DatabaseConfig {

    public static final String URL = envOrDefault(
            "QFLOW_DB_URL",
            "jdbc:mysql://127.0.0.1:3306/qflow"
    );

    public static final String USERNAME = envOrDefault(
            "QFLOW_DB_USER",
            "root"
    );

    public static final String PASSWORD = envOrDefault(
            "QFLOW_DB_PASSWORD",
            ""
    );

    private static String envOrDefault(String key, String fallback) {
        String value = System.getenv(key);
        return (value != null && !value.isEmpty()) ? value : fallback;
    }
}
