package com.securefilevault.servlet;

import com.securefilevault.model.User;
import com.securefilevault.service.*;

import jakarta.servlet.*;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;

import java.io.*;
import java.security.*;
import java.sql.*;
import java.util.*;

@WebServlet("/login")
public class LoginServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    private static final String LOGIN_PAGE = "/WEB-INF/views/login.jsp";

    private UserService userService;

    // Shared login rate limiter
    private final LoginRateLimiter limiter = new LoginRateLimiter();

    @Override
    public void init() throws ServletException {

        try {

            userService = new UserService();

        } catch (GeneralSecurityException e) {

            throw new ServletException(
                    "Login service could not start.", e);
        }
    }

    @Override
    protected void doGet(
            HttpServletRequest request,
            HttpServletResponse response)
            throws ServletException, IOException {

        response.setHeader("Cache-Control", "no-store");

        HttpSession session = request.getSession();

        if (session.getAttribute("userId") != null) {

            response.sendRedirect(
                    request.getContextPath() + "/dashboard");

            return;
        }

        showForm(request, response, session);
    }

    private void showForm(
            HttpServletRequest request,
            HttpServletResponse response,
            HttpSession session)
            throws ServletException, IOException {

        request.setAttribute(
                "csrfToken",
                SessionForms.tokenFor(session));

        request.getRequestDispatcher(LOGIN_PAGE)
                .forward(request, response);
    }

    @Override
    protected void doPost(
            HttpServletRequest request,
            HttpServletResponse response)
            throws ServletException, IOException {

        request.setCharacterEncoding("UTF-8");

        response.setHeader("Cache-Control", "no-store");

        HttpSession session = request.getSession(false);

        // Validate CSRF token
        if (!SessionForms.matches(
                session,
                request.getParameter("csrfToken"))) {

            response.sendError(
                    HttpServletResponse.SC_FORBIDDEN,
                    "Reopen the login page and try again.");

            return;
        }

        // Prevent repeated login by authenticated users
        if (session.getAttribute("userId") != null) {

            response.sendRedirect(
                    request.getContextPath() + "/dashboard");

            return;
        }

        // Retrieve username
        String username = request.getParameter("username");

        // Check login rate limits
        int retry = limiter.tryAcquire(
                request.getRemoteAddr(),
                username);

        // Temporarily reject excessive requests
        if (retry > 0) {

            // Inform the browser how long to wait
            response.setIntHeader(
                    "Retry-After",
                    retry);

            // Provide the waiting time to error.jsp
            request.setAttribute(
                    "retryAfter",
                    retry);

            // Trigger the custom HTTP 429 error page
            response.sendError(429);

            return;
        }

        // Retrieve password
        String input = request.getParameter("password");

        char[] password = input == null
                ? new char[0]
                : input.toCharArray();

        Optional<User> result;

        try {

            result = userService.loginUser(
                    username,
                    password);

        } catch (SQLException | GeneralSecurityException e) {

            log("Login failed internally. "
                    + e.getClass().getSimpleName());

            response.sendError(
                    HttpServletResponse.SC_INTERNAL_SERVER_ERROR,
                    "Login is temporarily unavailable.");

            return;

        } finally {

            Arrays.fill(password, '\0');
        }

        // Handle invalid credentials
        if (result.isEmpty()) {

            request.setAttribute("loginFailed", true);

            showForm(request, response, session);

            return;
        }

        // Prevent session fixation
        session.invalidate();

        HttpSession signedIn = request.getSession(true);

        signedIn.setAttribute(
                "userId",
                result.get().getUserId());

        // Fifteen-minute inactivity timeout
        signedIn.setMaxInactiveInterval(15 * 60);

        // Record successful authentication
        request.setAttribute(
                "auditLoginId",
                result.get().getUserId());

        request.setAttribute(
                "auditSuccess",
                true);

        response.sendRedirect(
                request.getContextPath() + "/dashboard");
    }
}