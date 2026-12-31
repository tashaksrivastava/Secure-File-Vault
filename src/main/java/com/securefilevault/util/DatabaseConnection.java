package com.securefilevault.util;

import com.zaxxer.hikari.*;
import java.sql.*;

public final class DatabaseConnection {

        // Shared database connection pool
        private static HikariDataSource pool;

        // Prevent reopening during shutdown
        private static boolean stopped;

        private DatabaseConnection() {
        }

        // Retrieve and validate environment variables
        private static String required(String name)
                        throws SQLException {

                String value = System.getenv(name);

                if (value == null || value.isBlank()) {

                        throw new SQLException(
                                        "Missing setting: " + name);
                }

                return value;
        }

        // Prepare database configuration
        private static HikariConfig configuration()
                        throws SQLException {

                // Determine test mode
                boolean test = Boolean.getBoolean("ciphervault.test");

                // Retrieve application environment
                String env = required("CIPHERVAULT_ENV").strip();

                // Allow only supported environments
                if (!env.equals("local")
                                && !env.equals("production")) {

                        throw new SQLException(
                                        "CIPHERVAULT_ENV must be local or production.");
                }

                boolean production = env.equals("production");

                // Prevent test execution in production
                if (production && test) {

                        throw new SQLException(
                                        "Test mode is disabled in production.");
                }

                // Local and testing configuration
                String host = "127.0.0.1";

                int port = 3306;

                String database = test
                                ? "ciphervault_test"
                                : "ciphervault_db";

                String user = test
                                ? "cipher_test"
                                : "cipher_app";

                String passwordVar = test
                                ? "CIPHERVAULT_TEST_DB_PASSWORD"
                                : "CIPHERVAULT_DB_PASSWORD";

                // Production database configuration
                if (production) {

                        host = required(
                                        "CIPHERVAULT_DB_HOST").strip();

                        String rawPort = required(
                                        "CIPHERVAULT_DB_PORT").strip();

                        database = required(
                                        "CIPHERVAULT_DB_NAME").strip();

                        user = required(
                                        "CIPHERVAULT_DB_USER").strip();

                        passwordVar = "CIPHERVAULT_PROD_DB_PASSWORD";

                        // Validate database hostname
                        if (host.length() > 253
                                        || !host.matches("[A-Za-z0-9.-]+")) {

                                throw new SQLException(
                                                "Invalid database hostname.");
                        }

                        for (String label : host.split("\\.", -1)) {

                                if (!label.matches(
                                                "[A-Za-z0-9](?:[A-Za-z0-9-]{0,61}[A-Za-z0-9])?")) {

                                        throw new SQLException(
                                                        "Invalid database hostname.");
                                }
                        }

                        // Validate database port
                        if (!rawPort.matches("[0-9]{1,5}")) {

                                throw new SQLException(
                                                "Invalid database port.");
                        }

                        port = Integer.parseInt(rawPort);

                        if (port < 1 || port > 65535) {

                                throw new SQLException(
                                                "Invalid database port.");
                        }

                        // Validate database name
                        if (!database.matches(
                                        "[A-Za-z0-9_-]{1,64}")) {

                                throw new SQLException(
                                                "Invalid database name.");
                        }

                        // Reject production root account
                        if (user.equalsIgnoreCase("root")) {

                                throw new SQLException(
                                                "Use a dedicated database account.");
                        }
                }

                // Create HikariCP configuration
                HikariConfig config = new HikariConfig();

                // MySQL JDBC driver
                config.setDriverClassName(
                                "com.mysql.cj.jdbc.Driver");

                // Construct database connection URL
                config.setJdbcUrl(
                                "jdbc:mysql://"
                                                + host
                                                + ":"
                                                + port
                                                + "/"
                                                + database);

                // Database credentials
                config.setUsername(user);

                config.setPassword(
                                required(passwordVar));

                // Database transport security
                config.addDataSourceProperty(
                                "sslMode",
                                production
                                                ? "VERIFY_IDENTITY"
                                                : "REQUIRED");

                // Database connection timeout
                config.addDataSourceProperty(
                                "connectTimeout",
                                "5000");

                // Database socket timeout
                config.addDataSourceProperty(
                                "socketTimeout",
                                "30000");

                // Connection pool name
                config.setPoolName(
                                test
                                                ? "CipherVault-Test-Pool"
                                                : "CipherVault-Pool");

                // Maximum simultaneous connections
                config.setMaximumPoolSize(
                                test ? 3 : 5);

                // Maintain one idle connection
                config.setMinimumIdle(1);

                // Maximum wait for an available connection
                config.setConnectionTimeout(5000);

                // Connection validation timeout
                config.setValidationTimeout(3000);

                // Remove excess idle connections after 5 minutes
                config.setIdleTimeout(300000);

                // Maximum connection lifetime of 30 minutes
                config.setMaxLifetime(1800000);

                // Automatically commit database operations
                config.setAutoCommit(true);

                return config;
        }

        // Initialize or reuse the database pool
        private static synchronized HikariDataSource getPool()
                        throws SQLException {

                if (stopped) {

                        throw new SQLException(
                                        "Database service has stopped.");
                }

                if (pool == null) {

                        try {

                                pool = new HikariDataSource(
                                                configuration());

                        } catch (RuntimeException e) {

                                throw new SQLException(
                                                "Database pool initialization failed.",
                                                e);
                        }
                }

                return pool;
        }

        // Borrow a database connection
        public static Connection getConnection()
                        throws SQLException {

                return getPool().getConnection();
        }

        // Close database pool during application shutdown
        public static synchronized void shutdown() {

                stopped = true;

                if (pool != null) {

                        pool.close();

                        pool = null;
                }
        }
}