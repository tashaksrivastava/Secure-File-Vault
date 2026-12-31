package com.securefilevault.listener;

import com.securefilevault.util.DatabaseConnection;

import com.mysql.cj.jdbc.AbandonedConnectionCleanupThread;

import jakarta.servlet.*;
import jakarta.servlet.annotation.WebListener;

import java.sql.*;
import java.util.*;

@WebListener
public class DatabaseLifecycleListener
        implements ServletContextListener {

    // Application startup

    @Override
    public void contextInitialized(
            ServletContextEvent event) {

        try (
                Connection con = DatabaseConnection.getConnection()) {

            if (!con.isValid(3)) {

                throw new SQLException(
                        "Database connection validation failed.");
            }

            event.getServletContext().log(
                    "CipherVault database startup check passed.");

        } catch (SQLException e) {

            DatabaseConnection.shutdown();

            throw new IllegalStateException(
                    "CipherVault database startup failed.",
                    e);
        }
    }
    // Application shutdown

    @Override
    public void contextDestroyed(
            ServletContextEvent event) {

        ServletContext context = event.getServletContext();

        context.log(
                "CipherVault database cleanup started.");

        // Identify application class loader

        ClassLoader applicationLoader = DatabaseLifecycleListener.class
                .getClassLoader();

        // Step 1 - Close HikariCP connection pool

        try {

            DatabaseConnection.shutdown();

            context.log(
                    "Database pool shutdown completed.");

        } catch (RuntimeException e) {

            context.log(
                    "Database pool shutdown failed: "
                            + e.getClass().getSimpleName());
        }

        // Step 2 - Stop application-owned MySQL cleanup thread

        try {

            if (AbandonedConnectionCleanupThread.class
                    .getClassLoader() == applicationLoader) {

                AbandonedConnectionCleanupThread
                        .checkedShutdown();

                context.log(
                        "MySQL cleanup thread shutdown requested.");
            }

        } catch (RuntimeException e) {

            context.log(
                    "MySQL cleanup thread shutdown failed: "
                            + e.getClass().getSimpleName());
        }

        // Step 3 - Retrieve registered JDBC drivers

        Enumeration<Driver> drivers = DriverManager.getDrivers();

        // Step 4 - Deregister application-owned drivers

        while (drivers.hasMoreElements()) {

            Driver driver = drivers.nextElement();

            if (driver.getClass().getClassLoader() != applicationLoader) {

                continue;
            }

            try {

                DriverManager.deregisterDriver(driver);

                context.log(
                        "Application JDBC driver deregistered.");

            } catch (SQLException | SecurityException e) {

                context.log(
                        "JDBC driver cleanup failed: "
                                + e.getClass().getSimpleName());
            }
        }

        context.log(
                "CipherVault database cleanup finished.");
    }
}