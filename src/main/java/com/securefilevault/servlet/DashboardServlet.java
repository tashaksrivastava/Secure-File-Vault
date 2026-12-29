package com.securefilevault.servlet;

import com.securefilevault.dao.*;
import com.securefilevault.model.*;

import jakarta.servlet.*;
import jakarta.servlet.annotation.*;
import jakarta.servlet.http.*;

import java.io.*;
import java.sql.*;
import java.util.*;

@WebServlet("/dashboard")
public class DashboardServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    private static final String DASHBOARD_PAGE =
            "/WEB-INF/views/dashboard.jsp";

    private final UserDAO userDAO = new UserDAO();

    @Override
    protected void doGet(
            HttpServletRequest request,
            HttpServletResponse response
    ) throws ServletException, IOException {

        // Prevent browser caching
        response.setHeader(
                "Cache-Control",
                "no-store"
        );

        // Retrieve existing session
        HttpSession session = request.getSession(false);

        // Verify authentication
        if (session == null ||
                !(session.getAttribute("userId")
                        instanceof Long userId)) {

            response.sendRedirect(
                    request.getContextPath() + "/login"
            );

            return;
        }

        // Retrieve user details from database
        Optional<User> account;

        try {

            account = userDAO.findById(userId);

        } catch (SQLException e) {

            log("Dashboard lookup failed. SQL state: "
                    + e.getSQLState()
                    + ", error code: "
                    + e.getErrorCode());

            response.sendError(
                    HttpServletResponse.SC_INTERNAL_SERVER_ERROR,
                    "Unable to load your vault. Please try again later."
            );

            return;
        }

        // Handle missing account
        if (account.isEmpty()) {

            session.invalidate();

            response.sendRedirect(
                    request.getContextPath() + "/login"
            );

            return;
        }

        // Retrieve username
        String username = account.get().getUsername();

        // Set dashboard attributes
        request.setAttribute("userId", userId);

        request.setAttribute(
                "usernameHtml",
                htmlText(username)
        );

        request.setAttribute(
                "initials",
                initialsFor(username)
        );

        // Generate CSRF token
        request.setAttribute(
                "csrfToken",
                SessionForms.tokenFor(session)
        );

        // Retrieve upload confirmation or error message
        Object uploadMessage =
                session.getAttribute("uploadMessage");

        if (uploadMessage instanceof String message) {

            request.setAttribute(
                    "uploadMessage",
                    htmlText(message)
            );

            // Remove message after displaying it once
            session.removeAttribute("uploadMessage");
        }

        // Forward request to dashboard
        request.getRequestDispatcher(DASHBOARD_PAGE)
                .forward(request, response);
    }

    // Generate profile avatar initials
    private static String initialsFor(String username) {

        String cleaned = username
                .replaceAll("[^A-Za-z0-9]+", " ")
                .trim();

        if (cleaned.isEmpty()) {

            return "CV";
        }

        String[] parts = cleaned.split(" ");

        String letters;

        if (parts.length > 1) {

            letters = parts[0].substring(0, 1)
                    + parts[parts.length - 1]
                    .substring(0, 1);

        } else {

            letters = cleaned.substring(
                    0,
                    Math.min(2, cleaned.length())
            );
        }

        return letters.toUpperCase(Locale.ROOT);
    }

    // Escape special HTML characters
    private static String htmlText(String value) {

        return value.replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\"", "&quot;")
                .replace("'", "&#39;");
    }
}