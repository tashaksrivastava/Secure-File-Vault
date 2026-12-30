package com.securefilevault.service;

import com.securefilevault.dao.*;
import java.sql.*;

public final class FileDeleteService {

    private final FileDAO fileDAO;

    // Initialize file DAO
    public FileDeleteService() {

        fileDAO = new FileDAO();
    }

    // Delete a file belonging to the authenticated user
    public boolean deleteFile(
            long userId,
            long fileId) throws SQLException {

        // Validate authenticated user ID
        if (userId <= 0) {

            throw new IllegalArgumentException(
                    "Invalid user ID.");
        }

        // Validate file ID
        if (fileId <= 0) {

            throw new IllegalArgumentException(
                    "Invalid file ID.");
        }

        // Delete file after ownership verification
        return fileDAO.deleteFile(fileId, userId);
    }
}