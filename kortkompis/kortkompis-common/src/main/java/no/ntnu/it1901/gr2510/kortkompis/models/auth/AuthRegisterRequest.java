package no.ntnu.it1901.gr2510.kortkompis.models.auth;

public final class AuthRegisterRequest {
    /**
     * The user's username.
     */
    private String username;

    /**
     * The user's password.
     */
    private String password;

    /**
     * The user's password confirmation.
     */
    private String confirmPassword;

    /**
     * Constructs {@link AuthRegisterRequest} with null fields.
     * An empty constructor is required by Jackson.
     */
    public AuthRegisterRequest() {
    }

    /**
     * Constructs {@link AuthRegisterRequest} with the given username and
     * password.
     *
     * @param username        the user's username
     * @param password        the user's password
     * @param confirmPassword the confirmation of the user's password
     */
    public AuthRegisterRequest(final String username, final String password,
                               final String confirmPassword) {
        this.username = username;
        this.password = password;
        this.confirmPassword = confirmPassword;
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

    /**
     * @return the user's password confirmation
     */
    public String getConfirmPassword() {
        return confirmPassword;
    }
}
