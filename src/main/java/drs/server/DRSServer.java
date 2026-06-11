package drs.server;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.sql.SQLException;

/**
 * Multi-threaded server for the DRS-Enhanced
 * distributed application. Listens for client
 * connections and starts a dedicated ClientHandler
 * thread for each connected client. All data is stored
 * in the MySQL database through the shared
 * DatabaseManager.
 */
public class DRSServer
{
    // Class variables (static)

    /** TCP port the server listens on. */
    public static final int PORT = 4444;

    // Instance variables

    private DatabaseManager database;
    private ServerSocket serverSocket;
    private boolean running;

    /**
     * Constructs the server and initialises the
     * database connection.
     *
     * @throws SQLException if the database is
     *         unreachable
     */
    public DRSServer() throws SQLException
    {
        this.database = new DatabaseManager();
        this.running = false;
    } // end constructor

    // --- Other methods ---

    /**
     * Starts listening for client connections. Each
     * accepted connection is served by its own
     * ClientHandler thread.
     */
    public void start()
    {
        this.running = true;

        try
        {
            this.serverSocket = new ServerSocket(PORT);
            System.out.println(
                "DRS-Enhanced server started on port "
                    + PORT);

            while (this.running)
            {
                Socket clientSocket
                    = this.serverSocket.accept();
                System.out.println(
                    "Client connected: "
                        + clientSocket
                            .getInetAddress());

                ClientHandler handler
                    = new ClientHandler(clientSocket,
                        this.database);
                new Thread(handler).start();
            } // end while
        } // end try
        catch (IOException e)
        {
            if (this.running)
            {
                System.err.println("Server error: "
                    + e.getMessage());
            } // end if
        } // end catch
        finally
        {
            this.database.close();
        } // end finally
    } // end method start

    /**
     * Stops the server and closes the listening
     * socket.
     */
    public void stop()
    {
        this.running = false;

        try
        {
            if (this.serverSocket != null)
            {
                this.serverSocket.close();
            } // end if
        } // end try
        catch (IOException e)
        {
            System.err.println(
                "Error closing server socket: "
                    + e.getMessage());
        } // end catch
    } // end method stop

    /**
     * Server entry point.
     *
     * @param args command line arguments
     */
    public static void main(String[] args)
    {
        try
        {
            DRSServer server = new DRSServer();
            server.start();
        } // end try
        catch (SQLException e)
        {
            System.err.println(
                "Could not connect to MySQL: "
                    + e.getMessage());
            System.err.println(
                "Check the DB_USER and DB_PASSWORD"
                    + " constants in"
                    + " DatabaseManager.java and make"
                    + " sure the MySQL service is"
                    + " running.");
        } // end catch
    } // end method main

} // end class DRSServer
