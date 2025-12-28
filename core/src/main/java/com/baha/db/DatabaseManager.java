package com.baha.db;

import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.util.Properties;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.sql.Statement;
import java.io.ByteArrayOutputStream;

public class DatabaseManager {
    private static Connection connection;

    public static synchronized Connection getConnection() throws Exception {
        if (connection != null && !connection.isClosed()) return connection;

        // Allow disabling DB support at runtime for debugging or if DB not available
        String disabledEnv = System.getenv("DISABLE_DB");
        String disabledProp = System.getProperty("db.disable");
        if ((disabledEnv != null && disabledEnv.equalsIgnoreCase("true")) || (disabledProp != null && disabledProp.equalsIgnoreCase("true"))) {
            throw new Exception("DB disabled via DISABLE_DB env var or db.disable system property");
        }

        Properties props = new Properties();
        try (InputStream in = DatabaseManager.class.getResourceAsStream("/db.properties")) {
            if (in != null) {
                props.load(in);
            } else {
                System.out.println("db.properties not found on classpath, using defaults (jdbc.url, jdbc.user, jdbc.password)");
            }
        } catch (Exception e) {
            System.err.println("Failed to load db.properties: " + e.getMessage());
        }

        String url = props.getProperty("jdbc.url", "jdbc:mysql://localhost:3306/fireboy_game");
        String user = props.getProperty("jdbc.user", "root");
        String password = props.getProperty("jdbc.password", "");

        // Load JDBC driver (modern JDBC loads automatically, but explicit load is safe)
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException ex) {
            System.err.println("MySQL driver not found: " + ex.getMessage());
        }

        System.out.println("Connecting to DB: " + url + " as user: " + user);
        connection = DriverManager.getConnection(url, user, password);
        System.out.println("DB connection established.");
        initializeSchema();
        return connection;
    }

    public static synchronized void closeConnection() {
        try {
            if (connection != null && !connection.isClosed()) {
                connection.close();
            }
        } catch (Exception e) {
            System.err.println("Error closing DB connection: " + e.getMessage());
        }
        connection = null;
    }

    public static void initializeSchema() {
        try (InputStream in = DatabaseManager.class.getResourceAsStream("/db/schema.sql")) {
            if (in == null) {
                // No schema file provided on classpath
                return;
            }
            // Read input stream using a Java 8 compatible approach
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            byte[] buffer = new byte[4096];
            int n;
            while ((n = in.read(buffer)) != -1) {
                out.write(buffer, 0, n);
            }
            String sql = new String(out.toByteArray(), StandardCharsets.UTF_8);
            // Simple split on semicolon to execute statements sequentially
            try (Statement st = connection.createStatement()) {
                for (String stmt : sql.split(";")) {
                    String t = stmt.trim();
                    if (!t.isEmpty()) {
                        try {
                            st.execute(t);
                        } catch (Exception ex) {
                            // Some statements may fail due to already existing objects; log and continue
                            System.out.println("Schema statement failed or already exists: " + ex.getMessage());
                        }
                    }
                }
            }
        } catch (Exception e) {
            System.err.println("Error initializing DB schema: " + e.getMessage());
        }
    }
}
