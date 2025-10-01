package no.ntnu.it1901.gr2510.kortkompis.auth;

import no.ntnu.it1901.gr2510.kortkompis.models.UserData;
import no.ntnu.it1901.gr2510.kortkompis.repository.UserRepository;

import java.io.IOException;

public record LoginHandler(UserRepository repository) {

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
        if (!user.getPassword().equals(password)) {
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

        UserData user = new UserData(username, password);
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
}
