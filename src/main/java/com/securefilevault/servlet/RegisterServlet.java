
package com.securefilevault.servlet;

import com.securefilevault.service.*;
import com.securefilevault.service.UserService.RegistrationResult;

import jakarta.servlet.*;
import jakarta.servlet.annotation.*;
import jakarta.servlet.http.*;

import java.io.*;
import java.security.*;
import java.sql.*;
import java.util.*;

@WebServlet("/register")
public class RegisterServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    private static final String REGISTER_PAGE =
            "/WEB-INF/views/register.jsp";

    private static final SecureRandom RANDOM = new SecureRandom();

    private UserService userService;

    private final LoginRateLimiter registrationLimiter =
            new LoginRateLimiter();

    @Override
    public void init() throws ServletException {
        try {
            userService = new UserService();
        } catch (GeneralSecurityException e) {
            throw new ServletException(
                    "Unable to initialize registration service", e);
        }
    }

    @Override
    protected void doGet(HttpServletRequest request,
                         HttpServletResponse response)
            throws ServletException, IOException {

        response.setHeader("Cache-Control", "no-store");

        HttpSession session = request.getSession();

        String csrfToken =
                (String) session.getAttribute("registerCsrfToken");

        if (csrfToken == null) {
            csrfToken = generateCsrfToken();
            session.setAttribute("registerCsrfToken", csrfToken);
        }

        request.setAttribute("csrfToken", csrfToken);

        if ("1".equals(request.getParameter("submitted"))) {
            request.setAttribute(
                    "message",
                    "Registration request processed. "
                            + "You can now try logging in.");
        }

        request.getRequestDispatcher(REGISTER_PAGE)
                .forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request,
                          HttpServletResponse response)
            throws ServletException, IOException {

        request.setCharacterEncoding("UTF-8");
        response.setHeader("Cache-Control", "no-store");

        HttpSession session = request.getSession(false);
        String submittedToken = request.getParameter("csrfToken");

        if (session == null) {
            response.sendError(
                    HttpServletResponse.SC_FORBIDDEN,
                    "Session expired. Please reopen the registration page.");
            return;
        }

        // CSRF validation
        String expectedToken =
                (String) session.getAttribute("registerCsrfToken");

        if (expectedToken == null
                || !expectedToken.equals(submittedToken)) {

            response.sendError(
                    HttpServletResponse.SC_FORBIDDEN,
                    "Invalid registration request.");
            return;
        }

        // Registration rate limiting
        int retryAfter = registrationLimiter.tryAcquire(
                request.getRemoteAddr(),
                null);

        if (retryAfter > 0) {

            response.setHeader(
                    "Retry-After",
                    Integer.toString(retryAfter));

            response.sendError(
                    429,
                    "Too many registration attempts.");

            return;
        }

        String username = request.getParameter("username");
        String email = request.getParameter("email");
        String passwordInput = request.getParameter("password");

        char[] password = passwordInput == null
                ? new char[0]
                : passwordInput.toCharArray();

        try {

            RegistrationResult result = userService.registerUser(
                    username,
                    email,
                    password);

            // Record registration outcome
            request.setAttribute(
                    "auditSuccess",
                    result == RegistrationResult.CREATED);

            switch (result) {

                case CREATED:
                case DUPLICATE_ACCOUNT:

                    session.removeAttribute("registerCsrfToken");

                    response.sendRedirect(
                            request.getContextPath()
                                    + "/register?submitted=1");

                    return;

                case INVALID_USERNAME:

                    request.setAttribute(
                            "error",
                            "Username must contain 3 to 50 characters. "
                                    + "Only letters, numbers and underscores are allowed.");

                    break;

                case INVALID_EMAIL:

                    request.setAttribute(
                            "error",
                            "Please enter a valid email address.");

                    break;

                case INVALID_PASSWORD:

                    request.setAttribute(
                            "error",
                            "Password must contain 15 to 128 characters.");

                    break;
            }

            request.setAttribute("csrfToken", expectedToken);

            request.getRequestDispatcher(REGISTER_PAGE)
                    .forward(request, response);

        } catch (SQLException e) {

            log("Registration database error. SQL error code "
                    + e.getErrorCode());

            response.sendError(
                    HttpServletResponse.SC_INTERNAL_SERVER_ERROR,
                    "Registration is temporarily unavailable.");

        } catch (GeneralSecurityException e) {

            log("Registration password processing failed.");

            response.sendError(
                    HttpServletResponse.SC_INTERNAL_SERVER_ERROR,
                    "Registration is temporarily unavailable.");

        } finally {

            Arrays.fill(password, '\0');
        }
    }

    private String generateCsrfToken() {

        byte[] randomBytes = new byte[32];

        RANDOM.nextBytes(randomBytes);

        return Base64.getUrlEncoder()
                .withoutPadding()
                .encodeToString(randomBytes);
    }
}