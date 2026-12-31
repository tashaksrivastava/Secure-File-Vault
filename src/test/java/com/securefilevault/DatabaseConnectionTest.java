package com.securefilevault;

import com.securefilevault.util.DatabaseConnection;

import java.sql.*;

public class DatabaseConnectionTest {

    public static void main(String[] args)
            throws SQLException {

        try (
                Connection con = DatabaseConnection.getConnection();

                Statement stmt = con.createStatement()) {

            // Verify TLS encryption
            try (
                    ResultSet rs = stmt.executeQuery(
                            "SHOW SESSION STATUS LIKE 'Ssl_cipher'")) {

                if (!rs.next()
                        || rs.getString(2) == null
                        || rs.getString(2).isBlank()) {

                    throw new SQLException(
                            "No TLS cipher detected.");
                }

                System.out.println(
                        "TLS cipher: " + rs.getString(2));
            }

            // Verify access to the users table
            try (
                    ResultSet rs = stmt.executeQuery(
                            "SELECT 1 FROM users LIMIT 1")) {

                rs.next();
            }

            // Display database name
            System.out.println(
                    "Database: " + con.getCatalog());

            System.out.println(
                    "Database connection and users table check passed.");

        } finally {

            // Release pool after testing
            DatabaseConnection.shutdown();
        }
    }
}