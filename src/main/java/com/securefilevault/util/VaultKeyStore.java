package com.securefilevault.util;

import javax.crypto.*;
import java.io.*;
import java.nio.file.*;
import java.security.*;
import java.util.*;

public final class VaultKeyStore {
    private static final String PREFIX = "cipher-v";
    private final Map<Integer, SecretKey> keys;
    private final int activeVersion;

    private VaultKeyStore(Map<Integer, SecretKey> keys, int activeVersion) {
        this.keys = Map.copyOf(keys);
        this.activeVersion = activeVersion;
    }

    public static VaultKeyStore fromEnvironment()
            throws IOException, GeneralSecurityException {
        Path path = Path.of(required("CIPHERVAULT_KEYSTORE_PATH"));
        int version = parseVersion(required("CIPHERVAULT_ACTIVE_KEY_VERSION"));
        char[] password = required("CIPHERVAULT_KEYSTORE_PASSWORD").toCharArray();
        try {
            return load(path, password, version);
        } finally {
            Arrays.fill(password, '\0');
        }
    }

    public static VaultKeyStore load(Path path, char[] password, int activeVersion)
            throws IOException, GeneralSecurityException {
        if (password == null || password.length == 0 || activeVersion < 1) {
            throw new KeyStoreException("Missing password or invalid active key version.");
        }

        KeyStore store = KeyStore.getInstance("PKCS12");
        try (InputStream input = Files.newInputStream(path)) {
            store.load(input, password);
        }

        Map<Integer, SecretKey> keys = new HashMap<>();
        Enumeration<String> aliases = store.aliases();
        while (aliases.hasMoreElements()) {
            String alias = aliases.nextElement();
            if (!alias.startsWith(PREFIX)) {
                continue;
            }

            int version = parseVersion(alias.substring(PREFIX.length()));
            Key entry = store.getKey(alias, password);
            if (!(entry instanceof SecretKey key)
                    || !"AES".equalsIgnoreCase(key.getAlgorithm())) {
                throw new KeyStoreException("Expected an AES secret key.");
            }
            
            byte[] raw = key.getEncoded();
            if (raw == null) {
                throw new KeyStoreException("Cannot validate this key.");
            }
            try {
                if (raw.length != 32) {
                    throw new KeyStoreException("CipherVault requires 256-bit AES keys.");
                }
            } finally {
                Arrays.fill(raw, (byte) 0);
            }

            if (keys.containsValue(key)) {
                throw new KeyStoreException("Each version needs its own independent key.");
            }
            keys.put(version, key);
        }

        if (!keys.containsKey(activeVersion)) {
            throw new KeyStoreException("Active key version missing from keystore.");
        }
        return new VaultKeyStore(keys, activeVersion);
    }

    public int activeVersion() {
        return activeVersion;
    }

    public SecretKey keyFor(int version) throws KeyStoreException {
        SecretKey key = keys.get(version);
        if (key == null) {
            throw new KeyStoreException("Requested file key version is unavailable.");
        }
        return key;
    }

    private static String required(String name) throws KeyStoreException {
        String value = System.getenv(name);
        if (value == null || value.isBlank()) {
            throw new KeyStoreException("Missing configuration: " + name);
        }
        return value;
    }

    private static int parseVersion(String value) throws KeyStoreException {
        if (!value.matches("[1-9][0-9]{0,9}")) {
            throw new KeyStoreException("Key version must be a positive integer.");
        }
        try {
            return Integer.parseInt(value);
        } catch (NumberFormatException e) {
            throw new KeyStoreException("Key version is out of range.", e);
        }
    }
}
