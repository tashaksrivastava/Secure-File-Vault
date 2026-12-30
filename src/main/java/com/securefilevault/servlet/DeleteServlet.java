package com.securefilevault.servlet;

import com.securefilevault.service.*;

import jakarta.servlet.annotation.*;
import jakarta.servlet.http.*;

import java.io.*;
import java.sql.*;

@WebServlet("/delete")
public class DeleteServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    private final FileDeleteService deleteService = new FileDeleteService();

    // Handle file deletion requests
    @Override
    protected void doPost(
            HttpServletRequest request,
            HttpServletResponse response)
            throws IOException {

        request.setCharacterEncoding("UTF-8");

        // Security headers
        response.setHeader(
                "Cache-Control",
                "no-store");

        response.setHeader(
                "X-Content-Type-Options",
                "nosniff");

        // Retrieve existing session
        HttpSession session = request.getSession(false);

        // Verify authentication
        if (session == null ||
                !(session.getAttribute("userId") instanceof Long userId) ||
                userId <= 0) {

            response.sendRedirect(
                    request.getContextPath() + "/login");

            return;
        }

        // Reject query parameters
        if (request.getQueryString() != null) {

            response.sendError(
                    HttpServletResponse.SC_BAD_REQUEST,
                    "Invalid deletion request.");

            return;
        }

        // Retrieve CSRF token
        String[] csrfTokens = request.getParameterValues("csrfToken");

        // Validate CSRF token
        if (csrfTokens == null ||
                csrfTokens.length != 1 ||
                !SessionForms.matches(
                        session,
                        csrfTokens[0])) {

            response.sendError(
                    HttpServletResponse.SC_FORBIDDEN,
                    "Session expired or invalid request.");

            return;
        }

        // Retrieve file ID
        String[] fileIds = request.getParameterValues("fileId");

        // Validate file ID
        if (fileIds == null ||
                fileIds.length != 1 ||
                !fileIds[0].matches("[1-9][0-9]{0,18}")) {

            response.sendError(
                    HttpServletResponse.SC_BAD_REQUEST,
                    "Invalid file ID.");

            return;
        }

        long fileId;

        // Convert file ID into long
        try {

            fileId = Long.parseLong(fileIds[0]);

        } catch (NumberFormatException e) {

            response.sendError(
                    HttpServletResponse.SC_BAD_REQUEST,
                    "Invalid file ID.");

            return;
        }

        boolean deleted;

        try {

            // Delete file after ownership verification
            // Record requested file ID
            request.setAttribute("auditFileId", fileId);

            deleted = deleteService.deleteFile(
                    userId,
                    fileId);

        } catch (SQLException e) {

            log("File deletion database failure. SQL state: "
                    + e.getSQLState()
                    + ", error code: "
                    + e.getErrorCode());

            response.sendError(
                    HttpServletResponse.SC_INTERNAL_SERVER_ERROR,
                    "File deletion is temporarily unavailable.");

            return;
        }

        // Handle missing or unauthorized files
        if (!deleted) {

            response.sendError(
                    HttpServletResponse.SC_NOT_FOUND,
                    "File not found.");

            return;
        }
        // Record successful deletion
        request.setAttribute("auditSuccess", true);
        // Store one-time success message
        session.setAttribute(
                "uploadMessage",
                "File deleted successfully.");

        // Redirect to dashboard
        response.setStatus(
                HttpServletResponse.SC_SEE_OTHER);

        response.setHeader(
                "Location",
                request.getContextPath() + "/dashboard");
    }
}