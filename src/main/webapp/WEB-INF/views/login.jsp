<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>

    <!DOCTYPE html>
    <html lang="en">

    <head>

        <meta charset="UTF-8">

        <meta name="viewport" content="width=device-width, initial-scale=1.0">

        <title>Login | CipherVault</title>

        <!-- Common Stylesheet -->

        <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css?v=9">

        <!-- Shared Authentication Stylesheet -->

        <link rel="stylesheet" href="${pageContext.request.contextPath}/css/register.css?v=1">

        <!-- Login Stylesheet -->

        <link rel="stylesheet" href="${pageContext.request.contextPath}/css/login.css?v=1">

    </head>

    <body>

        <main class="vault-card register-card login-card">

            <!-- CipherVault Logo -->

            <div class="lock-icon" aria-hidden="true">
                <span></span>
            </div>

            <h1>Cipher<span>Vault</span></h1>

            <!-- Login Heading -->

            <h2>Welcome Back</h2>

            <p class="register-description">
                Log in to access your personal vault.
            </p>

            <!-- Authentication Error Message -->

            <div class="form-alert form-error" role="alert">${not empty requestScope.retryAfter
                ? 'Too many login attempts. Please try again later.'
                : (requestScope.loginFailed
                ? 'Invalid username or password.' : '')}</div>

            <!-- Login Form -->

            <form class="register-form login-form" action="${pageContext.request.contextPath}/login" method="post">

                <!-- CSRF Protection -->

                <input type="hidden" name="csrfToken" value="${requestScope.csrfToken}">

                <!-- Username -->

                <div class="form-group">

                    <label for="username">
                        Username
                    </label>

                    <input type="text" id="username" name="username" placeholder="Enter your username" maxlength="50"
                        autocomplete="username" required>

                </div>

                <!-- Password -->

                <div class="form-group">

                    <label for="password">
                        Password
                    </label>

                    <input type="password" id="password" name="password" placeholder="Enter your password"
                        autocomplete="current-password" required>

                </div>

                <!-- Login Button -->

                <button type="submit" class="btn create-account-btn login-button">

                    Login

                </button>

                <!-- Divider -->

                <div class="login-divider">
                    <span>OR</span>
                </div>

                <!-- Registration Link -->

                <p class="login-register-link">

                    Don't have an account?

                    <a href="${pageContext.request.contextPath}/register">
                        Create Account
                    </a>

                </p>

            </form>

            <!-- Back to Homepage -->

            <div class="register-footer">

                <a href="${pageContext.request.contextPath}/">
                    ← Back to Home
                </a>

            </div>

        </main>

    </body>

    </html>