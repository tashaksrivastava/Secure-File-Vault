package com.securefilevault.service;

import com.securefilevault.util.*;
import javax.crypto.*;
import javax.crypto.spec.*;
import java.nio.*;
import java.nio.charset.*;
import java.security.*;
import java.util.*;

public final class FileCryptoService {
    public static final int MAX_FILE_BYTES = 5 * 1024 * 1024;
    private static final int IV_BYTES = 12;
    private static final int TAG_BITS = 128;
    private static final int TAG_BYTES = TAG_BITS / Byte.SIZE;
    private static final String TRANSFORMATION = "AES/GCM/NoPadding";
    private static final byte[] FORMAT =
            "CipherVault/file/v1".getBytes(StandardCharsets.US_ASCII);

    private final VaultKeyStore keys;
    private final SecureRandom random = new SecureRandom();

    public FileCryptoService(VaultKeyStore keys) {
        this.keys = Objects.requireNonNull(keys);
    }

    public record FileInfo(long userId, String fileName, String fileType, long fileSize) {
        public FileInfo {
            if (userId < 1 || fileSize < 1 || fileSize > MAX_FILE_BYTES) {
                throw new IllegalArgumentException("Invalid owner or file size.");
            }
            checkText(fileName, 255);
            checkText(fileType, 100);
        }

        private static void checkText(String text, int maxChars) {
            if (text == null || text.isBlank()
                    || text.codePointCount(0, text.length()) > maxChars
                    || !StandardCharsets.UTF_8.newEncoder().canEncode(text)) {
                throw new IllegalArgumentException("Invalid file metadata.");
            }
        }

        @Override
        public String toString() {
            return "FileInfo[redacted]";
        }
    }

    public record EncryptedFile(byte[] encryptedData, byte[] iv, int keyVersion) {
        public EncryptedFile {
            if (encryptedData == null || encryptedData.length <= TAG_BYTES
                    || encryptedData.length > MAX_FILE_BYTES + TAG_BYTES
                    || iv == null || iv.length != IV_BYTES || keyVersion < 1) {
                throw new IllegalArgumentException("Invalid encrypted file.");
            }
            encryptedData = encryptedData.clone();
            iv = iv.clone();
        }

        @Override
        public byte[] encryptedData() {
            return encryptedData.clone();
        }

        @Override
        public byte[] iv() {
            return iv.clone();
        }
    }

    public EncryptedFile encrypt(FileInfo info, byte[] plaintext)
            throws GeneralSecurityException {
        if (plaintext == null || plaintext.length != info.fileSize()) {
            throw new IllegalArgumentException("File size does not match the supplied bytes.");
        }

        int version = keys.activeVersion();
        byte[] iv = new byte[IV_BYTES];
        random.nextBytes(iv);

        Cipher cipher = Cipher.getInstance(TRANSFORMATION);
        cipher.init(Cipher.ENCRYPT_MODE, keys.keyFor(version),
                new GCMParameterSpec(TAG_BITS, iv));
        cipher.updateAAD(associatedData(info, version));
        byte[] ciphertextAndTag = cipher.doFinal(plaintext);
        return new EncryptedFile(ciphertextAndTag, iv, version);
    }

    public byte[] decrypt(FileInfo info, EncryptedFile file)
            throws GeneralSecurityException {
        if (file.encryptedData.length != info.fileSize() + TAG_BYTES) {
            throw new GeneralSecurityException("Unexpected encrypted file size.");
        }

        Cipher cipher = Cipher.getInstance(TRANSFORMATION);
        cipher.init(Cipher.DECRYPT_MODE, keys.keyFor(file.keyVersion()),
                new GCMParameterSpec(TAG_BITS, file.iv()));
        cipher.updateAAD(associatedData(info, file.keyVersion()));

        return cipher.doFinal(file.encryptedData);
    }

    private static byte[] associatedData(FileInfo info, int version) {
        byte[] name = info.fileName().getBytes(StandardCharsets.UTF_8);
        byte[] type = info.fileType().getBytes(StandardCharsets.UTF_8);
        int capacity = FORMAT.length + 3 * Integer.BYTES + 2 * Long.BYTES
                + name.length + type.length;
        return ByteBuffer.allocate(capacity)
                .put(FORMAT)
                .putInt(version)
                .putLong(info.userId())
                .putLong(info.fileSize())
                .putInt(name.length).put(name)
                .putInt(type.length).put(type)
                .array();
    }
}
