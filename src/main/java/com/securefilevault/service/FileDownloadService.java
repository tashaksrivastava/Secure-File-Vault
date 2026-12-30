package com.securefilevault.service;

import com.securefilevault.dao.*;
import com.securefilevault.util.*;
import com.securefilevault.service.FileCryptoService.*;

import java.io.*;
import java.security.*;
import java.sql.*;
import java.util.*;

public final class FileDownloadService {

    private final FileDAO fileDAO;

    private final FileCryptoService cryptoService;

    // Initialize database and encryption services
    public FileDownloadService()
            throws IOException, GeneralSecurityException {

        fileDAO = new FileDAO();

        cryptoService = new FileCryptoService(
                VaultKeyStore.fromEnvironment());
    }

    // Retrieve and decrypt a file
    public Optional<DownloadedFile> downloadFile(
            long userId,
            long fileId)
            throws SQLException, GeneralSecurityException {

        // Validate input
        if (userId <= 0 || fileId <= 0) {

            throw new IllegalArgumentException(
                    "Invalid user or file ID.");
        }

        // Retrieve file after ownership verification
        Optional<FileDAO.DownloadData> result = fileDAO.findForDownload(fileId, userId);

        // File does not exist or belongs to another user
        if (result.isEmpty()) {

            return Optional.empty();
        }

        // Extract encrypted file details
        FileDAO.DownloadData data = result.get();

        FileInfo info = data.info();

        EncryptedFile encryptedFile = data.encryptedFile();

        // Additional ownership verification
        if (info.userId() != userId) {

            return Optional.empty();
        }

        // Decrypt and verify file integrity
        byte[] plaintext = cryptoService.decrypt(
                info,
                encryptedFile);

        // Verify decrypted file size
        if (plaintext.length != info.fileSize()) {

            Arrays.fill(plaintext, (byte) 0);

            throw new GeneralSecurityException(
                    "Decrypted file size mismatch.");
        }

        // Return the verified file
        return Optional.of(
                new DownloadedFile(
                        info.fileName(),
                        info.fileType(),
                        plaintext));
    }

    // Container for verified decrypted files
    public static final class DownloadedFile
            implements AutoCloseable {

        private final String fileName;

        private final String fileType;

        private final byte[] content;

        private boolean closed;

        private DownloadedFile(
                String fileName,
                String fileType,
                byte[] content) {

            this.fileName = fileName;

            this.fileType = fileType;

            this.content = content;
        }

        // Retrieve original file name
        public String fileName() {

            return fileName;
        }

        // Retrieve original file type
        public String fileType() {

            return fileType;
        }

        // Retrieve file size
        public long fileSize() {

            return content.length;
        }

        // Write verified file contents to an output stream
        public void writeTo(OutputStream output)
                throws IOException {

            if (closed) {

                throw new IllegalStateException(
                        "Downloaded file is already closed.");
            }

            output.write(content);
        }

        // Clear decrypted content from this buffer
        @Override
        public void close() {

            if (!closed) {

                Arrays.fill(content, (byte) 0);

                closed = true;
            }
        }

        // Prevent accidental exposure through logging
        @Override
        public String toString() {

            return "DownloadedFile[REDACTED]";
        }
    }
}