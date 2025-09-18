package no.ntnu.it1901.gr2510.kortkompis;

import no.ntnu.it1901.gr2510.kortkompis.auth.LoginHandler;
import no.ntnu.it1901.gr2510.kortkompis.repository.UserRepository;
import no.ntnu.it1901.kortkompis.repository.FileUserRepository;

import java.io.IOException;

public class ClientAppContext {
    private static final ClientAppContext instance = new ClientAppContext();

    private final LoginHandler loginHandler;

    private ClientAppContext() {
        UserRepository userRepository;
        try {
            userRepository = new FileUserRepository("user_data.json");
        } catch (IOException e) {
            throw new RuntimeException("Unable to instantiate client app context", e);
        }
        this.loginHandler = new LoginHandler(userRepository);
    }

    public LoginHandler getLoginHandler() {
        return loginHandler;
    }

    public static ClientAppContext getInstance() {
        return instance;
    }
}
