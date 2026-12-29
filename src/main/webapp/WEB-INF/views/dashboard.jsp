<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>My vault | CipherVault</title>
    <%-- Apply the saved theme before the stylesheet paints the page. --%>
    <script src="${pageContext.request.contextPath}/js/dashboard.js?v=4"></script>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/dashboard.css?v=4">
</head>
<body class="cv-shell">
    <header class="cv-bar">
        <div class="cv-wrap cv-nav">
            <div class="cv-brand">
                <svg class="cv-logo" viewBox="0 0 36 40" fill="none" aria-hidden="true"><path d="M18 1 34 7v12q0 12-16 20Q2 31 2 19V7Z" fill="currentColor"/><path d="M18 6 29 10v9q0 8-11 14Q7 27 7 19v-9Z" stroke="#b7d8c7" stroke-width="1.4"/><path d="M16 19.2a4.4 4.4 0 1 1 4 0l1.4 6.5h-6.8Z" fill="#f9e2a5"/></svg>
                <span>Cipher<b>Vault</b></span>
            </div>

            <div class="cv-account">
                <button type="button" id="theme-toggle" class="cv-theme" hidden
                        aria-label="Dark mode" aria-pressed="false">
                    <svg class="cv-icon cv-moon" viewBox="0 0 24 24" fill="none"
                         stroke="currentColor" stroke-width="1.8" stroke-linejoin="round"
                         aria-hidden="true">
                        <path d="M21 14A9.4 9.4 0 0 1 10 3 9.2 9.2 0 1 0 21 14Z"/>
                    </svg>
                    <svg class="cv-icon cv-sun" viewBox="0 0 24 24" fill="none"
                         stroke="currentColor" stroke-width="1.8" stroke-linecap="round"
                         aria-hidden="true">
                        <circle cx="12" cy="12" r="4"/>
                        <path d="M12 2v2m0 16v2M2 12h2m16 0h2M5 5l1.5 1.5m11 11L19 19M5 19l1.5-1.5m11-11L19 5"/>
                    </svg>
                </button>

                <div class="cv-profile">
                    <span class="cv-avatar" aria-hidden="true">${requestScope.initials}</span>
                    <span class="cv-handle">${requestScope.usernameHtml}</span>
                </div>

                <form method="post" action="${pageContext.request.contextPath}/logout">
                    <input type="hidden" name="csrfToken" value="${requestScope.csrfToken}">
                    <button type="submit" class="cv-logout" aria-label="Log out">
                        <svg class="cv-icon" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true"><path d="M10 4H5a2 2 0 0 0-2 2v12a2 2 0 0 0 2 2h5m6-13 5 5-5 5M9 12h12"/></svg>
                        <span>Log out</span>
                    </button>
                </form>
            </div>
        </div>
    </header>

    <main class="cv-wrap">
        <section class="cv-welcome" aria-labelledby="greeting">
            <div class="cv-copy">
                <p class="cv-kicker">My vault</p>
                <h1 id="greeting">
                    <span id="salutation">Welcome back</span>,
                    <span class="cv-name">${requestScope.usernameHtml}</span>
                </h1>
                <p class="cv-caption">Your personal file space</p>
            </div>
            <img class="cv-art" id="vault-art" alt=""
                 src="${pageContext.request.contextPath}/images/vault-seal-animated.svg?v=4"
                 data-static="${pageContext.request.contextPath}/images/vault-seal.svg?v=2">
            <button type="button" id="motion-toggle" class="cv-motion" hidden
                    aria-label="Pause seal animation" title="Pause seal animation">
                <svg class="cv-icon" viewBox="0 0 20 20" fill="currentColor" aria-hidden="true">
                    <path class="cv-pause" d="M5 4h3v12H5zm7 0h3v12h-3z"/>
                    <path class="cv-play" d="M6 3l11 7-11 7z"/>
                </svg>
            </button>
        </section>

        <section aria-labelledby="files-title">
            <h2 id="files-title">Files</h2>
            <%-- Replace this empty state when the upload feature is ready. --%>
            <div class="cv-empty">
                <svg viewBox="0 0 110 80" class="cv-empty-art" fill="none" aria-hidden="true"><path d="M13 30a6 6 0 0 1 6-6h23l9 8h38a5 5 0 0 1 5 5v31H13Z" fill="#a5cbbd" stroke="#316d61" stroke-width="1.6"/><g transform="rotate(7 56 32)"><rect x="36" y="11" width="46" height="48" rx="4" stroke="#789d8c" stroke-width="1.5" fill="#fffdf5"/><path stroke="#90b2a3" stroke-width="2" d="M44 20h19m-19 7h29m-29 7h26"/></g><path d="M13 64 20 41q1-3 5-3h69q5 0 4 5l-6 23q-1 4-6 4H18q-6 0-5-6Z" fill="#d9ecdf" stroke="#316d61" stroke-width="1.6"/><path d="M16 3q1 8 8 9-7 1-8 9-1-8-8-9 7-1 8-9Zm80 12q1 6 6 7-5 1-6 7-1-6-6-7 5-1 6-7Z" fill="#bf8a37"/></svg>
                <h3>Your vault is ready</h3>
                <p>File uploads are coming soon.</p>
            </div>
        </section>
        <footer class="cv-foot">
            <svg class="cv-icon" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.6" aria-hidden="true">
                <circle cx="12" cy="12" r="9"/><path d="M12 6v6l4 2"/>
            </svg>
            Automatic logout after 15 minutes of inactivity
        </footer>
    </main>
</body>
</html>
