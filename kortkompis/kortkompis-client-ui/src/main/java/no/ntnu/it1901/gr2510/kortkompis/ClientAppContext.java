package no.ntnu.it1901.gr2510.kortkompis;

import edu.umd.cs.findbugs.annotations.SuppressFBWarnings;

public final class ClientAppContext {

    /**
     * The instance of the app context.
     */
    private static final ClientAppContext INSTANCE = new ClientAppContext();

    /**
     * The client handler of the app context.
     */
    private final ClientHandler clientHandler;

    /**
     * Constructor for the <code>ClientAppContext</code> class.
     * Sets the <code>ClientHandler</code> of the app.
     * @see ClientHandler
     */
    private ClientAppContext() {
        this.clientHandler = new ClientHandler();
    }

    /**
     * Get function for client handler of the current context.
     * @return the login handler
     */
    @SuppressFBWarnings({"EI_EXPOSE_REP"})
    public ClientHandler getClientHandler() {
        return this.clientHandler;
    }

    /**
     * Get function for the instance of the current app context.
     * @return the instance
     */
    public static ClientAppContext getInstance() {
        return INSTANCE;
    }
}
