package drs.common;

import java.io.Serializable;

/**
 * A response message sent from the multi-threaded server
 * back to the client. Carries a success flag, a message,
 * and an optional data payload.
 */
public class Response implements Serializable
{
    // Class variable (static)

    /** Serial version for object stream compatibility. */
    private static final long serialVersionUID = 1L;

    // Instance variables

    private boolean success;
    private String message;
    private Object data;

    /**
     * Parameterised constructor for creating a Response.
     *
     * @param success whether the request succeeded
     * @param message a human readable result message
     * @param data    optional payload data
     */
    public Response(boolean success, String message,
        Object data)
    {
        this.success = success;
        this.message = message;
        this.data = data;
    } // end constructor

    // --- Accessors (getters) ---

    /**
     * Returns whether the request succeeded.
     *
     * @return true on success
     */
    public boolean isSuccess()
    {
        return this.success;
    } // end method isSuccess

    /**
     * Returns the result message.
     *
     * @return the message string
     */
    public String getMessage()
    {
        return this.message;
    } // end method getMessage

    /**
     * Returns the payload data.
     *
     * @return the data object or null
     */
    public Object getData()
    {
        return this.data;
    } // end method getData

    // --- Mutators (setters) ---

    /**
     * Sets the success flag.
     *
     * @param success the new success value
     */
    public void setSuccess(boolean success)
    {
        this.success = success;
    } // end method setSuccess

    /**
     * Sets the result message.
     *
     * @param message the new message
     */
    public void setMessage(String message)
    {
        this.message = message;
    } // end method setMessage

    /**
     * Sets the payload data.
     *
     * @param data the new data object
     */
    public void setData(Object data)
    {
        this.data = data;
    } // end method setData

    // --- Other methods ---

    /**
     * Returns a formatted string showing the success
     * flag and message.
     *
     * @return formatted response string
     */
    @Override
    public String toString()
    {
        return "Response[success=" + this.success
            + ", message=" + this.message + "]";
    } // end method toString

} // end class Response
