package com.securefilevault.filter;

import jakarta.servlet.*;
import jakarta.servlet.http.*;

import java.io.IOException;

public final class SecurityHeadersFilter
                implements Filter {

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

        // HTTPS enforcement configuration
        private boolean requireHttps;

        // HTTP Strict Transport Security configuration
        private boolean hstsEnabled;

        // Initialize security filter
        @Override
        public void init(FilterConfig config)
                        throws ServletException {

                ServletContext context = config.getServletContext();

                // Retrieve configuration from session listener
                Object setting = context.getAttribute(
                                "ciphervault.requireHttps");

                // Reject missing or inconsistent configuration
                if (!(setting instanceof Boolean required)
                                || context.getSessionCookieConfig()
                                                .isSecure() != required) {

                        throw new ServletException(
                                        "Invalid HTTPS or session cookie configuration.");
                }

                requireHttps = required;

                // Enable HSTS only for configured production deployments
                hstsEnabled = required
                                && Boolean.parseBoolean(
                                                System.getenv("CIPHERVAULT_HSTS"));
        }

        @Override
        public void doFilter(
                        ServletRequest request,
                        ServletResponse response,
                        FilterChain chain)
                        throws IOException, ServletException {

                HttpServletRequest req = (HttpServletRequest) request;

                HttpServletResponse res = (HttpServletResponse) response;

                // Retrieve requested resource
                String path = req.getServletPath();

                // Identify error page requests
                boolean error = req.getDispatcherType() == DispatcherType.ERROR;

                // Identify trusted SVG resources
                boolean artwork = !error
                                && (path.equals("/images/circuits.svg")
                                                || path.equals(
                                                                "/images/vault-seal-animated.svg"));

                // Content Security Policy
                res.setHeader(
                                "Content-Security-Policy",
                                artwork ? ART_CSP : PAGE_CSP);

                // Prevent MIME type sniffing
                res.setHeader(
                                "X-Content-Type-Options",
                                "nosniff");

                // Prevent clickjacking
                res.setHeader(
                                "X-Frame-Options",
                                "DENY");

                // Prevent referrer information disclosure
                res.setHeader(
                                "Referrer-Policy",
                                "no-referrer");

                // Restrict unnecessary browser permissions
                res.setHeader(
                                "Permissions-Policy",
                                "camera=(), microphone=(), geolocation=()");

                // Reject insecure production requests
                if (requireHttps && !req.isSecure()) {

                        res.setHeader(
                                        "Cache-Control",
                                        "no-store");

                        res.setStatus(
                                        HttpServletResponse.SC_FORBIDDEN);

                        res.setContentType(
                                        "text/plain;charset=UTF-8");

                        res.getWriter().write(
                                        "HTTPS is required.");

                        return;
                }

                // HTTP Strict Transport Security
                if (hstsEnabled && req.isSecure()) {

                        res.setHeader(
                                        "Strict-Transport-Security",
                                        "max-age=300");
                }

                // Identify static application resources
                boolean asset = path.startsWith("/css/")
                                || path.startsWith("/js/")
                                || path.startsWith("/Fonts/")
                                || path.startsWith("/images/");

                // Prevent caching of sensitive pages
                if (!asset || error) {

                        res.setHeader(
                                        "Cache-Control",
                                        "no-store");
                }

                // Continue processing the request
                chain.doFilter(request, response);
        }
}