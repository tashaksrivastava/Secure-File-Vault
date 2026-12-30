package com.securefilevault.dao;

import com.securefilevault.util.*;
import com.securefilevault.model.*;
import com.securefilevault.service.FileCryptoService.*;

import java.sql.*;
import java.util.*;

public class FileDAO {

    // Store encrypted file details for downloading
    public record DownloadData(
            FileInfo info,
            EncryptedFile encryptedFile) {

        @Override
        public String toString() {
            return "DownloadData[REDACTED]";
        }
    }

    // Save encrypted file and return generated file ID
    public Long saveFile(
            FileInfo info,
            EncryptedFile encryptedFile) throws SQLException {

        String sql = """
                INSERT INTO vault_files
                (
                    user_id,
                    file_name,
                    file_size,
                    file_type,
                    encrypted_data,
                    iv,
                    key_version
                )
                VALUES (?, ?, ?, ?, ?, ?, ?)
                """;

        try (
                Connection con = DatabaseConnection.getConnection();

                PreparedStatement ps = con.prepareStatement(
                        sql,
                        Statement.RETURN_GENERATED_KEYS)) {

            ps.setLong(1, info.userId());

            ps.setString(2, info.fileName());

            ps.setLong(3, info.fileSize());

            ps.setString(4, info.fileType());

            ps.setBytes(5, encryptedFile.encryptedData());

            ps.setBytes(6, encryptedFile.iv());

            ps.setInt(7, encryptedFile.keyVersion());

            int rowsAffected = ps.executeUpdate();

            if (rowsAffected != 1) {

                throw new SQLException(
                        "File could not be saved.");
            }

            // Retrieve automatically generated file ID
            try (ResultSet keys = ps.getGeneratedKeys()) {

                return keys.next()
                        ? keys.getLong(1)
                        : null;
            }
        }
    }

    // Retrieve files belonging to a user
    public List<VaultFile> findByUserId(
            long userId,
            int limit,
            long offset) throws SQLException {

        if (userId <= 0 ||
                limit < 1 ||
                limit > 100 ||
                offset < 0) {

            throw new IllegalArgumentException(
                    "Invalid file listing parameters.");
        }

        List<VaultFile> files = new ArrayList<>();

        String sql = """
                SELECT
                    file_id,
                    file_name,
                    file_size,
                    file_type,
                    uploaded_at
                FROM vault_files
                WHERE user_id = ?
                ORDER BY uploaded_at DESC, file_id DESC
                LIMIT ? OFFSET ?
                """;

        try (
                Connection con = DatabaseConnection.getConnection();
                PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setLong(1, userId);

            ps.setInt(2, limit);

            ps.setLong(3, offset);

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {

                    VaultFile file = new VaultFile(

                            rs.getLong("file_id"),

                            rs.getString("file_name"),

                            rs.getLong("file_size"),

                            rs.getString("file_type"),

                            rs.getTimestamp("uploaded_at")
                                    .toLocalDateTime());

                    files.add(file);
                }
            }
        }

        return files;
    }

    // Retrieve an encrypted file belonging to its owner
    public Optional<DownloadData> findForDownload(
            long fileId,
            long userId) throws SQLException {

        if (fileId <= 0 || userId <= 0) {

            throw new IllegalArgumentException(
                    "Invalid file or user ID.");
        }

        String sql = """
                SELECT
                    user_id,
                    file_name,
                    file_size,
                    file_type,
                    encrypted_data,
                    iv,
                    key_version
                FROM vault_files
                WHERE file_id = ?
                  AND user_id = ?
                """;

        try (
                Connection con = DatabaseConnection.getConnection();
                PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setLong(1, fileId);

            ps.setLong(2, userId);

            try (ResultSet rs = ps.executeQuery()) {

                if (!rs.next()) {

                    return Optional.empty();
                }

                try {

                    // Reconstruct original file metadata
                    FileInfo info = new FileInfo(

                            rs.getLong("user_id"),

                            rs.getString("file_name"),

                            rs.getString("file_type"),

                            rs.getLong("file_size"));

                    // Retrieve encrypted content
                    EncryptedFile encryptedFile = new EncryptedFile(

                            rs.getBytes("encrypted_data"),

                            rs.getBytes("iv"),

                            rs.getInt("key_version"));

                    // Return metadata and encrypted content
                    return Optional.of(
                            new DownloadData(
                                    info,
                                    encryptedFile));

                } catch (IllegalArgumentException e) {

                    throw new SQLException(
                            "Invalid stored file data.", e);
                }
            }
        }
    }

    public boolean deleteFile(
            long fileId,
            long userId) throws SQLException {

        if (fileId <= 0 || userId <= 0) {

            throw new IllegalArgumentException(
                    "Invalid file or user ID.");
        }

        String sql = """
                DELETE FROM vault_files
                WHERE file_id = ?
                  AND user_id = ?
                """;

        try (
                Connection con = DatabaseConnection.getConnection();
                PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setLong(1, fileId);

            ps.setLong(2, userId);

            int rowsAffected = ps.executeUpdate();

            return rowsAffected == 1;
        }
    }
}