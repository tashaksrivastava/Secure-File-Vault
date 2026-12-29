package com.securefilevault.util;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public final class DatabaseConnection {

    // Determine whether test mode is enabled
    private static final boolean TEST_MODE =
            Boolean.getBoolean("ciphervault.test");

    // Select database
    private static final String DATABASE =
            TEST_MODE
                    ? "ciphervault_test"
                    : "ciphervault_db";

    // Database connection URL
    private static final String URL =
            "jdbc:mysql://127.0.0.1:3306/"
            + DATABASE
            + "?sslMode=REQUIRED";

    // Select database account
    private static final String USERNAME =
            TEST_MODE
                    ? "cipher_test"
                    : "cipher_app";

    private DatabaseConnection() {
    }

    public static Connection getConnection()
        throws SQLException {

    String password = System.getenv(
            TEST_MODE
                    ? "CIPHERVAULT_TEST_DB_PASSWORD"
                    : "CIPHERVAULT_DB_PASSWORD"
    );

    if (password == null || password.isBlank()) {
        throw new SQLException(
                "Database password is not configured."
        );
    }

    try {
        Class.forName("com.mysql.cj.jdbc.Driver");

    } catch (ClassNotFoundException e) {

        throw new SQLException(
                "MySQL JDBC driver not found.", e
        );
    }

    return DriverManager.getConnection(
            URL,
            USERNAME,
            password
    );
}
}