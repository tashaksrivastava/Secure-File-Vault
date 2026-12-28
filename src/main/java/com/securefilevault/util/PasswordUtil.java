package com.securefilevault.util;
import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;
import java.util.Arrays;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

public final class PasswordUtil{
    private static final String ALGORITHM = "PBKDF2WithHmacSHA256";
    private static final String SCHEME = "pbkdf2-sha256";
    private static final int SALT_LENGTH = 16;
    private static final int ITERATIONS = 600_000;
    private static final int KEY_LENGTH = 256;
    private static final SecureRandom RANDOM = new SecureRandom();

    private PasswordUtil(){
    }
    
    private static byte[] generateSalt(){
        byte[] salt = new byte[SALT_LENGTH];
        RANDOM.nextBytes(salt);
        return salt;
    }

    private static byte[] deriveHash(char[] password, byte[] salt)
            throws GeneralSecurityException{

        PBEKeySpec spec = new PBEKeySpec(password, salt, ITERATIONS, KEY_LENGTH);

        try{
            SecretKeyFactory factory = SecretKeyFactory.getInstance(ALGORITHM);
            return factory.generateSecret(spec).getEncoded();
        } finally {
            spec.clearPassword();
        }
            }

        public static String hashPassword(char[] password)
            throws GeneralSecurityException{
        
          if(password == null || password.length == 0){
            throw new IllegalArgumentException("Password cannot be empty");
          }
          
          byte[] salt = generateSalt();
          byte[] hash = deriveHash(password, salt);
          
          try{
              String encodedSalt = Base64.getEncoder().encodeToString(salt);
              String encodedHash = Base64.getEncoder().encodeToString(hash);

              return SCHEME + "$"
                        + ITERATIONS + "$"
                        + encodedSalt + "$" 
                        + encodedHash;
          } finally {
                Arrays.fill(hash,(byte) 0);
          }
    }
    public static boolean verifyPassword(char[] password, String storedHash)
           throws GeneralSecurityException{
            
        if(password == null || password.length == 0 || storedHash == null || storedHash.isBlank() || storedHash.length() > 255){
            
            return false;
        }

        String[] parts = storedHash.split("\\$", -1);

        if(parts.length != 4){
            return false;
        }

        if(!SCHEME.equals(parts[0]) || !Integer.toString(ITERATIONS).equals(parts[1])){
            return false;       
        }

        byte[] salt;
        byte[] expectedHash;

        try{
            salt = Base64.getDecoder().decode(parts[2]);
            expectedHash = Base64.getDecoder().decode(parts[3]);
        } catch(IllegalArgumentException e){
            return false;
        }

        if(salt.length != SALT_LENGTH || expectedHash.length != KEY_LENGTH / 8){
            return false;
        }

        byte[] actualHash = deriveHash(password, salt);

        try{
            return MessageDigest.isEqual(expectedHash, actualHash);
        } finally {
            Arrays.fill(actualHash, (byte) 0);
            Arrays.fill(expectedHash, (byte) 0);

        }
        }
    }