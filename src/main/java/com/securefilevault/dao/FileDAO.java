package com.securefilevault.dao;

import com.securefilevault.util.*;
import com.securefilevault.service.FileCryptoService.*;

import java.sql.*;

public class FileDAO {

    public void saveFile(
            FileInfo info,
            EncryptedFile encryptedFile
    ) throws SQLException {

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

            PreparedStatement ps = con.prepareStatement(sql)
        ) {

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
                        "File could not be saved."
                );
            }
        }
    }
}