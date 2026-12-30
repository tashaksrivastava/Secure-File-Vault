<%@ page import="com.securefilevault.service.FileUploadService" %>
<%@ page language="java"
         contentType="text/html; charset=UTF-8"
         pageEncoding="UTF-8"
         session="false" %>

<%@ taglib prefix="c" uri="jakarta.tags.core" %>

<c:set var="code"
       value="${requestScope['jakarta.servlet.error.status_code']}" />

<c:set var="base"
       value="${pageContext.servletContext.contextPath}" />

<c:choose>

    <%-- 400 Bad Request --%>

    <c:when test="${code == 400}">

        <c:set var="title"
               value="Invalid request" />

        <c:set var="message"
               value="We couldn't process your request. Please check the information and try again." />

    </c:when>


    <%-- 403 Forbidden --%>

    <c:when test="${code == 403}">

        <c:set var="title"
               value="Access denied" />

        <c:set var="message"
               value="This request could not be authorized. Please reopen the page and try again." />

    </c:when>


    <%-- 404 Not Found --%>

    <c:when test="${code == 404}">

        <c:set var="title"
               value="Nothing here" />

        <c:set var="message"
               value="The page or file you're looking for is unavailable. It may have moved or been removed." />

    </c:when>


    <%-- 405 Method Not Allowed --%>

    <c:when test="${code == 405}">

        <c:set var="title"
               value="Action unavailable" />

        <c:set var="message"
               value="This action cannot be performed using the current request method. Please use the available controls." />

    </c:when>


    <%-- 413 Payload Too Large --%>

    <c:when test="${code == 413}">

        <c:set var="title"
               value="File too large" />

        <c:set var="message"
               value="Your upload exceeds the permitted size. Please select a file of ${FileUploadService.MAX_FILE_SIZE_LABEL} or less." />

    </c:when>


    <%-- 415 Unsupported Media Type --%>

    <c:when test="${code == 415}">

        <c:set var="title"
               value="Unsupported format" />

        <c:set var="message"
               value="We couldn't process this upload format. Please use the upload form in your vault." />

    </c:when>


    <%-- 429 Too Many Requests --%>

    <c:when test="${code == 429}">

        <c:set var="title"
               value="Take a short break" />

        <c:set var="message"
               value="Too many requests were received in a short time. Please wait before trying again." />

    </c:when>


    <%-- 500 Internal Server Error --%>

    <c:when test="${code == 500}">

        <c:set var="title"
               value="Something went wrong" />

        <c:set var="message"
               value="We couldn't complete your request. Please try again in a little while." />

    </c:when>


    <%-- Fallback Error --%>

    <c:otherwise>

        <c:set var="title"
               value="Request unavailable" />

        <c:set var="message"
               value="We couldn't complete this request. Please return home and try again." />

    </c:otherwise>

</c:choose>


<!DOCTYPE html>

<html lang="en">

<head>

    <meta charset="UTF-8">

    <meta name="viewport"
          content="width=device-width, initial-scale=1.0">

    <meta name="robots"
          content="noindex, nofollow">

    <title>
        <c:out value="${title}" /> | CipherVault
    </title>

    <link rel="stylesheet"
          href="${base}/css/error.css?v=1">

    <script src="${base}/js/error-theme.js?v=1"></script>

</head>

<body>

    <main class="error-card">

        <!-- CipherVault Brand -->

        <a href="${base}/"
           class="brand"
           aria-label="CipherVault home">

            <svg viewBox="0 0 40 44"
                 width="36"
                 height="40"
                 fill="none"
                 aria-hidden="true">

                <path d="M20 2L37 9V21C37 31 29 38 20 42C11 38 3 31 3 21V9Z"
                      fill="currentColor"/>

                <path d="M20 7L32 12V21C32 28 27 33 20 37C13 33 8 28 8 21V12Z"
                      stroke="#A7E5D5"
                      stroke-width="1.5"/>

                <circle cx="20"
                        cy="18"
                        r="4"
                        fill="#F7D58B"/>

                <path d="M18 21H22L24 29H16Z"
                      fill="#F7D58B"/>

            </svg>

            <span>Cipher<span class="brand-accent">Vault</span></span>

        </a>


        <!-- Vault Illustration -->

        <div class="error-art" aria-hidden="true">

            <img src="${base}/images/vault-seal.svg"
                 alt="">

        </div>


        <!-- HTTP Status -->

        <div class="status-label">

            <span class="status-line"></span>

            HTTP
            <c:out value="${code}" default="Error" />

            <span class="status-line"></span>

        </div>


        <!-- Error Information -->

        <h1>

            <c:out value="${title}" />

        </h1>

        <p class="error-message">

            <c:out value="${message}" />

        </p>


        <!-- Rate Limit Information -->

        <c:if test="${code == 429 && not empty requestScope.retryAfter}">

            <p class="retry-message">

                Try again in

                <strong>
                    <c:out value="${requestScope.retryAfter}" />
                    seconds.
                </strong>

            </p>

        </c:if>


        <!-- Navigation -->

        <div class="error-actions">

            <c:choose>

                <c:when test="${code == 429}">

                    <a href="${base}/login"
                       class="button primary-button">

                        Return to login

                    </a>

                </c:when>

                <c:otherwise>

                    <a href="${base}/dashboard"
                       class="button primary-button">

                        Open my vault

                        <span aria-hidden="true">→</span>

                    </a>

                </c:otherwise>

            </c:choose>


            <a href="${base}/"
               class="button secondary-button">

                Back to home

            </a>

        </div>


        <!-- Footer -->

        <footer class="error-footer">

            Private by design.

            <em>Yours by choice.</em>

        </footer>

    </main>

</body>

</html>