package no.ntnu.it1901.gr2510.kortkompis;

import java.io.File;
import java.io.IOException;
import java.util.Map;

public class LoginHandler {

    private final UserPersistence userPersistence;
    private final Map<String, UserData> users;

    public LoginHandler() throws IOException {
        this("user_data.json");
    }

    public LoginHandler(String filename) throws IOException {
        userPersistence = new UserPersistence(filename);
        users = userPersistence.loadUserData();
    }

    public LoginHandler(File dataFile) throws IOException {
        userPersistence = new UserPersistence(dataFile);
        users = userPersistence.loadUserData();
    }
    
    public UserData login(String username, String password) {
        UserData user = users.get(username);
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
        if (users.containsKey(username)) {
            throw new IllegalArgumentException("Username already used");
        }
        if (!validPassword(password)) {
            throw new IllegalArgumentException("Invalid password");
        }
        if (!password.equals(confirmPassword)) {
            throw new IllegalArgumentException("Passwords are not equal");
        }

        UserData user = new UserData(username, password);
        users.put(user.getUsername(), user);
        userPersistence.saveUserData(users);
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
