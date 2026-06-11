package drs.server;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.util.Base64;

import javax.crypto.Cipher;
import javax.crypto.spec.SecretKeySpec;

/**
 * Security helper for the DRS-Enhanced server. Provides
 * SHA-256 password hashing with a random salt, and AES
 * encryption and decryption used to protect personal
 * reporter contact details stored in the database.
 */
public class SecurityUtil
{
    // Class variables (static)

    /** AES key used to protect data at rest. */
    private static final String AES_KEY
        = "DRS2026SecretKey";

    /** Cipher transformation name. */
    private static final String AES_ALGORITHM = "AES";

    /** Hashing algorithm name. */
    private static final String HASH_ALGORITHM
        = "SHA-256";

    /** Length of generated salts in bytes. */
    private static final int SALT_LENGTH = 16;

    /** Random source for salt generation. */
    private static final SecureRandom RANDOM
        = new SecureRandom();

    /**
     * Private constructor to prevent instantiation of
     * this utility class.
     */
    private SecurityUtil()
    {
    } // end constructor

    // --- Class methods (static) ---

    /**
     * Generates a new random Base64 encoded salt.
     *
     * @return the salt string
     */
    public static String generateSalt()
    {
        byte[] salt = new byte[SALT_LENGTH];
        RANDOM.nextBytes(salt);
        return Base64.getEncoder().encodeToString(salt);
    } // end method generateSalt

    /**
     * Hashes a password with the given salt using
     * SHA-256.
     *
     * @param password the plain text password
     * @param salt     the Base64 encoded salt
     * @return the Base64 encoded hash string
     */
    public static String hashPassword(String password,
        String salt)
    {
        try
        {
            MessageDigest digest = MessageDigest
                .getInstance(HASH_ALGORITHM);
            digest.update(salt.getBytes(
                StandardCharsets.UTF_8));

            byte[] hash = digest.digest(
                password.getBytes(
                    StandardCharsets.UTF_8));

            return Base64.getEncoder()
                .encodeToString(hash);
        } // end try
        catch (NoSuchAlgorithmException e)
        {
            throw new IllegalStateException(
                "SHA-256 not available", e);
        } // end catch
    } // end method hashPassword

    /**
     * Verifies a plain text password against a stored
     * hash and salt.
     *
     * @param password   the plain text password
     * @param salt       the stored salt
     * @param storedHash the stored hash
     * @return true if the password matches
     */
    public static boolean verifyPassword(String password,
        String salt, String storedHash)
    {
        if (password == null || salt == null
            || storedHash == null)
        {
            return false;
        } // end if

        return hashPassword(password, salt)
            .equals(storedHash);
    } // end method verifyPassword

    /**
     * Encrypts plain text with AES and returns a
     * Base64 encoded cipher text.
     *
     * @param plainText the text to encrypt
     * @return the Base64 encoded cipher text
     */
    public static String encrypt(String plainText)
    {
        if (plainText == null)
        {
            return null;
        } // end if

        try
        {
            SecretKeySpec key = new SecretKeySpec(
                AES_KEY.getBytes(
                    StandardCharsets.UTF_8),
                AES_ALGORITHM);
            Cipher cipher = Cipher.getInstance(
                AES_ALGORITHM);
            cipher.init(Cipher.ENCRYPT_MODE, key);

            byte[] encrypted = cipher.doFinal(
                plainText.getBytes(
                    StandardCharsets.UTF_8));

            return Base64.getEncoder()
                .encodeToString(encrypted);
        } // end try
        catch (Exception e)
        {
            throw new IllegalStateException(
                "Encryption failed", e);
        } // end catch
    } // end method encrypt

    /**
     * Decrypts a Base64 encoded AES cipher text back
     * to plain text.
     *
     * @param cipherText the Base64 cipher text
     * @return the decrypted plain text
     */
    public static String decrypt(String cipherText)
    {
        if (cipherText == null)
        {
            return null;
        } // end if

        try
        {
            SecretKeySpec key = new SecretKeySpec(
                AES_KEY.getBytes(
                    StandardCharsets.UTF_8),
                AES_ALGORITHM);
            Cipher cipher = Cipher.getInstance(
                AES_ALGORITHM);
            cipher.init(Cipher.DECRYPT_MODE, key);

            byte[] decrypted = cipher.doFinal(
                Base64.getDecoder()
                    .decode(cipherText));

            return new String(decrypted,
                StandardCharsets.UTF_8);
        } // end try
        catch (Exception e)
        {
            throw new IllegalStateException(
                "Decryption failed", e);
        } // end catch
    } // end method decrypt

} // end class SecurityUtil
