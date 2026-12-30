package com.securefilevault.service;

import com.securefilevault.dao.*;
import com.securefilevault.util.*;
import com.securefilevault.service.FileCryptoService.*;

import java.io.*;
import java.sql.*;
import java.security.*;
import java.util.*;
import java.nio.*;
import java.nio.charset.*;

public class FileUploadService {

    public static final String MAX_FILE_SIZE_LABEL = String.format(
            Locale.ROOT, "%.2f MB", FileCryptoService.MAX_FILE_BYTES / 1_000_000.0);

    private final FileDAO fileDAO;

    private final FileCryptoService cryptoService;

    public FileUploadService()
            throws IOException, GeneralSecurityException {

        fileDAO = new FileDAO();

        cryptoService = new FileCryptoService(
                VaultKeyStore.fromEnvironment());
    }

    public Long uploadFile(
        long userId,
        String fileName,
        byte[] fileBytes)
        throws SQLException, GeneralSecurityException {

    if (userId <= 0) {

        throw new IllegalArgumentException(
                "Invalid user.");
    }

    // Validate file
    validateFileName(fileName);

    validateFileSize(fileBytes);

    String fileType = detectFileType(
            fileName,
            fileBytes);

    // Prepare file metadata
    FileInfo info = new FileInfo(
            userId,
            fileName,
            fileType,
            fileBytes.length);

    // Encrypt file
    EncryptedFile encryptedFile =
            cryptoService.encrypt(
                    info,
                    fileBytes);

    // Save encrypted content and return file ID
    return fileDAO.saveFile(
            info,
            encryptedFile);
}

    private void validateFileName(String fileName) {

        if (fileName == null ||
                fileName.isBlank() ||
                fileName.length() > 120) {

            throw new IllegalArgumentException(
                    "Invalid file name.");
        }

        if (!fileName.matches(
                "[A-Za-z0-9][A-Za-z0-9 _()\\-]*\\.[A-Za-z0-9]+")) {

            throw new IllegalArgumentException(
                    "Unsupported file name.");
        }
    }

    private void validateFileSize(byte[] fileBytes) {

        if (fileBytes == null ||
                fileBytes.length == 0 ||
                fileBytes.length > FileCryptoService.MAX_FILE_BYTES) {

            throw new IllegalArgumentException(
                    "File size must be between 1 byte and " + MAX_FILE_SIZE_LABEL + ".");
        }
    }

    private String detectFileType(
            String fileName,
            byte[] data) {

        String extension = fileName
                .substring(fileName.lastIndexOf('.') + 1)
                .toLowerCase(Locale.ROOT);

        switch (extension) {

            case "pdf":

                if (startsWith(
                        data,
                        0x25, 0x50, 0x44, 0x46, 0x2D)) {

                    return "application/pdf";
                }

                break;

            case "png":

                if (startsWith(
                        data,
                        0x89, 0x50, 0x4E, 0x47,
                        0x0D, 0x0A, 0x1A, 0x0A)) {

                    return "image/png";
                }

                break;

            case "jpg":
            case "jpeg":

                if (startsWith(
                        data,
                        0xFF, 0xD8, 0xFF)) {

                    return "image/jpeg";
                }

                break;

            case "txt":

                if (isValidText(data)) {

                    return "text/plain";
                }

                break;

            default:

                throw new IllegalArgumentException(
                        "Unsupported file type.");
        }

        throw new IllegalArgumentException(
                "File content does not match its extension.");
    }

    private boolean startsWith(
            byte[] data,
            int... signature) {

        if (data.length <= signature.length) {

            return false;
        }

        for (int i = 0; i < signature.length; i++) {

            if ((data[i] & 0xFF) != signature[i]) {

                return false;
            }
        }

        return true;
    }

    private boolean isValidText(byte[] data) {

        for (byte value : data) {

            if (value == 0) {

                return false;
            }
        }

        try {

            StandardCharsets.UTF_8
                    .newDecoder()
                    .decode(ByteBuffer.wrap(data));

            return true;

        } catch (CharacterCodingException e) {

            return false;
        }
    }
}