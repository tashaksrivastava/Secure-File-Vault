<%@ page contentType="text/html; charset=UTF-8"
         pageEncoding="UTF-8" %>

<!DOCTYPE html>
<html lang="en">

<head>

    <meta charset="UTF-8">

    <meta name="viewport"
          content="width=device-width, initial-scale=1">

    <title>My vault | CipherVault</title>

    <script src="${pageContext.request.contextPath}/js/dashboard.js?v=4">
    </script>

    <link rel="stylesheet"
          href="${pageContext.request.contextPath}/css/dashboard.css?v=5">

</head>

<body class="cv-shell">

    <!-- Navigation Bar -->

    <header class="cv-bar">

        <div class="cv-wrap cv-nav">

            <!-- CipherVault Logo -->

            <div class="cv-brand">

                <svg class="cv-logo"
                     viewBox="0 0 36 40"
                     fill="none"
                     aria-hidden="true">

                    <path
                        d="M18 1 34 7v12q0 12-16 20Q2 31 2 19V7Z"
                        fill="currentColor"/>

                    <path
                        d="M18 6 29 10v9q0 8-11 14Q7 27 7 19v-9Z"
                        stroke="#b7d8c7"
                        stroke-width="1.4"/>

                    <path
                        d="M16 19.2a4.4 4.4 0 1 1 4 0l1.4 6.5h-6.8Z"
                        fill="#f9e2a5"/>

                </svg>

                <span>Cipher<b>Vault</b></span>

            </div>

            <!-- Account Controls -->

            <div class="cv-account">

                <!-- Dark and Light Mode -->

                <button type="button"
                        id="theme-toggle"
                        class="cv-theme"
                        hidden
                        aria-label="Dark mode"
                        aria-pressed="false">

                    <svg class="cv-icon cv-moon"
                         viewBox="0 0 24 24"
                         fill="none"
                         stroke="currentColor"
                         stroke-width="1.8"
                         stroke-linejoin="round"
                         aria-hidden="true">

                        <path
                            d="M21 14A9.4 9.4 0 0 1 10 3
                               9.2 9.2 0 1 0 21 14Z"/>

                    </svg>

                    <svg class="cv-icon cv-sun"
                         viewBox="0 0 24 24"
                         fill="none"
                         stroke="currentColor"
                         stroke-width="1.8"
                         stroke-linecap="round"
                         aria-hidden="true">

                        <circle cx="12"
                                cy="12"
                                r="4"/>

                        <path
                            d="M12 2v2m0 16v2
                               M2 12h2m16 0h2
                               M5 5l1.5 1.5m11 11L19 19
                               M5 19l1.5-1.5m11-11L19 5"/>

                    </svg>

                </button>

                <!-- Profile Avatar -->

                <div class="cv-profile">

                    <span class="cv-avatar"
                          aria-hidden="true">
                        ${requestScope.initials}
                    </span>

                    <span class="cv-handle">
                        ${requestScope.usernameHtml}
                    </span>

                </div>

                <!-- Logout Form -->

                <form method="post"
                      action="${pageContext.request.contextPath}/logout">

                    <input type="hidden"
                           name="csrfToken"
                           value="${requestScope.csrfToken}">

                    <button type="submit"
                            class="cv-logout"
                            aria-label="Log out">

                        <svg class="cv-icon"
                             viewBox="0 0 24 24"
                             fill="none"
                             stroke="currentColor"
                             stroke-width="1.8"
                             stroke-linecap="round"
                             stroke-linejoin="round"
                             aria-hidden="true">

                            <path
                                d="M10 4H5a2 2 0 0 0-2 2v12
                                   a2 2 0 0 0 2 2h5
                                   m6-13 5 5-5 5M9 12h12"/>

                        </svg>

                        <span>Log out</span>

                    </button>

                </form>

            </div>

        </div>

    </header>

    <!-- Main Dashboard -->

    <main class="cv-wrap">

        <!-- Personalized Welcome Section -->

        <section class="cv-welcome"
                 aria-labelledby="greeting">

            <div class="cv-copy">

                <p class="cv-kicker">
                    My vault
                </p>

                <h1 id="greeting">

                    <span id="salutation">Welcome back</span>,

                    <span class="cv-name">
                        ${requestScope.usernameHtml}
                    </span>

                </h1>

                <p class="cv-caption">
                    Your personal file space
                </p>

            </div>

            <!-- Animated Vault Seal -->

            <img class="cv-art"
                 id="vault-art"
                 alt=""
                 src="${pageContext.request.contextPath}/images/vault-seal-animated.svg?v=4"
                 data-static="${pageContext.request.contextPath}/images/vault-seal.svg?v=2">

            <!-- Animation Controls -->

            <button type="button"
                    id="motion-toggle"
                    class="cv-motion"
                    hidden
                    aria-label="Pause seal animation"
                    title="Pause seal animation">

                <svg class="cv-icon"
                     viewBox="0 0 20 20"
                     fill="currentColor"
                     aria-hidden="true">

                    <path class="cv-pause"
                          d="M5 4h3v12H5zm7 0h3v12h-3z"/>

                    <path class="cv-play"
                          d="M6 3l11 7-11 7z"/>

                </svg>

            </button>

        </section>

        <!-- File Upload Section -->

        <section aria-labelledby="files-title">

            <h2 id="files-title">
                Files
            </h2>

            <div class="cv-upload-card">

                <!-- Upload Icon -->

                <div class="cv-upload-icon">

                    <svg viewBox="0 0 24 24"
                         width="38"
                         height="38"
                         fill="none"
                         stroke="currentColor"
                         stroke-width="1.7"
                         stroke-linecap="round"
                         stroke-linejoin="round"
                         aria-hidden="true">

                        <path d="M12 16V3"/>

                        <path d="M7 8l5-5 5 5"/>

                        <path d="M4 15v4a2 2 0 0 0 2 2h12a2 2 0 0 0 2-2v-4"/>

                    </svg>

                </div>

                <!-- Upload Heading -->

                <h3>Upload to your vault</h3>

                <p class="cv-upload-description">
                    Your file contents will be encrypted
                    using AES-256-GCM before storage.
                </p>

                <!-- Upload Form -->

                <form class="cv-upload-form"
                      action="${pageContext.request.contextPath}/upload"
                      method="post"
                      enctype="multipart/form-data">

                    <!-- CSRF Protection -->

                    <input type="hidden"
                           name="csrfToken"
                           value="${requestScope.csrfToken}">

                    <!-- File Selection -->

                    <label for="vault-file">
                        Select a file
                    </label>

                    <input type="file"
                           id="vault-file"
                           name="file"
                           class="cv-file-input"
                           accept=".pdf,.png,.jpg,.jpeg,.txt"
                           aria-describedby="upload-help"
                           required>

                    <!-- File Restrictions -->

                    <p id="upload-help"
                       class="cv-upload-help">

                        PDF, PNG, JPG, JPEG or TXT
                        &middot; Maximum 5 MiB

                    </p>

                    <!-- Upload Button -->

                    <button type="submit"
                            class="cv-upload-button">

                        <svg class="cv-icon"
                             viewBox="0 0 24 24"
                             fill="none"
                             stroke="currentColor"
                             stroke-width="1.8"
                             stroke-linecap="round"
                             stroke-linejoin="round"
                             aria-hidden="true">

                            <rect x="5"
                                  y="10"
                                  width="14"
                                  height="11"
                                  rx="2"/>

                            <path d="M8 10V7a4 4 0 0 1 8 0v3"/>

                            <path d="M12 14v3"/>

                        </svg>

                        Encrypt &amp; Upload

                    </button>

                </form>

                <!-- Upload Success or Error Message -->

                <p class="cv-upload-message"
                   role="status">${requestScope.uploadMessage}</p>

            </div>

        </section>

        <!-- Dashboard Footer -->

        <footer class="cv-foot">

            <svg class="cv-icon"
                 viewBox="0 0 24 24"
                 fill="none"
                 stroke="currentColor"
                 stroke-width="1.6"
                 aria-hidden="true">

                <circle cx="12"
                        cy="12"
                        r="9"/>

                <path d="M12 6v6l4 2"/>

            </svg>

            Automatic logout after 15 minutes of inactivity

        </footer>

    </main>

</body>

</html>