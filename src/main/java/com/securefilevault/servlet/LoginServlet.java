package com.securefilevault.servlet;

import com.securefilevault.model.User;
import com.securefilevault.service.UserService;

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

    // Initialize UserService
    @Override
    public void init() throws ServletException {

        try {
            userService = new UserService();

        } catch (GeneralSecurityException e) {

            throw new ServletException(
                    "Login service could not start.", e);
        }
    }

    // Handle GET requests
    @Override
    protected void doGet(HttpServletRequest request,
            HttpServletResponse response)
            throws ServletException, IOException {

        response.setHeader("Cache-Control", "no-store");

        HttpSession session = request.getSession();

        // Check whether the user is already logged in
        if (session.getAttribute("userId") != null) {

            response.sendRedirect(
                    request.getContextPath() + "/dashboard");

            return;
        }

        showForm(request, response, session);
    }

    // Generate CSRF token and display login form
    private void showForm(HttpServletRequest request,
            HttpServletResponse response,
            HttpSession session)
            throws ServletException, IOException {

        request.setAttribute(
                "csrfToken",
                SessionForms.tokenFor(session));

        request.getRequestDispatcher(LOGIN_PAGE)
                .forward(request, response);
    }

    // Handle POST requests
    @Override
    protected void doPost(HttpServletRequest request,
            HttpServletResponse response)
            throws ServletException, IOException {

        request.setCharacterEncoding("UTF-8");

        response.setHeader("Cache-Control", "no-store");

        // Retrieve existing session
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

        // Retrieve user credentials
        String username = request.getParameter("username");

        String input = request.getParameter("password");

        // Convert password into character array
        char[] password = input == null
                ? new char[0]
                : input.toCharArray();

        Optional<User> result;

        // Authenticate user through service layer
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

            // Clear password character array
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

        // Create a new authenticated session
        HttpSession signedIn = request.getSession(true);

        // Store authenticated user ID
        signedIn.setAttribute(
                "userId",
                result.get().getUserId());

        // Set session inactivity timeout to 15 minutes
        signedIn.setMaxInactiveInterval(15 * 60);

        // Record successful authentication
        request.setAttribute(
                "auditLoginId",
                result.get().getUserId());

        request.setAttribute(
                "auditSuccess",
                true);

        // Redirect authenticated user to dashboard
        response.sendRedirect(
                request.getContextPath() + "/dashboard");
    }
}