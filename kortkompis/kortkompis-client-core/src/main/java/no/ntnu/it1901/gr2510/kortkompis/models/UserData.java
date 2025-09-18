package no.ntnu.it1901.gr2510.kortkompis.models;

import java.util.Objects;

public class UserData {
    
    private String username;
    private String password;

    // Empty constructor required by jackson
    public UserData() {}

    public UserData(String username, String password) {
        this.username = username;
        this.password = password;
    }

    public String getPassword() {
        return password;
    }

    public String getUsername() {
        return username;
    }

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        UserData userData = (UserData) o;
        return Objects.equals(username, userData.username) && Objects.equals(password, userData.password);
    }

    @Override
    public int hashCode() {
        return Objects.hash(username, password);
    }
}
