package com.securefilevault.dao;

import com.securefilevault.util.DatabaseConnection;

import java.sql.*;

public final class ActivityLogDAO {

    // Insert a security event into the audit table
    public void insert(
            Long userId,
            String action,
            boolean success,
            String ip,
            Long fileId) throws SQLException {

        String sql = """
                INSERT INTO activity_logs
                (
                    user_id,
                    `action`,
                    `status`,
                    ip_address,
                    file_reference
                )
                VALUES (?, ?, ?, ?, ?)
                """;

        try (
                Connection con =
                        DatabaseConnection.getConnection();

                PreparedStatement ps =
                        con.prepareStatement(sql)) {

            // Authenticated user ID
            ps.setObject(1, userId, Types.BIGINT);

            // Security event name
            ps.setString(2, action);

            // Event status
            ps.setString(
                    3,
                    success ? "SUCCESS" : "FAILED");

            // Request IP address
            ps.setString(4, ip);

            // Associated file ID
            ps.setObject(5, fileId, Types.BIGINT);

            // Execute insertion
            if (ps.executeUpdate() != 1) {

                throw new SQLException(
                        "Audit insert failed.");
            }
        }
    }
}