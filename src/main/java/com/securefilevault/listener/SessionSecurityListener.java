package com.securefilevault.listener;

import jakarta.servlet.*;
import jakarta.servlet.annotation.WebListener;

@WebListener
public final class SessionSecurityListener
        implements ServletContextListener {

    // Configure session security during application startup
    @Override
    public void contextInitialized(
            ServletContextEvent event) {

        ServletContext context = event.getServletContext();

        // Retrieve application environment
        String env = System.getenv("CIPHERVAULT_ENV");

        // Validate application environment
        boolean production = switch (env == null ? "" : env.strip()) {

            case "local" -> false;

            case "production" -> true;

            default -> throw new IllegalStateException(
                    "CIPHERVAULT_ENV must be local or production.");
        };

        // Configure Secure session cookie
        context.getSessionCookieConfig()
                .setSecure(production);

        // Share HTTPS requirement with security filter
        context.setAttribute(
                "ciphervault.requireHttps",
                production);

        // Record startup configuration
        context.log(
                "CipherVault HTTPS required: "
                        + production);
    }
}