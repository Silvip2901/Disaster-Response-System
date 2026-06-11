package drs.model;

import java.io.Serializable;

/**
 * Represents a system user with role-based access
 * credentials. Each user has a unique username,
 * password, personal details, and an assigned role
 * that determines their system permissions.
 */
public class User implements Serializable
{
    // Class variable (static)

    /** Serial version for object stream compatibility. */
    private static final long serialVersionUID = 1L;

    // Instance variables
    private String username;
    private String password;
    private String fullName;
    private String email;
    private UserRole role;

    /**
     * Parameterised constructor for creating a User.
     *
     * @param username the unique login username
     * @param password the login password
     * @param fullName the user's full display name
     * @param email    the user's email address
     * @param role     the user's assigned role
     */
    public User(String username, String password,
        String fullName, String email, UserRole role)
    {
        this.username = username;
        this.password = password;
        this.fullName = fullName;
        this.email = email;
        this.role = role;
    } // end constructor

    // --- Accessors (getters) ---

    /**
     * Returns the username.
     *
     * @return the username string
     */
    public String getUsername()
    {
        return this.username;
    } // end method getUsername

    /**
     * Returns the password.
     *
     * @return the password string
     */
    public String getPassword()
    {
        return this.password;
    } // end method getPassword

    /**
     * Returns the full display name.
     *
     * @return the full name string
     */
    public String getFullName()
    {
        return this.fullName;
    } // end method getFullName

    /**
     * Returns the email address.
     *
     * @return the email string
     */
    public String getEmail()
    {
        return this.email;
    } // end method getEmail

    /**
     * Returns the assigned user role.
     *
     * @return the UserRole enum constant
     */
    public UserRole getRole()
    {
        return this.role;
    } // end method getRole

    // --- Mutators (setters) ---

    /**
     * Sets the username.
     *
     * @param username the new username
     */
    public void setUsername(String username)
    {
        this.username = username;
    } // end method setUsername

    /**
     * Sets the password.
     *
     * @param password the new password
     */
    public void setPassword(String password)
    {
        this.password = password;
    } // end method setPassword

    /**
     * Sets the full display name.
     *
     * @param fullName the new full name
     */
    public void setFullName(String fullName)
    {
        this.fullName = fullName;
    } // end method setFullName

    /**
     * Sets the email address.
     *
     * @param email the new email address
     */
    public void setEmail(String email)
    {
        this.email = email;
    } // end method setEmail

    /**
     * Sets the assigned user role.
     *
     * @param role the new UserRole
     */
    public void setRole(UserRole role)
    {
        this.role = role;
    } // end method setRole

    // --- Other methods ---

    /**
     * Authenticates a user by comparing the provided
     * password with the stored password.
     *
     * @param inputPassword the password to verify
     * @return true if the password matches, false
     *         otherwise
     */
    public boolean authenticate(String inputPassword)
    {
        return this.password.equals(inputPassword);
    } // end method authenticate

    /**
     * Returns a formatted string showing the user's
     * name and role.
     *
     * @return formatted user string
     */
    @Override
    public String toString()
    {
        return this.fullName + " ["
            + this.role.getDisplayName() + "]";
    } // end method toString

} // end class User