package drs.server;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 * JUnit test class for SecurityUtil. Tests the salted
 * SHA-256 password hashing and the AES encryption and
 * decryption used to protect data at rest.
 */
public class SecurityUtilTest
{
    /**
     * Tests that hashing the same password with the
     * same salt always produces the same hash.
     */
    @Test
    void testHashIsDeterministic()
    {
        String salt = SecurityUtil.generateSalt();

        String hash1 = SecurityUtil.hashPassword(
            "admin123", salt);
        String hash2 = SecurityUtil.hashPassword(
            "admin123", salt);

        assertEquals(hash1, hash2);
    } // end method testHashIsDeterministic

    /**
     * Tests that different salts produce different
     * hashes for the same password.
     */
    @Test
    void testDifferentSaltsDifferentHashes()
    {
        String hash1 = SecurityUtil.hashPassword(
            "admin123", SecurityUtil.generateSalt());
        String hash2 = SecurityUtil.hashPassword(
            "admin123", SecurityUtil.generateSalt());

        assertNotEquals(hash1, hash2);
    } // end method testDifferentSaltsDifferentHashes

    /**
     * Tests that verifyPassword accepts the correct
     * password.
     */
    @Test
    void testVerifyCorrectPassword()
    {
        String salt = SecurityUtil.generateSalt();
        String hash = SecurityUtil.hashPassword(
            "secret", salt);

        assertTrue(SecurityUtil.verifyPassword(
            "secret", salt, hash));
    } // end method testVerifyCorrectPassword

    /**
     * Tests that verifyPassword rejects a wrong
     * password.
     */
    @Test
    void testVerifyWrongPassword()
    {
        String salt = SecurityUtil.generateSalt();
        String hash = SecurityUtil.hashPassword(
            "secret", salt);

        assertFalse(SecurityUtil.verifyPassword(
            "wrong", salt, hash));
    } // end method testVerifyWrongPassword

    /**
     * Tests that the hash is not the plain text
     * password.
     */
    @Test
    void testHashIsNotPlainText()
    {
        String salt = SecurityUtil.generateSalt();
        String hash = SecurityUtil.hashPassword(
            "admin123", salt);

        assertNotEquals("admin123", hash);
    } // end method testHashIsNotPlainText

    /**
     * Tests that decrypting an encrypted value
     * returns the original plain text.
     */
    @Test
    void testEncryptDecryptRoundTrip()
    {
        String original = "555-1001";

        String encrypted
            = SecurityUtil.encrypt(original);
        String decrypted
            = SecurityUtil.decrypt(encrypted);

        assertEquals(original, decrypted);
    } // end method testEncryptDecryptRoundTrip

    /**
     * Tests that the encrypted value differs from
     * the plain text.
     */
    @Test
    void testEncryptedValueIsNotPlainText()
    {
        String encrypted
            = SecurityUtil.encrypt("john@email.com");

        assertNotEquals("john@email.com", encrypted);
    } // end method testEncryptedValueIsNotPlainText

    /**
     * Tests that encrypt and decrypt handle null
     * values without throwing.
     */
    @Test
    void testEncryptDecryptNull()
    {
        assertNull(SecurityUtil.encrypt(null));
        assertNull(SecurityUtil.decrypt(null));
    } // end method testEncryptDecryptNull

} // end class SecurityUtilTest
