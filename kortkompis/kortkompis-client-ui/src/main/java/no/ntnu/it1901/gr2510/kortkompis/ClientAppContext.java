package no.ntnu.it1901.gr2510.kortkompis;

import no.ntnu.it1901.gr2510.kortkompis.auth.LoginHandler;
import no.ntnu.it1901.gr2510.kortkompis.repository.UserRepository;
import no.ntnu.it1901.kortkompis.repository.FileUserRepository;

import java.io.IOException;

public final class ClientAppContext {

    /**
     * The instance of the app context.
     */
    private static final ClientAppContext INSTANCE = new ClientAppContext();

    /**
     * The login handler of the app context.
     */
    private final LoginHandler loginHandler;

    /**
     * Constructor for the <code>ClientAppContext</code> class.
     * Sets the <code>LoginHandler</code> of the app.
     * @see LoginHandler
     */
    private ClientAppContext() {
        UserRepository userRepository;
        try {
            userRepository = new FileUserRepository("user_data.json");
        } catch (IOException e) {
            throw new RuntimeException(
                "Unable to instantiate client app context", e);
        }
        this.loginHandler = new LoginHandler(userRepository);
    }

    /**
     * Get function for login handler of the current context.
     * @return the login handler
     */
    public LoginHandler getLoginHandler() {
        return loginHandler;
    }

    /**
     * Get function for the instance of the current app context.
     * @return the instance
     */
    public static ClientAppContext getInstance() {
        return INSTANCE;
    }
}
