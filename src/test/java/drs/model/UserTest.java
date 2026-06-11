package drs.model;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 * JUnit test class for User. Tests constructors,
 * getters, setters, authentication, and toString.
 */
public class UserTest
{ 
    /**
     * Tests that the constructor correctly sets all
     * fields and that getters return them.
     */
    @Test
    void testConstructorAndGetters()
    {
        User user = new User(
            "testuser", "pass123", "Test User",
            "test@drs.gov", UserRole.ADMIN);

        assertEquals("testuser",
            user.getUsername());
        assertEquals("pass123",
            user.getPassword());
        assertEquals("Test User",
            user.getFullName());
        assertEquals("test@drs.gov",
            user.getEmail());
        assertEquals(UserRole.ADMIN,
            user.getRole());
    } // end method testConstructorAndGetters

    /**
     * Tests that setters correctly update field
     * values.
     */
    @Test
    void testSetters()
    {
        User user = new User(
            "u", "p", "Name", "e@e.com",
            UserRole.PUBLIC_USER);

        user.setPassword("newpass");
        user.setEmail("new@email.com");

        assertEquals("newpass",
            user.getPassword());
        assertEquals("new@email.com",
            user.getEmail());
    } // end method testSetters

    /**
     * Tests that authenticate returns true when
     * the correct password is provided.
     */
    @Test
    void testAuthenticateCorrectPassword()
    {
        User user = new User(
            "u", "secret", "N", "e@e.com",
            UserRole.DISPATCHER);

        assertTrue(user.authenticate("secret"));
    } // end method testAuthenticateCorrectPassword

    /**
     * Tests that authenticate returns false when
     * an incorrect password is provided.
     */
    @Test
    void testAuthenticateWrongPassword()
    {
        User user = new User(
            "u", "secret", "N", "e@e.com",
            UserRole.DISPATCHER);

        assertFalse(user.authenticate("wrong"));
    } // end method testAuthenticateWrongPassword

    /**
     * Tests that authenticate returns false when
     * an empty string is provided.
     */
    @Test
    void testAuthenticateEmptyPassword()
    {
        User user = new User(
            "u", "secret", "N", "e@e.com",
            UserRole.DISPATCHER);

        assertFalse(user.authenticate(""));
    } // end method testAuthenticateEmptyPassword

    /**
     * Tests that toString includes the user's
     * full name and role display name.
     */
    @Test
    void testToString()
    {
        User user = new User(
            "u", "p", "Alice Smith", "a@a.com",
            UserRole.COORDINATOR);

        String str = user.toString();

        assertTrue(str.contains("Alice Smith"));
        assertTrue(str.contains(
            "Response Coordinator"));
    } // end method testToString

    /**
     * Tests that UserRole display names return
     * the expected strings.
     */
    @Test
    void testUserRoleDisplayName()
    {
        assertEquals("System Administrator",
            UserRole.ADMIN.getDisplayName());
        assertEquals("Public User",
            UserRole.PUBLIC_USER.getDisplayName());
        assertEquals("Dispatcher",
            UserRole.DISPATCHER.getDisplayName());
    } // end method testUserRoleDisplayName

} // end class UserTest