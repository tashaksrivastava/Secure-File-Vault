package com.securefilevault.servlet;

import jakarta.servlet.http.HttpSession;
import java.security.*;
import java.util.*;

final class SessionForms {

    private static final SecureRandom RANDOM =
            new SecureRandom();

    private static final String TOKEN = "formToken";

    private SessionForms() {
    }

    static String tokenFor(HttpSession session) {

        String token =
                (String) session.getAttribute(TOKEN);

        if (token == null) {

            byte[] bytes = new byte[32];

            RANDOM.nextBytes(bytes);

            token = Base64.getUrlEncoder()
                    .withoutPadding()
                    .encodeToString(bytes);

            session.setAttribute(TOKEN, token);
        }

        return token;
    }

    static boolean matches(HttpSession session,
                           String submitted) {

        if (session == null || submitted == null) {
            return false;
        }

        String expected =
                (String) session.getAttribute(TOKEN);

        return expected != null
                && expected.equals(submitted);
    }
}