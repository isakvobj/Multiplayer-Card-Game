package no.ntnu.it1901.gr2510.kortkompis.models.auth;

/**
 * Model representing an authentication response.
 */
public final class AuthResponse {
    /**
     * The access token provided upon successful authentication.
     */
    private String accessToken;

    /**
     * Constructs {@link AuthResponse} with null access token.
     * An empty constructor is required by Jackson.
     */
    public AuthResponse() {
    }

    /**
     * Constructs {@link AuthResponse} with the given access token.
     *
     * @param accessToken the access token
     */
    public AuthResponse(final String accessToken) {
        this.accessToken = accessToken;
    }

    /**
     * @return the access token
     */
    public String getAccessToken() {
        return accessToken;
    }
}
