package com.securefilevault.filter;

import com.securefilevault.dao.ActivityLogDAO;

import jakarta.servlet.*;
import jakarta.servlet.annotation.*;
import jakarta.servlet.http.*;

import java.io.*;
import java.sql.*;

@WebFilter(urlPatterns = {
        "/login",
        "/register",
        "/logout",
        "/dashboard",
        "/upload",
        "/download",
        "/delete"
})
public class AuthenticationFilter implements Filter {

    private final ActivityLogDAO logs = new ActivityLogDAO();

    @Override
    public void doFilter(
            ServletRequest request,
            ServletResponse response,
            FilterChain chain)
            throws IOException, ServletException {

        HttpServletRequest req = (HttpServletRequest) request;

        HttpServletResponse res = (HttpServletResponse) response;

        // Prevent response caching
        res.setHeader(
                "Cache-Control",
                "no-store");

        // Identify the requested operation
        String action = switch (req.getServletPath()) {

            case "/login" -> "LOGIN";

            case "/register" -> "REGISTER";

            case "/logout" -> "LOGOUT";

            case "/dashboard" -> "DASHBOARD";

            case "/upload" -> "UPLOAD";

            case "/download" -> "DOWNLOAD";

            case "/delete" -> "DELETE";

            default -> "UNKNOWN";
        };

        // Retrieve existing session
        HttpSession session = req.getSession(false);

        Long actor = null;

        // Capture authenticated user ID
        if (session != null &&
                session.getAttribute("userId") instanceof Long id &&
                id > 0) {

            actor = id;
        }

        // These servlets handle their own session checks
        boolean handlesOwnSession = action.equals("LOGIN") ||
                action.equals("REGISTER") ||
                action.equals("LOGOUT");

        // Reject unauthenticated access to protected pages
        if (!handlesOwnSession && actor == null) {

            write(
                    req,
                    null,
                    action + "_UNAUTHENTICATED",
                    false,
                    null);

            res.sendRedirect(
                    req.getContextPath() + "/login");

            return;
        }

        String method = req.getMethod();

        // Ignore ordinary login and registration page views
        boolean showForm = (action.equals("LOGIN") ||
                action.equals("REGISTER")) &&
                (method.equals("GET") ||
                        method.equals("HEAD"));

        // Avoid logging every dashboard refresh
        if (showForm || action.equals("DASHBOARD")) {

            chain.doFilter(request, response);

            return;
        }

        try {

            // Process the requested operation
            chain.doFilter(request, response);

        } finally {

            // Read the actual business operation result
            boolean success = Boolean.TRUE.equals(
                    req.getAttribute("auditSuccess"));

            // Read associated file ID
            Long fileId = req.getAttribute("auditFileId") instanceof Long f ? f : null;

            // Capture authenticated user after login
            if (action.equals("LOGIN") ||
                    action.equals("REGISTER")) {

                actor = req.getAttribute("auditLoginId") instanceof Long u ? u : null;
            }

            // Identify rejected login attempts
            if (action.equals("LOGIN") &&
                    Boolean.TRUE.equals(
                            req.getAttribute("loginFailed"))) {

                action = "LOGIN_REJECTED";

            } else if (!success) {

                // Classify unsuccessful requests
                action += switch (res.getStatus()) {

                    case 403 -> "_FORBIDDEN";

                    case 404 -> "_UNAVAILABLE";

                    case 405 -> "_METHOD_REJECTED";

                    case 500 -> "_ERROR";

                    case 400, 413, 415 -> "_INVALID";

                    default -> "";
                };
            }

            // Store audit event
            write(
                    req,
                    actor,
                    action,
                    success,
                    fileId);
        }
    }

    // Centralized audit logging
    private void write(
            HttpServletRequest req,
            Long actor,
            String action,
            boolean success,
            Long fileId) {

        try {

            logs.insert(
                    actor,
                    action,
                    success,
                    req.getRemoteAddr(),
                    fileId);

        } catch (SQLException | RuntimeException e) {

            // Report logging failures without exposing secrets
            req.getServletContext().log(
                    "Audit write failed for "
                            + action
                            + " ("
                            + e.getClass().getSimpleName()
                            + ")");
        }
    }
}