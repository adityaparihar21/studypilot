package com.aismartstudyplanner.database;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;

public class DatabaseManager {
    private static final String URL = getEnvOrDefault("DB_URL", "jdbc:mysql://localhost:3306/ai_study_planner?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC");
    private static final String USER = getEnvOrDefault("DB_USER", "root");
    private static final String PASSWORD = getEnvOrDefault("DB_PASSWORD", "newpassword123");
    private static final int POOL_SIZE = 5;

    private static final BlockingQueue<Connection> pool = new LinkedBlockingQueue<>(POOL_SIZE);

    public static void init() {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            for (int i = 0; i < POOL_SIZE; i++) {
                pool.offer(createConnection());
            }
        } catch (ClassNotFoundException e) {
            throw new RuntimeException("JDBC driver not found. Confirm the MySQL driver dependency is available.", e);
        } catch (SQLException e) {
            throw new RuntimeException("Unable to initialize database pool for URL=" + URL + " and user=" + USER + ". " + getRootCauseMessage(e), e);
        }
    }

    private static Connection createConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }

    public static Connection getConnection() throws SQLException {
        Connection connection = pool.poll();
        if (connection == null || connection.isClosed()) {
            connection = createConnection();
        }
        return connection;
    }

    public static void releaseConnection(Connection connection) {
        if (connection != null) {
            try {
                if (!connection.isClosed()) {
                    pool.offer(connection);
                }
            } catch (SQLException e) {
                // ignore and discard
            }
        }
    }

    public static void shutdown() {
        for (Connection connection : pool) {
            try {
                if (connection != null && !connection.isClosed()) {
                    connection.close();
                }
            } catch (SQLException e) {
                // ignore
            }
        }
    }

    private static String getEnvOrDefault(String key, String defaultValue) {
        String value = System.getenv(key);
        return (value == null || value.isBlank()) ? defaultValue : value;
    }

    private static String getRootCauseMessage(Throwable throwable) {
        Throwable root = throwable;
        while (root.getCause() != null && root.getCause() != root) {
            root = root.getCause();
        }
        return root.getMessage();
    }
}
