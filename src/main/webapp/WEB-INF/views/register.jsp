<%@ page language="java"
    contentType="text/html; charset=UTF-8"
    pageEncoding="UTF-8" %>

<!DOCTYPE html>
<html lang="en">

<head>

    <meta charset="UTF-8">

    <meta name="viewport"
          content="width=device-width, initial-scale=1.0">

    <title>Create Account | CipherVault</title>

    <link rel="stylesheet"
      href="${pageContext.request.contextPath}/css/style.css?v=9">

    <link rel="stylesheet"
      href="${pageContext.request.contextPath}/css/register.css?v=1">


</head>

<body>

    <main class="vault-card register-card">

        <div class="lock-icon" aria-hidden="true">
            <span></span>
        </div>

        <h1>Cipher<span>Vault</span></h1>

        <h2>Create Account</h2>

        <p class="register-description">
            Create your personal vault.
        </p>

        <div class="form-alert form-error"
             role="alert">${requestScope.error}</div>

        <div class="form-alert form-success"
             role="status">${requestScope.message}</div>

        <form class="register-form"
              action="${pageContext.request.contextPath}/register"
              method="post">

            <input type="hidden"
                   name="csrfToken"
                   value="${requestScope.csrfToken}">

            <div class="form-group">

                <label for="username">Username</label>

                <input type="text"
                       id="username"
                       name="username"
                       placeholder="Enter your username"
                       minlength="3"
                       maxlength="50"
                       pattern="[A-Za-z0-9_]{3,50}"
                       autocomplete="username"
                       aria-describedby="username-help"
                       required>

                <small id="username-help">
                    3–50 characters. Letters, numbers and
                    underscores only.
                </small>

            </div>

            <div class="form-group">

                <label for="email">Email Address</label>

                <input type="email"
                       id="email"
                       name="email"
                       placeholder="Enter your email address"
                       maxlength="254"
                       autocomplete="email"
                       required>

            </div>

            <div class="form-group">

                <label for="password">Password</label>

                <input type="password"
                       id="password"
                       name="password"
                       placeholder="Create a password"
                       autocomplete="new-password"
                       aria-describedby="password-help"
                       required>

                <small id="password-help">
                    Use 15–128 characters.
                    A long, unique passphrase is recommended.
                </small>

            </div>

            <button type="submit"
                    class="btn create-account-btn">

                Create Account

            </button>

        </form>

        <div class="register-footer">

            <a href="${pageContext.request.contextPath}/">
                ← Back to Home
            </a>

        </div>

    </main>

</body>

</html>