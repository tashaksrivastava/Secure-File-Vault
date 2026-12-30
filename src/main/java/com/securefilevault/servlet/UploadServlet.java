package com.securefilevault.servlet;

import com.securefilevault.service.*;

import jakarta.servlet.*;
import jakarta.servlet.annotation.*;
import jakarta.servlet.http.*;

import java.io.*;
import java.security.*;
import java.sql.*;
import java.util.*;
import java.nio.charset.*;

@WebServlet("/upload")

@MultipartConfig(
        fileSizeThreshold = FileCryptoService.MAX_FILE_BYTES,
        maxFileSize = FileCryptoService.MAX_FILE_BYTES,
        maxRequestSize = FileCryptoService.MAX_FILE_BYTES + 1024 * 1024)
public class UploadServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    private FileUploadService uploadService;

    // Initialize upload service
    @Override
    public void init() throws ServletException {

        try {

            uploadService = new FileUploadService();

        } catch (IOException | GeneralSecurityException e) {

            log("Upload initialization failed: "
                    + e.getClass().getSimpleName());

            throw new ServletException(
                    "Upload service could not start.");
        }
    }

    // Handle file upload requests
    @Override
    protected void doPost(
            HttpServletRequest request,
            HttpServletResponse response) throws IOException, ServletException {

        request.setCharacterEncoding("UTF-8");

        response.setHeader(
                "Cache-Control",
                "no-store");

        // Retrieve existing session
        HttpSession session = request.getSession(false);

        // Verify authenticated user
        if (session == null ||
                !(session.getAttribute("userId") instanceof Long userId)) {

            response.sendRedirect(
                    request.getContextPath() + "/login");

            return;
        }

        // Verify multipart request
        String contentType = request.getContentType();

        if (contentType == null ||
                !contentType.split(";", 2)[0]
                        .trim()
                        .equalsIgnoreCase("multipart/form-data")) {

            response.sendError(
                    HttpServletResponse.SC_UNSUPPORTED_MEDIA_TYPE,
                    "Invalid request format.");

            return;
        }

        // Read multipart form data
        Collection<Part> parts;

        try {

            parts = request.getParts();

        } catch (IllegalStateException e) {

            response.sendError(
                    413,
                    "Maximum file size is " + FileUploadService.MAX_FILE_SIZE_LABEL + ".");

            return;

        } catch (ServletException e) {

            response.sendError(
                    HttpServletResponse.SC_BAD_REQUEST,
                    "Invalid upload request.");

            return;
        }

        byte[] fileBytes = null;

        try {

            // Expect one file and one CSRF token
            if (parts.size() != 2) {

                response.sendError(
                        HttpServletResponse.SC_BAD_REQUEST,
                        "Invalid form submission.");

                return;
            }

            // Retrieve CSRF token
            Part tokenPart = request.getPart("csrfToken");

            if (tokenPart == null ||
                    tokenPart.getSubmittedFileName() != null ||
                    tokenPart.getSize() > 128) {

                response.sendError(
                        HttpServletResponse.SC_FORBIDDEN,
                        "Invalid security token.");

                return;
            }

            String csrfToken;

            try (InputStream tokenInput = tokenPart.getInputStream()) {

                csrfToken = new String(
                        tokenInput.readNBytes(128),
                        StandardCharsets.UTF_8);
            }

            // Validate CSRF token
            if (!SessionForms.matches(session, csrfToken)) {

                response.sendError(
                        HttpServletResponse.SC_FORBIDDEN,
                        "Invalid or expired request.");

                return;
            }

            // Retrieve uploaded file
            Part filePart = request.getPart("file");

            if (filePart == null ||
                    filePart.getSubmittedFileName() == null ||
                    filePart.getSize() == 0) {

                session.setAttribute(
                        "uploadMessage",
                        "Please select a non-empty file.");

                redirectToDashboard(request, response);

                return;
            }

            // Validate maximum file size
            if (filePart.getSize() > FileCryptoService.MAX_FILE_BYTES) {

                response.sendError(
                        413,
                        "Maximum file size is " + FileUploadService.MAX_FILE_SIZE_LABEL + ".");

                return;
            }

            // Retrieve original file name
            String fileName = filePart.getSubmittedFileName();

            // Read file contents
            try (InputStream input = filePart.getInputStream()) {

                fileBytes = input.readNBytes(
                        FileCryptoService.MAX_FILE_BYTES + 1);
            }

            // Verify complete file was received
            if (fileBytes.length != filePart.getSize()) {

                response.sendError(
                        HttpServletResponse.SC_BAD_REQUEST,
                        "Incomplete file upload.");

                return;
            }

            // Upload encrypted file and retrieve generated ID
            Long fileId = uploadService.uploadFile(
                    userId,
                    fileName,
                    fileBytes);

            // Record successful file upload
            request.setAttribute(
                    "auditFileId",
                    fileId);

            request.setAttribute(
                    "auditSuccess",
                    true);

            // Set success message
            session.setAttribute(
                    "uploadMessage",
                    "File encrypted and uploaded successfully.");

        } catch (IllegalArgumentException e) {

            session.setAttribute(
                    "uploadMessage",
                    "Invalid file name, format or size.");

        } catch (SQLException e) {

            log("Upload database failure. SQL state: "
                    + e.getSQLState()
                    + ", error code: "
                    + e.getErrorCode());

            session.setAttribute(
                    "uploadMessage",
                    "Unable to save the file. Please try again.");

        } catch (GeneralSecurityException e) {

            log("File encryption failed: "
                    + e.getClass().getSimpleName());

            session.setAttribute(
                    "uploadMessage",
                    "Encryption failed. File was not uploaded.");

        } finally {

            // Clear temporary plaintext byte array
            if (fileBytes != null) {

                Arrays.fill(fileBytes, (byte) 0);
            }

            // Clean up multipart resources
            for (Part part : parts) {

                try {

                    part.delete();

                } catch (IOException e) {

                    log("Temporary upload cleanup failed.");
                }
            }
        }

        // Redirect after processing
        redirectToDashboard(request, response);
    }

    // Dashboard redirect helper method
    private void redirectToDashboard(
            HttpServletRequest request,
            HttpServletResponse response) throws IOException {

        response.sendRedirect(
                request.getContextPath() + "/dashboard");
    }
}