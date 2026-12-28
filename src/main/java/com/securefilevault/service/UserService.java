package com.securefilevault.service;

import com.securefilevault.dao.UserDAO;
import com.securefilevault.model.User;
import com.securefilevault.util.PasswordUtil;
import java.security.*;
import java.sql.*;
import java.util.*;

public final class UserService {
    private final UserDAO userDAO;
    private final String dummyHash;

    public enum RegistrationResult {
        CREATED,
        INVALID_USERNAME,
        INVALID_EMAIL,
        INVALID_PASSWORD,
        DUPLICATE_ACCOUNT
    }

    public UserService()
            throws GeneralSecurityException {
        this.userDAO = new UserDAO();
        this.dummyHash = PasswordUtil.hashPassword(new char[16]);
    }

    private boolean isValidUsername(String username) {
        return username != null && username.matches("[a-zA-Z0-9_]{3,50}");
    }

    private boolean isValidEmail(String email) {
        return email != null && email.length() <= 254 && email.matches("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$");
    }

    private boolean isValidPassword(char[] password) {
        if (password == null) {
            return false;
        }
        int length = Character.codePointCount(password, 0, password.length);

        return length >= 15 && length <= 128;
    }

    public RegistrationResult registerUser(String username, String email, char[] password)
            throws SQLException, GeneralSecurityException {

        try {
            if (username != null) {
                username = username.strip();
            }
            if (email != null) {
                email = email.strip();
            }
            if (!isValidUsername(username)) {
                return RegistrationResult.INVALID_USERNAME;
            }
            if (!isValidEmail(email)) {
                return RegistrationResult.INVALID_EMAIL;
            }
            if (!isValidPassword(password)) {
                return RegistrationResult.INVALID_PASSWORD;
            }

            User user = new User();

            user.setUsername(username);
            user.setEmail(email);

            String passwordHash = PasswordUtil.hashPassword(password);

            boolean saved = userDAO.saveUser(user, passwordHash);

            if (saved) {
                return RegistrationResult.CREATED;
            }

            throw new SQLException("Registration did not insert a new user.");
        }

        catch (SQLException e) {
            if (e.getErrorCode() == 1062) {
                return RegistrationResult.DUPLICATE_ACCOUNT;
            }
            throw e;
        } finally {

            if (password != null) {
                Arrays.fill(password, '\0');
            }
        }
    }

    public Optional<User> loginUser(String username, char[] password)
            throws SQLException, GeneralSecurityException {

        try {
            if (username != null) {
                username = username.strip();
            }

            if (!isValidUsername(username) || password == null || password.length == 0
                    || Character.codePointCount(password, 0, password.length) > 128) {
                return Optional.empty();
            }

            Optional<UserDAO.LoginData> loginData = userDAO.findForLogin(username);

            if (loginData.isEmpty()) {
                PasswordUtil.verifyPassword(password, dummyHash);
                return Optional.empty();
            }

            UserDAO.LoginData data = loginData.get();
            boolean passwordMatches = PasswordUtil.verifyPassword(password, data.passwordHash());

            if (passwordMatches) {
                return Optional.of(data.user());
            }
            return Optional.empty();
        } finally {
            if (password != null) {
                Arrays.fill(password, '\0');
            }
        }
    }
}