<%@ page contentType="text/html; charset=UTF-8"
    pageEncoding="UTF-8" %>

<!DOCTYPE html>
<html lang="en">

<head>
    <meta charset="UTF-8">
    <meta name="viewport"
          content="width=device-width, initial-scale=1.0">

    <title>CipherVault | Secure File Vault</title>

    <link rel="stylesheet"
          href="${pageContext.request.contextPath}/css/style.css?v=9">
</head>

<body>

    <main class="vault-card">

        <div class="lock-icon" aria-hidden="true">
            <span></span>
        </div>

        <h1>Cipher<span>Vault</span></h1>

        <p class="tagline">
    Your files. Your privacy.<br>
    <span class="highlight">Our responsibility.</span>

        </p>

        <p class="description">
            Securely store and manage your personal files
            at one private space.
        </p>

        <div class="actions">

            <a href="${pageContext.request.contextPath}/login"
               class="btn btn-login">
                Login
            </a>

            <a href="${pageContext.request.contextPath}/register"
               class="btn btn-register">
                Register
            </a>

        </div>

    </main>

</body>
</html>