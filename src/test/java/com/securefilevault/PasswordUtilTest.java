package com.securefilevault;

import com.securefilevault.util.PasswordUtil;

import java.security.GeneralSecurityException;
import java.util.Arrays;

public class PasswordUtilTest {

    public static void main(String[] args)
            throws GeneralSecurityException {

        // Dummy passwords for testing only
        char[] password =
                "CipherVault-Demo-2026!".toCharArray();

        char[] wrongPassword =
                "Incorrect-Demo-2026!".toCharArray();

        try {

            System.out.println(
                    "===== CipherVault Password Tests ====="
            );

            // Generate two password hashes
            String hash1 =
                    PasswordUtil.hashPassword(password);

            String hash2 =
                    PasswordUtil.hashPassword(password);

            // Test 1: Random salt generation
            check(
                    !hash1.equals(hash2),
                    "Same password produces different hashes"
            );

            // Test 2: Correct password
            check(
                    PasswordUtil.verifyPassword(
                            password, hash1
                    ),
                    "Correct password accepted"
            );

            // Test 3: Incorrect password
            check(
                    !PasswordUtil.verifyPassword(
                            wrongPassword, hash1
                    ),
                    "Incorrect password rejected"
            );

            // Test 4: Verify second hash
            check(
                    PasswordUtil.verifyPassword(
                            password, hash2
                    ),
                    "Second hash verified successfully"
            );

            // Test 5: Corrupted password record
            check(
                    !PasswordUtil.verifyPassword(
                            password,
                            "pbkdf2-sha256$600000$%%%$%%%"
                    ),
                    "Corrupted hash rejected"
            );

            // Test 6: Empty password
            check(
                    !PasswordUtil.verifyPassword(
                            new char[0], hash1
                    ),
                    "Empty password rejected"
            );

            // Test 7: Null stored hash
            check(
                    !PasswordUtil.verifyPassword(
                            password, null
                    ),
                    "Null stored hash rejected"
            );

            System.out.println(
                    "====================================="
            );

            System.out.println(
                    "All 7 password tests passed!"
            );

        } finally {

            // Clear temporary password arrays
            Arrays.fill(password, '\0');

            Arrays.fill(wrongPassword, '\0');
        }
    }

    // Helper method to validate test results
    private static void check(
            boolean condition, String testName) {

        if (condition) {

            System.out.println("[PASS] " + testName);

        } else {

            throw new AssertionError(
                    "[FAIL] " + testName
            );
        }
    }
}