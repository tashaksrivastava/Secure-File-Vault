package com.securefilevault.servlet;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;

@WebServlet("/logout")
public class LogoutServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws IOException {

        response.setHeader("Cache-Control", "no-store");
        HttpSession session = request.getSession(false);
        String submittedToken = request.getParameter("csrfToken");
        if (!SessionForms.matches(session, submittedToken)) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN,
                    "Session expired or invalid request. Please reopen the login page.");

            return;
        }
        session.invalidate();
        // Record successful logout
        request.setAttribute("auditSuccess", true);
        response.sendRedirect(request.getContextPath() + "/login");
    }
}
