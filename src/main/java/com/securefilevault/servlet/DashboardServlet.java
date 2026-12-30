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

    private static final String DASHBOARD_PAGE = "/WEB-INF/views/dashboard.jsp";

    private static final int PAGE_SIZE = 10;

    private final UserDAO userDAO = new UserDAO();

    private final FileDAO fileDAO = new FileDAO();

    @Override
    protected void doGet(
            HttpServletRequest request,
            HttpServletResponse response)
            throws ServletException, IOException {

        // Prevent browser caching
        response.setHeader(
                "Cache-Control",
                "no-store");

        // Retrieve authenticated session
        HttpSession session = request.getSession(false);

        if (session == null ||
                !(session.getAttribute("userId") instanceof Long userId) ||
                userId <= 0) {

            response.sendRedirect(
                    request.getContextPath() + "/login");

            return;
        }

        // Read requested page number
        int page = 1;

        String pageParameter = request.getParameter("page");

        if (pageParameter != null) {

            try {

                page = Integer.parseInt(pageParameter);

                if (page < 1) {

                    page = 1;
                }

            } catch (NumberFormatException e) {

                page = 1;
            }
        }

        // Calculate database offset
        long offset = (long) (page - 1) * PAGE_SIZE;

        Optional<User> account;

        List<VaultFile> files;

        try {

            // Retrieve authenticated user's details
            account = userDAO.findById(userId);

            if (account.isEmpty()) {

                session.invalidate();

                response.sendRedirect(
                        request.getContextPath() + "/login");

                return;
            }

            // Retrieve one additional record for pagination
            files = fileDAO.findByUserId(
                    userId,
                    PAGE_SIZE + 1,
                    offset);

        } catch (SQLException e) {

            log("Dashboard database failure. SQL state: "
                    + e.getSQLState()
                    + ", error code: "
                    + e.getErrorCode());

            response.sendError(
                    HttpServletResponse.SC_INTERNAL_SERVER_ERROR,
                    "Unable to load your vault.");

            return;
        }

        // Redirect empty additional pages
        if (page > 1 && files.isEmpty()) {

            response.sendRedirect(
                    request.getContextPath() + "/dashboard");

            return;
        }

        // Check whether another page exists
        boolean hasNextPage = files.size() > PAGE_SIZE;

        if (hasNextPage) {

            files = files.subList(0, PAGE_SIZE);
        }

        // Retrieve username
        String username = account.get().getUsername();

        // Set user details
        request.setAttribute(
                "userId",
                userId);

        request.setAttribute(
                "usernameHtml",
                htmlText(username));

        request.setAttribute(
                "initials",
                initialsFor(username));

        // Set file listing
        request.setAttribute(
                "files",
                files);

        // Set pagination details
        request.setAttribute(
                "currentPage",
                page);

        request.setAttribute(
                "hasNextPage",
                hasNextPage);

        request.setAttribute(
                "hasPreviousPage",
                page > 1);

        // Generate CSRF token
        request.setAttribute(
                "csrfToken",
                SessionForms.tokenFor(session));

        // Retrieve upload confirmation or error
        Object uploadMessage = session.getAttribute("uploadMessage");

        if (uploadMessage instanceof String message) {

            request.setAttribute(
                    "uploadMessage",
                    htmlText(message));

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
                    Math.min(2, cleaned.length()));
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