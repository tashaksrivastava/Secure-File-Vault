package com.securefilevault.filter;

import jakarta.servlet.*;
import jakarta.servlet.annotation.*;
import jakarta.servlet.http.*;

import java.io.*;

@WebFilter(urlPatterns = {
        "/dashboard",
        "/upload"
})
public class AuthenticationFilter implements Filter {

    @Override
    public void doFilter(
            ServletRequest request,
            ServletResponse response,
            FilterChain chain) throws IOException, ServletException {

        HttpServletRequest req = (HttpServletRequest) request;

        HttpServletResponse res = (HttpServletResponse) response;

        res.setHeader(
                "Cache-Control",
                "no-store");

        HttpSession session = req.getSession(false);

        if (session == null ||
                !(session.getAttribute("userId") instanceof Long)) {

            res.sendRedirect(
                    req.getContextPath() + "/login");

            return;
        }

        chain.doFilter(request, response);
    }
}