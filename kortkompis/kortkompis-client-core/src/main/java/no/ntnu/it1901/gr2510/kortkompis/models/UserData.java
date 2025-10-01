package no.ntnu.it1901.gr2510.kortkompis.models;

import java.util.Objects;

public final class UserData {
    /**
     * The user's username.
     */
    private String username;

    /**
     * The user's password.
     */
    private String password;

    /**
     * Constructs UserData with empty username and password.
     * An empty constructor is required by Jacskon.
     */
    public UserData() {
    }

    /**
     * Constructs UserData with the given username and password.
     * @param username the user's username
     * @param password the user's data
     */
    public UserData(final String username, final String password) {
        this.username = username;
        this.password = password;
    }

    /**
     * Get function for the user's password.
     * @return the user's password
     */
    public String getPassword() {
        return password;
    }

    /**
     * Get function for the user's username.
     * @return the user's username
     */
    public String getUsername() {
        return username;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == null || getClass() != o.getClass()) {
            return false;
        }
        UserData userData = (UserData) o;
        return Objects.equals(username, userData.username)
            && Objects.equals(password, userData.password);
    }

    @Override
    public int hashCode() {
        return Objects.hash(username, password);
    }
}
