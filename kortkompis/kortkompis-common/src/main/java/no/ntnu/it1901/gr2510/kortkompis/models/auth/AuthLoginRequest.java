package no.ntnu.it1901.gr2510.kortkompis.models.auth;

/**
 * Model representing a login request.
 */
public final class AuthLoginRequest {
    /**
     * The user's username.
     */
    private String username;

    /**
     * The user's password.
     */
    private String password;

    /**
     * Constructs {@link AuthLoginRequest} with null fields.
     * An empty constructor is required by Jackson.
     */
    public AuthLoginRequest() {
    }

    /**
     * Constructs {@link AuthLoginRequest} with the given username and
     * password.
     *
     * @param username the user's username
     * @param password the user's password
     */
    public AuthLoginRequest(final String username, final String password) {
        this.username = username;
        this.password = password;
    }

    /**
     * @return the user's username
     */
    public String getUsername() {
        return username;
    }

    /**
     * @return the user's password
     */
    public String getPassword() {
        return password;
    }
}
