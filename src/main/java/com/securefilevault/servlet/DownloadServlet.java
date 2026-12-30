package com.securefilevault.servlet;

import com.securefilevault.service.*;
import com.securefilevault.service.FileDownloadService.*;

import jakarta.servlet.*;
import jakarta.servlet.annotation.*;
import jakarta.servlet.http.*;

import java.io.*;
import java.security.*;
import java.sql.*;
import java.util.*;

@WebServlet("/download")
public class DownloadServlet extends HttpServlet {

        private static final long serialVersionUID = 1L;

        private FileDownloadService downloadService;

        // Initialize download service
        @Override
        public void init() throws ServletException {

                try {

                        downloadService = new FileDownloadService();

                } catch (IOException | GeneralSecurityException e) {

                        log("Download service initialization failed: "
                                        + e.getClass().getSimpleName());

                        throw new ServletException(
                                        "Download service could not start.");
                }
        }

        // Handle file download requests
        @Override
        protected void doGet(
                        HttpServletRequest request,
                        HttpServletResponse response)
                        throws IOException {

                // Security headers
                response.setHeader(
                                "Cache-Control",
                                "no-store");

                response.setHeader(
                                "X-Content-Type-Options",
                                "nosniff");

                // Retrieve authenticated session
                HttpSession session = request.getSession(false);

                // Verify authentication
                if (session == null ||
                                !(session.getAttribute("userId") instanceof Long userId) ||
                                userId <= 0) {

                        response.sendRedirect(
                                        request.getContextPath() + "/login");

                        return;
                }

                // Retrieve file ID
                String[] fileIds = request.getParameterValues("fileId");

                // Reject missing or duplicate parameters
                if (fileIds == null ||
                                fileIds.length != 1 ||
                                !fileIds[0].matches("[1-9][0-9]{0,18}")) {

                        response.sendError(
                                        HttpServletResponse.SC_BAD_REQUEST,
                                        "Invalid file ID.");

                        return;
                }

                long fileId;

                // Convert file ID into a long
                try {

                        fileId = Long.parseLong(fileIds[0]);

                } catch (NumberFormatException e) {

                        response.sendError(
                                        HttpServletResponse.SC_BAD_REQUEST,
                                        "Invalid file ID.");

                        return;
                }

                Optional<DownloadedFile> result;

                try {

                        // Verify ownership and decrypt the file
                        // Record requested file ID
                        request.setAttribute("auditFileId", fileId);

                        result = downloadService.downloadFile(
                                        userId,
                                        fileId);

                } catch (SQLException e) {

                        log("Download database failure. SQL state: "
                                        + e.getSQLState()
                                        + ", error code: "
                                        + e.getErrorCode());

                        response.sendError(
                                        HttpServletResponse.SC_INTERNAL_SERVER_ERROR,
                                        "Download is temporarily unavailable.");

                        return;

                } catch (GeneralSecurityException e) {

                        log("File decryption failed: "
                                        + e.getClass().getSimpleName());

                        response.sendError(
                                        HttpServletResponse.SC_INTERNAL_SERVER_ERROR,
                                        "Download is temporarily unavailable.");

                        return;
                }

                // Reject missing or unauthorized files
                if (result.isEmpty()) {

                        response.sendError(
                                        HttpServletResponse.SC_NOT_FOUND,
                                        "File not found.");

                        return;
                }

                // Automatically clear plaintext after download
                try (DownloadedFile file = result.get()) {

                        // Validate file name before using it in headers
                        String fileName = safeFileName(file.fileName());

                        // Force browser download
                        response.setContentType(
                                        "application/octet-stream");

                        response.setHeader(
                                        "Content-Disposition",
                                        "attachment; filename=\"" + fileName + "\"");

                        // Set original file size
                        response.setContentLengthLong(
                                        file.fileSize());

                        // Send verified file contents
                        file.writeTo(
                                        response.getOutputStream());

                        response.flushBuffer();
                        // Record successful server-side file transfer
                        request.setAttribute("auditSuccess", true);
                }
        }

        // Prevent unsafe file names in HTTP headers
        private String safeFileName(String fileName) {

                if (fileName == null ||
                                fileName.length() > 120 ||
                                !fileName.matches(
                                                "(?i)[a-z0-9][a-z0-9 _()\\-]*\\.(pdf|png|jpg|jpeg|txt)")) {

                        return "download.bin";
                }

                return fileName;
        }
}