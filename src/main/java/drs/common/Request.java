package drs.common;

import java.io.Serializable;

/**
 * A request message sent from the client to the
 * multi-threaded server. Carries an action name and an
 * optional array of parameters.
 */
public class Request implements Serializable
{
    // Class variable (static)

    /** Serial version for object stream compatibility. */
    private static final long serialVersionUID = 1L;

    // Instance variables

    private String action;
    private Object[] params;

    /**
     * Parameterised constructor for creating a Request.
     *
     * @param action the action name to perform
     * @param params optional parameters for the action
     */
    public Request(String action, Object... params)
    {
        this.action = action;
        this.params = params;
    } // end constructor

    // --- Accessors (getters) ---

    /**
     * Returns the action name.
     *
     * @return the action string
     */
    public String getAction()
    {
        return this.action;
    } // end method getAction

    /**
     * Returns the parameters array.
     *
     * @return the parameters
     */
    public Object[] getParams()
    {
        return this.params;
    } // end method getParams

    /**
     * Returns one parameter by index.
     *
     * @param index the parameter position
     * @return the parameter object or null
     */
    public Object getParam(int index)
    {
        if (this.params == null
            || index >= this.params.length)
        {
            return null;
        } // end if

        return this.params[index];
    } // end method getParam

    // --- Mutators (setters) ---

    /**
     * Sets the action name.
     *
     * @param action the new action name
     */
    public void setAction(String action)
    {
        this.action = action;
    } // end method setAction

    /**
     * Sets the parameters array.
     *
     * @param params the new parameters
     */
    public void setParams(Object[] params)
    {
        this.params = params;
    } // end method setParams

    // --- Other methods ---

    /**
     * Returns a formatted string showing the action and
     * parameter count.
     *
     * @return formatted request string
     */
    @Override
    public String toString()
    {
        int count = (this.params != null)
            ? this.params.length : 0;
        return "Request[action=" + this.action
            + ", params=" + count + "]";
    } // end method toString

} // end class Request
