package com.securefilevault.servlet;

import com.securefilevault.dao.UserDAO;
import com.securefilevault.model.User;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.sql.SQLException;
import java.util.Locale;
import java.util.Optional;

@WebServlet("/dashboard")
public class DashboardServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;
    private static final String DASHBOARD_PAGE = "/WEB-INF/views/dashboard.jsp";
    private final UserDAO userDAO = new UserDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        response.setHeader("Cache-Control", "no-store");

        HttpSession session = request.getSession(false);
        if (session == null || !(session.getAttribute("userId") instanceof Long userId)) {
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }

        // Take the ID only from the authenticated session.
        Optional<User> account;
        try {
            account = userDAO.findById(userId);
        } catch (SQLException e) {
            log("Dashboard lookup failed. SQL state " + e.getSQLState()
                    + ", error code " + e.getErrorCode());
            response.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR,
                    "Unable to load your vault. Please try again later.");
            return;
        }

        // The user might have been removed since the last login.
        if (account.isEmpty()) {
            session.invalidate();
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }

        String username = account.get().getUsername();
        request.setAttribute("userId", userId);
        request.setAttribute("usernameHtml", htmlText(username));
        request.setAttribute("initials", initialsFor(username));
        request.setAttribute("csrfToken", SessionForms.tokenFor(session));

        request.getRequestDispatcher(DASHBOARD_PAGE).forward(request, response);
    }

    // alex_rao -> AR, alex -> AL, user_42 -> U4, ___ -> CV
    private static String initialsFor(String username) {
        String cleaned = username.replaceAll("[^A-Za-z0-9]+", " ").trim();
        if (cleaned.isEmpty()) {
            return "CV";
        }

        String[] parts = cleaned.split(" ");
        String letters;
        if (parts.length > 1) {
            letters = parts[0].substring(0, 1)
                    + parts[parts.length - 1].substring(0, 1);
        } else {
            letters = cleaned.substring(0, Math.min(2, cleaned.length()));
        }
        return letters.toUpperCase(Locale.ROOT);
    }

    // The JSP uses this value only as text between HTML tags.
    private static String htmlText(String value) {
        return value.replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\"", "&quot;")
                .replace("'", "&#39;");
    }
}
