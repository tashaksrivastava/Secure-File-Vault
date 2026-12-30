package com.securefilevault.model;

import java.time.*;
import java.time.format.*;
import java.util.*;

public record VaultFile(

        long fileId,
        String fileName,
        long fileSize,
        String fileType,
        LocalDateTime uploadedAt

) {

    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern(
            "dd MMM yyyy, hh:mm a",
            Locale.ENGLISH);

    // Convert bytes into readable file sizes
    public String getFormattedSize() {

        if (fileSize < 1000) {

            return fileSize + " B";
        }

        if (fileSize < 1000_000) {

            return String.format(
                    Locale.ROOT,
                    "%.2f KB",
                    fileSize / 1000.0);
        }

        return String.format(
                Locale.ROOT,
                "%.2f MB",
                fileSize / 1_000_000.0);
    }

    // Format upload date and time
    public String getFormattedDate() {

        return uploadedAt.format(DATE_FORMAT);
    }

    // Generate file type label
    public String getTypeLabel() {

        return switch (fileType) {

            case "application/pdf" -> "PDF";

            case "image/png" -> "PNG";

            case "image/jpeg" -> "JPG";

            case "text/plain" -> "TXT";

            default -> "FILE";
        };
    }

    // JavaBean getters for JSP
    public long getFileId() {

        return fileId;
    }

    public String getFileName() {

        return fileName;
    }
}