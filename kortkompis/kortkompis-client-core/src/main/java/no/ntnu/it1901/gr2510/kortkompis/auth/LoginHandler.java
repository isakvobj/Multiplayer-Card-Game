package no.ntnu.it1901.gr2510.kortkompis.auth;

import no.ntnu.it1901.gr2510.kortkompis.models.UserData;
import no.ntnu.it1901.gr2510.kortkompis.repository.UserRepository;

import java.io.IOException;

public record LoginHandler(UserRepository repository) {
    public UserData login(String username, String password) {
        UserData user = repository.getUser(username);
        if (user == null) {
            throw new IllegalArgumentException("Invalid username");
        }
        if (!user.getPassword().equals(password)) {
            throw new IllegalArgumentException("Invalid username or password");
        }
        return user;
    }

    public void newUser(String username, String password, String confirmPassword) throws IOException {
        if (!validUsername(username)) {
            throw new IllegalArgumentException("Invalid username. Valid symbols in username: [0-9, a-z, A-Z, _]");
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

    private boolean validUsername(String username) {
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

    private boolean validPassword(String password) {
        if (password.isEmpty()) {
            return false;
        }
        return true;
    }
}
