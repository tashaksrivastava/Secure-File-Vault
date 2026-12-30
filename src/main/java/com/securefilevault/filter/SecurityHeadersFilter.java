package com.securefilevault.filter;

import jakarta.servlet.*;
import jakarta.servlet.http.*;

import java.io.IOException;

public final class SecurityHeadersFilter implements Filter {

    // Content Security Policy for application pages
    private static final String PAGE_CSP = String.join("; ",

            "default-src 'none'",

            "script-src 'self'",

            "style-src 'self'",

            "img-src 'self' data:",

            "font-src 'self'",

            "form-action 'self'",

            "base-uri 'none'",

            "frame-ancestors 'none'",

            "object-src 'none'");

    // Separate policy for trusted animated SVG resources
    private static final String ART_CSP = String.join("; ",

            "default-src 'none'",

            "style-src 'unsafe-inline'",

            "base-uri 'none'",

            "form-action 'none'",

            "frame-ancestors 'none'");

    // Enable HSTS only when explicitly configured
    private final boolean hstsEnabled =
            Boolean.parseBoolean(
                    System.getenv("CIPHERVAULT_HSTS"));

    @Override
    public void doFilter(
            ServletRequest request,
            ServletResponse response,
            FilterChain chain)
            throws IOException, ServletException {

        HttpServletRequest req =
                (HttpServletRequest) request;

        HttpServletResponse res =
                (HttpServletResponse) response;

        // Retrieve the requested application path
        String path = req.getServletPath();

        // Identify trusted SVG resources containing embedded CSS
        boolean artwork =
                req.getDispatcherType() == DispatcherType.REQUEST
                && (path.equals("/images/circuits.svg")
                || path.equals("/images/vault-seal-animated.svg"));

        // Content Security Policy
        res.setHeader(
                "Content-Security-Policy",
                artwork ? ART_CSP : PAGE_CSP);

        // Prevent MIME type sniffing
        res.setHeader(
                "X-Content-Type-Options",
                "nosniff");

        // Prevent the application from being framed
        res.setHeader(
                "X-Frame-Options",
                "DENY");

        // Prevent browser referrer information disclosure
        res.setHeader(
                "Referrer-Policy",
                "no-referrer");

        // Restrict unnecessary browser permissions
        res.setHeader(
                "Permissions-Policy",
                "camera=(), microphone=(), geolocation=()");

        // Identify static application resources
        boolean asset =
                path.startsWith("/css/")
                || path.startsWith("/js/")
                || path.startsWith("/Fonts/")
                || path.startsWith("/images/");

        // Prevent sensitive application pages from being cached
        if (!asset ||
                req.getDispatcherType() == DispatcherType.ERROR) {

            res.setHeader(
                    "Cache-Control",
                    "no-store");
        }

        // Enable HSTS only for configured HTTPS deployments
        if (hstsEnabled && req.isSecure()) {

            res.setHeader(
                    "Strict-Transport-Security",
                    "max-age=300");
        }

        // Continue processing the request
        chain.doFilter(request, response);
    }
}