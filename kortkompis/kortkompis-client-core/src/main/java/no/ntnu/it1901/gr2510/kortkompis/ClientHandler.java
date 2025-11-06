package no.ntnu.it1901.gr2510.kortkompis;

import java.io.IOException;
import java.util.concurrent.TimeUnit;

import com.fasterxml.jackson.databind.ObjectMapper;

import no.ntnu.it1901.gr2510.kortkompis.models.ProblemResponse;
import no.ntnu.it1901.gr2510.kortkompis.models.auth.AuthLoginRequest;
import no.ntnu.it1901.gr2510.kortkompis.models.auth.AuthRegisterRequest;
import no.ntnu.it1901.gr2510.kortkompis.models.auth.AuthResponse;
import okhttp3.OkHttpClient;
import retrofit2.Call;
import retrofit2.Response;
import retrofit2.Retrofit;
import retrofit2.converter.jackson.JacksonConverterFactory;


/**
 * ClientHandler communicates with the Kortkompis server's /auth endpoints.
 * It performs login and registration requests
 * and stores the received JWT access token.
 */
public class ClientHandler {

    /**
     * Stores the JWT access token after login or registration.
     */
    private volatile String token;

    /**
     * Stores the username after login or registration.
     */
    private volatile String username;

    /**
     * Stores the lobby ID after joining a lobby.
     */
    private volatile long lobbyId;

    /**
     * Client for performing REST calls to server.
     */
    private final RestService restService;

    /**
     * Number of seconds before timeout.
     */
    private static final int TIMEOUT_SECONDS = 30;

    /**
     * Reusable objectmapper for Jackson.
     */
    private final ObjectMapper objectMapper;

    /**
     * Default constructor that resolves the base URL from.
     *  - System property: kortkompis.api.base
     *  - Environment variable: KORTKOMPIS_API_BASE
     *  - Default: http://localhost:8080/
     */
    public ClientHandler() {
        this(resolveBaseUrl());
    }

    /**
     * Creates a new ClientHandler with an explicit server base URL.
     *
     * @param baseUrlString the base URL of
     * the server (e.g. "http://localhost:8080/")
     */
    public ClientHandler(final String baseUrlString) {
        this(createRestService(baseUrlString));
    }

    /**
     * Creates a new ClientHandler with the give rest service.
     *
     * @param restService rest service to make API calls to
     */
    public ClientHandler(final RestService restService) {
        this.restService = restService;
        this.objectMapper = new ObjectMapper();
    }

    /**
     * Checks system and environment properties.
     * @return baseUrl for server.
     */
    private static String resolveBaseUrl() {
        String systemProperty = System.getProperty("kortkompis.api.base");
        if (systemProperty != null && !systemProperty.trim().isEmpty()) {
            return systemProperty;
        }

        String envVariable = System.getenv("KORTKOMPIS_API_BASE");
        if (envVariable != null && !envVariable.trim().isEmpty()) {
            return envVariable;
        }

        return "http://localhost:8080/";
    }

    /**
     * Creates rest service with given base URL.
     * @param baseUrlString the base URL parameter
     * @return rest service
    */
    private static RestService createRestService(final String baseUrlString) {
        OkHttpClient httpClient = new OkHttpClient.Builder()
                .connectTimeout(TIMEOUT_SECONDS, TimeUnit.SECONDS)
                .readTimeout(TIMEOUT_SECONDS, TimeUnit.SECONDS)
                .writeTimeout(TIMEOUT_SECONDS, TimeUnit.SECONDS)
                .build();

        ObjectMapper retrofitObjecMapper = new ObjectMapper();

        Retrofit retrofit = new Retrofit.Builder()
                .baseUrl(baseUrlString)
                .addConverterFactory(
                    JacksonConverterFactory.create(retrofitObjecMapper))
                .client(httpClient)
                .build();

        return retrofit.create(RestService.class);
    }

    /**
     * Sends a login request to the server.
     *
     * @param username the user's username
     * @param password the user's password
     */
    public void login(final String username, final String password)
        throws IOException, ProblemResponseException {

        AuthLoginRequest request = new AuthLoginRequest(
            username, password);
        Call<AuthResponse> call = restService.login(request);
        Response<AuthResponse> response = call.execute();

        if (response.isSuccessful() && response.body() != null) {
            this.token = response.body().getAccessToken();
            if (this.token == null) {
                throw new IllegalStateException("No token received");
            }
            this.username = username;
        } else {
            String errorBody = response.errorBody().string();
            ProblemResponse problem = objectMapper
                .readValue(errorBody, ProblemResponse.class);
            throw new ProblemResponseException(problem);
        }
    }

    /**
     * Sends a registration request to the server.
     *
     * @param username        the desired username
     * @param password        the password
     * @param confirmPassword the confirmation of the password
     */
    public void register(
        final String username,
        final String password,
        final String confirmPassword
    ) throws IOException, ProblemResponseException {

        AuthRegisterRequest request = new AuthRegisterRequest(
            username, password, confirmPassword);
        Call<AuthResponse> call = restService.register(request);
        Response<AuthResponse> response = call.execute();

        if (response.isSuccessful() && response.body() != null) {
            this.token = response.body().getAccessToken();
            if (this.token == null) {
                throw new IllegalStateException("No token received");
            }
            this.username = username;
        } else {
            String errorBody = response.errorBody().string();
            ProblemResponse problem = objectMapper
                .readValue(errorBody, ProblemResponse.class);
            throw new ProblemResponseException(problem);
        }
    }

    /**
     * Sends a join lobby request to the server.
     *
     * @param lobbyId ID of lobby to join
     */
    public void joinLobby(final long lobbyId) {
        // todo: do request to server

        // if successful
        this.lobbyId = lobbyId;
    }

    /**
     * Returns the stored access token.
     *
     * @return the JWT access token
     */
    public String getToken() {
        return token;
    }

    /**
     * Get username used to login or register.
     *
     * @return the username
     */
    public String getUsername() {
        return username;
    }

    /**
     * Get the ID of the lobby joined.
     *
     * @return the lobby ID
     */
    public long getLobbyId() {
        return lobbyId;
    }

    /**
     * Clears the stored token (logout).
     */
    public void clearToken() {
        this.token = null;
    }
}
