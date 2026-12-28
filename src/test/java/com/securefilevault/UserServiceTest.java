package com.securefilevault;

import com.securefilevault.model.User;
import com.securefilevault.service.UserService;
import com.securefilevault.service.UserService.RegistrationResult;
import com.securefilevault.util.DatabaseConnection;

import java.security.GeneralSecurityException;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.Optional;
import java.util.UUID;

public class UserServiceTest {

    public static void main(String[] args)
            throws SQLException, GeneralSecurityException {

        // Ensure test mode is enabled
        if (!Boolean.getBoolean("ciphervault.test")) {

            throw new IllegalStateException(
                    "Test mode must be enabled."
            );
        }

        // Verify the actual database connection
        try (Connection con =
                     DatabaseConnection.getConnection()) {

            if (!"ciphervault_test".equals(con.getCatalog())) {

                throw new IllegalStateException(
                        "Incorrect database selected."
                );
            }

            System.out.println(
                    "Connected to: " + con.getCatalog()
            );
        }

        // Create UserService object
        UserService userService = new UserService();

        // Generate unique test information
        String uniqueId = UUID.randomUUID()
                .toString()
                .replace("-", "");

        String username = "test_" + uniqueId;

        String email = username + "@example.com";

        String password = UUID.randomUUID().toString();

        System.out.println(
                "===== CipherVault Integration Tests ====="
        );

        // Test 1: Valid registration
        RegistrationResult result1 =
                userService.registerUser(
                        username,
                        email,
                        password.toCharArray()
                );

        check(
                result1 == RegistrationResult.CREATED,
                "Valid registration successful"
        );

        // Test 2: Duplicate username
        RegistrationResult result2 =
                userService.registerUser(
                        username,
                        "other_" + email,
                        password.toCharArray()
                );

        check(
                result2 == RegistrationResult.DUPLICATE_ACCOUNT,
                "Duplicate username rejected"
        );

        // Test 3: Duplicate email
        RegistrationResult result3 =
                userService.registerUser(
                        "other_" + uniqueId,
                        email,
                        password.toCharArray()
                );

        check(
                result3 == RegistrationResult.DUPLICATE_ACCOUNT,
                "Duplicate email rejected"
        );

        // Test 4: Invalid email
        RegistrationResult result4 =
                userService.registerUser(
                        "demo_" + uniqueId,
                        "invalid-email",
                        password.toCharArray()
                );

        check(
                result4 == RegistrationResult.INVALID_EMAIL,
                "Invalid email rejected"
        );

        // Test 5: Short password
        RegistrationResult result5 =
                userService.registerUser(
                        "demo_" + uniqueId,
                        "demo_" + email,
                        "short".toCharArray()
                );

        check(
                result5 == RegistrationResult.INVALID_PASSWORD,
                "Short password rejected"
        );

        // Test 6: Correct login
        Optional<User> loginResult =
                userService.loginUser(
                        username,
                        password.toCharArray()
                );

        check(
                loginResult.isPresent()
                        && loginResult.get().getUsername()
                            .equals(username)
                        && loginResult.get().getEmail()
                            .equals(email)
                        && loginResult.get().getUserId() > 0,
                "Correct login successful"
        );

        // Test 7: Incorrect password
        Optional<User> wrongLogin =
                userService.loginUser(
                        username,
                        "Incorrect-Demo-Password!".toCharArray()
                );

        check(
                wrongLogin.isEmpty(),
                "Incorrect password rejected"
        );

        // Test 8: Unknown username
        Optional<User> unknownLogin =
                userService.loginUser(
                        "unknown_" + uniqueId,
                        password.toCharArray()
                );

        check(
                unknownLogin.isEmpty(),
                "Unknown username rejected"
        );

        System.out.println(
                "========================================"
        );

        System.out.println(
                "All 8 integration tests passed!"
        );
    }

    // Test result verification
    private static void check(
            boolean condition,
            String testName) {

        if (condition) {

            System.out.println("[PASS] " + testName);

        } else {

            throw new AssertionError(
                    "[FAIL] " + testName
            );
        }
    }
}