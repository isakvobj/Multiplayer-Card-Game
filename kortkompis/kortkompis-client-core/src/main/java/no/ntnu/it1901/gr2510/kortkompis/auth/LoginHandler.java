package no.ntnu.it1901.gr2510.kortkompis.auth;

import java.io.IOException;

import de.mkammerer.argon2.Argon2;
import de.mkammerer.argon2.Argon2Factory;

import no.ntnu.it1901.gr2510.kortkompis.models.UserData;
import no.ntnu.it1901.gr2510.kortkompis.repository.UserRepository;

public class LoginHandler {

    /**
     * Repository containing user data for all users.
     */
    private final UserRepository repository;

    /**
     * Iterations parameter for Argon2.
     */
    private static final int ARGON2_ITERATIONS = 1;

    /**
     * Memory size parameter for Argon2.
     */
    private static final int ARGON2_MEMORY_KIB = 47104;

    /**
     * Parallellism parameter for Argon2.
     */
    private static final int ARGON2_PARALLELLISM = 1;

    /**
     * Reusable instance of Argon2.
     */
    private Argon2 argon2;

    /**
     * Constructs new LoginHandler with the provided user repository.
     * @param repository The user repository implementing the
     * UserRepository interface.
     * @see no.ntnu.it1901.gr2510.kortkompis.repository.UserRepository
     */
    public LoginHandler(final UserRepository repository) {
        this.repository = repository;
        this.argon2 = Argon2Factory.create(Argon2Factory.Argon2Types.ARGON2id);
    }

    /**
     * Checks if login is valid.
     * @param username the given login username
     * @param password the given login password
     * @return the UserData of the user with the given username and password
     * @throws IllegalArgumentException if username or password is invalid
     */
    public UserData login(final String username, final String password) {
        UserData user = repository.getUser(username);
        if (user == null) {
            throw new IllegalArgumentException("Invalid username");
        }
        if (!verifyPassword(user.getPassword(), password)) {
            throw new IllegalArgumentException("Invalid username or password");
        }
        return user;
    }

    /**
     * Creates a new user.
     * @param username the username of the user
     * @param password the password of the user
     * @param confirmPassword password confirmation
     * @throws IOException if an error is occured when writing to the user file
     * @throws IllegalArgumentException if username or password is invalid,
     * or if confirmPassword does not match password
     */
    public void newUser(final String username, final String password,
                        final String confirmPassword) throws IOException {
        if (!validUsername(username)) {
            throw new IllegalArgumentException("Invalid username. Valid "
                + "symbols in username: [0-9, a-z, A-Z, _]");
        }
        if (!validPassword(password)) {
            throw new IllegalArgumentException("Invalid password");
        }
        if (!password.equals(confirmPassword)) {
            throw new IllegalArgumentException("Passwords are not equal");
        }

        String passwordHashed = hashPassword(password);
        UserData user = new UserData(username, passwordHashed);
        this.repository.createUser(user);
    }

    private boolean validUsername(final String username) {
        if (username.isEmpty()) {
            return false;
        }
        for (char c : username.toCharArray()) {
            if (Character.isLetterOrDigit(c)) {
                continue;
            }
            if (c == '_') {
                continue;
            }
            return false;
        }
        return true;
    }

    private boolean validPassword(final String password) {
        if (password.isEmpty()) {
            return false;
        }
        return true;
    }

    private String hashPassword(final String password) {
        return argon2.hash(
            ARGON2_ITERATIONS,
            ARGON2_MEMORY_KIB,
            ARGON2_PARALLELLISM,
            password.toCharArray());
    }

    private boolean verifyPassword(final String hash, final String password) {
        return argon2.verify(hash, password.toCharArray());
    }
}
