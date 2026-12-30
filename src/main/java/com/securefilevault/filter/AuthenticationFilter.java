package com.securefilevault.filter;

import jakarta.servlet.*;
import jakarta.servlet.annotation.*;
import jakarta.servlet.http.*;

import java.io.*;

@WebFilter(urlPatterns = {
        "/dashboard",
        "/upload",
        "/download",
        "/delete"
})
public class AuthenticationFilter implements Filter {

    @Override
    public void doFilter(
            ServletRequest request,
            ServletResponse response,
            FilterChain chain)
            throws IOException, ServletException {

        HttpServletRequest req = (HttpServletRequest) request;

        HttpServletResponse res = (HttpServletResponse) response;

        // Prevent browser caching
        res.setHeader(
                "Cache-Control",
                "no-store");

        // Retrieve existing session
        HttpSession session = req.getSession(false);

        // Verify authentication
        if (session == null ||
                !(session.getAttribute("userId") instanceof Long userId) ||
                userId <= 0) {

            res.sendRedirect(
                    req.getContextPath() + "/login");

            return;
        }

        // Allow authenticated requests
        chain.doFilter(request, response);
    }
}