package com.securefilevault;

import com.securefilevault.service.FileCryptoService;
import com.securefilevault.service.FileCryptoService.*;
import com.securefilevault.util.*;

import javax.crypto.*;
import java.io.*;
import java.nio.file.*;
import java.security.*;
import java.util.*;

public final class FileCryptoServiceTest {
    private static int passed;

    public static void main(String[] args) throws Exception {
        if (args.length == 1 && "--configured".equals(args[0])) {
            // Only a synthetic message. No file or keystore changes.
            VaultKeyStore keys = VaultKeyStore.fromEnvironment();
            roundTrip(new FileCryptoService(keys), new byte[] { 7, 8, 9 });
            System.out.println("PASS: configured keystore, active version "
                    + keys.activeVersion() + ", round trip OK.");
            return;
        }
        if (args.length != 0) {
            throw new IllegalArgumentException("Expected no arguments or --configured.");
        }

        Path path = Files.createTempFile("ciphervault-test-", ".p12");
        byte[] seed = new byte[32];
        new SecureRandom().nextBytes(seed);
        char[] password = Base64.getEncoder().encodeToString(seed).toCharArray();
        Arrays.fill(seed, (byte) 0);
        try {
            writeTestStore(path, password);
            runTests(path, password);
            System.out.println("All " + passed + " checks passed.");
        } finally {
            Arrays.fill(password, '\0');
            Files.deleteIfExists(path);
        }
    }

    private static void writeTestStore(Path path, char[] password) throws Exception {
        KeyStore store = KeyStore.getInstance("PKCS12");
        store.load(null, password);
        KeyGenerator generator = KeyGenerator.getInstance("AES");
        generator.init(256);
        for (int version = 1; version <= 2; version++) {
            store.setKeyEntry("cipher-v" + version, generator.generateKey(), password, null);
        }
        try (OutputStream out = Files.newOutputStream(path)) {
            store.store(out, password);
        }
    }

    private static void runTests(Path path, char[] password) throws Exception {
        FileCryptoService crypto = new FileCryptoService(VaultKeyStore.load(path, password, 1));
        byte[] bytes = { 0, 1, 2, -1, 0, 77 };
        FileInfo info = new FileInfo(7, "notes.bin", "application/octet-stream", bytes.length);
        EncryptedFile file = crypto.encrypt(info, bytes);

        check(file.keyVersion() == 1, "active version used");
        check(file.iv().length == 12, "12-byte IV");
        check(file.encryptedData().length == bytes.length + 16, "16-byte tag included");
        check(Arrays.equals(bytes, crypto.decrypt(info, file)), "binary file round trip");
        check(!Arrays.equals(file.iv(), crypto.encrypt(info, bytes).iv()), "fresh IV on repeat");

        byte[] changed = file.encryptedData();
        changed[0] ^= 1;
        expect(AEADBadTagException.class, "changed ciphertext rejected",
                () -> crypto.decrypt(info, new EncryptedFile(changed, file.iv(), 1)));

        byte[] tag = file.encryptedData();
        tag[tag.length - 1] ^= 1;
        expect(AEADBadTagException.class, "changed tag rejected",
                () -> crypto.decrypt(info, new EncryptedFile(tag, file.iv(), 1)));

        byte[] iv = file.iv();
        iv[0] ^= 1;
        expect(AEADBadTagException.class, "changed IV rejected",
                () -> crypto.decrypt(info, new EncryptedFile(file.encryptedData(), iv, 1)));

        expect(AEADBadTagException.class, "different owner rejected",
                () -> crypto.decrypt(new FileInfo(8, info.fileName(), info.fileType(), bytes.length), file));
        expect(AEADBadTagException.class, "renamed metadata rejected",
                () -> crypto.decrypt(new FileInfo(7, "other.bin", info.fileType(), bytes.length), file));
        expect(AEADBadTagException.class, "changed file type rejected",
                () -> crypto.decrypt(new FileInfo(7, info.fileName(), "text/plain", bytes.length), file));
        expect(AEADBadTagException.class, "wrong key version rejected",
                () -> crypto.decrypt(info, new EncryptedFile(file.encryptedData(), file.iv(), 2)));
        expect(KeyStoreException.class, "unknown file key rejected",
                () -> crypto.decrypt(info, new EncryptedFile(file.encryptedData(), file.iv(), 99)));

        expect(IllegalArgumentException.class, "empty file rejected",
                () -> new FileInfo(7, "a", "text/plain", 0));
        expect(IllegalArgumentException.class, "oversized file rejected",
                () -> new FileInfo(7, "a", "text/plain", FileCryptoService.MAX_FILE_BYTES + 1L));
        expect(IllegalArgumentException.class, "mismatched upload size rejected",
                () -> crypto.encrypt(info, new byte[2]));
        expect(IllegalArgumentException.class, "invalid IV length rejected",
                () -> new EncryptedFile(file.encryptedData(), new byte[11], 1));
        expect(GeneralSecurityException.class, "mismatched stored size rejected",
                () -> crypto.decrypt(new FileInfo(7, info.fileName(), info.fileType(), 8), file));

        roundTrip(crypto, new byte[1]);
        roundTrip(crypto, new byte[FileCryptoService.MAX_FILE_BYTES]);
        expect(KeyStoreException.class, "missing active version rejected",
                () -> VaultKeyStore.load(path, password, 3));
        expect(IOException.class, "wrong store password rejected",
                () -> VaultKeyStore.load(path, new char[] { 'x' }, 1));

        FileCryptoService rotated = new FileCryptoService(VaultKeyStore.load(path, password, 2));
        check(Arrays.equals(bytes, rotated.decrypt(info, file)), "old file readable after rotation");
        EncryptedFile newer = rotated.encrypt(info, bytes);
        check(newer.keyVersion() == 2, "new files use version 2");
        check(Arrays.equals(bytes, rotated.decrypt(info, newer)), "version 2 round trip");
    }

    private static void roundTrip(FileCryptoService crypto, byte[] source)
            throws GeneralSecurityException {
        FileInfo info = new FileInfo(1, "sample.bin", "application/octet-stream", source.length);
        EncryptedFile encrypted = crypto.encrypt(info, source);
        check(Arrays.equals(source, crypto.decrypt(info, encrypted)),
                "round trip, " + source.length + " bytes");
    }

    private static void check(boolean ok, String label) {
        if (!ok) {
            throw new AssertionError(label);
        }
        System.out.println("PASS " + (++passed) + " - " + label);
    }

    @FunctionalInterface
    private interface TestAction {
        void run() throws Exception;
    }

    private static void expect(Class<? extends Exception> expected, String label,
                               TestAction action) throws Exception {
        try {
            action.run();
        } catch (Exception e) {
            if (!expected.isInstance(e)) {
                throw e;
            }
            check(true, label);
            return;
        }
        throw new AssertionError("Expected rejection: " + label);
    }
}