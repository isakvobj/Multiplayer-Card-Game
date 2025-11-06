package no.ntnu.it1901.gr2510.kortkompis;

import org.junit.jupiter.api.Test;

import no.ntnu.it1901.gr2510.kortkompis.models.auth.AuthResponse;
import okhttp3.MediaType;
import okhttp3.ResponseBody;
import retrofit2.Response;
import retrofit2.Call;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.io.IOException;

public class ClientHandlerTest {

    /**
     * Verifies that the ClientHandler constructor successfully initailizes
     * when provided with a valid base URL.
     */
    @Test
    void constructor_whenUrl_successfullyInitiates() {
        // Given
        String url = "http://localhost:8080/";

        // When / Then
        assertDoesNotThrow(() -> new ClientHandler(url));
    }

    /**
     * Verifies that the ClientHandler default constructor initializes
     * without throwing any exceptions.
     */
    @Test
    void constructor_whenEmpty_successfullyInitiates() {
        // Given / When / Then
        assertDoesNotThrow(() -> new ClientHandler());
    }

    /**
     * Ensures that login() throws an ProblemResponseException when
     * the REST API return an error response with a problem detail.
     */
    @Test
    void login_whenProblemResponse_throwsError() throws IOException {
        // Given
        RestService service = mock(RestService.class);
        Call<AuthResponse> call = mock(Call.class);

        ResponseBody body = ResponseBody.create(
            "{\"type\":\"about:blank\",\"status\":400,\"title\":"
            + "\"Bad Request\",\"detail\":\"Invalid username or password\"}",
            MediaType.get("application/json")
        );

        when(call.execute()).thenReturn(Response.error(400, body));
        when(service.login(any())).thenReturn(call);

        ClientHandler handler = new ClientHandler(service);

        // When
        Exception ex = assertThrows(
            ProblemResponseException.class,
            () -> handler.login("alice", "alice123")
        );

        // Then
        assertEquals("Invalid username or password", ex.getMessage());
    }

    /**
     * Ensures that register() throws an ProblemResponseException when
     * the REST API return an error response with a problem detail.
     */
    @Test
    void register_whenProblemResponse_throwsError() throws IOException {
        // Given
        RestService service = mock(RestService.class);
        Call<AuthResponse> call = mock(Call.class);

        ResponseBody body = ResponseBody.create(
            "{\"type\":\"about:blank\",\"status\":400,\"title\":"
            + "\"Bad Request\",\"detail\":\"Invalid username or password\"}",
            MediaType.get("application/json")
        );

        when(call.execute()).thenReturn(Response.error(400, body));
        when(service.register(any())).thenReturn(call);

        ClientHandler handler = new ClientHandler(service);

        // When
        Exception ex = assertThrows(
            ProblemResponseException.class,
            () -> handler.register("alice", "alice123", "alice123")
        );

        // Then
        assertEquals("Invalid username or password", ex.getMessage());
    }

    /**
     * Verifies that a successful login response correctly sets
     * the authentication token in the ClientHandler.
     */
    @Test
    void login_whenSuccessfulResponse_setsToken() throws IOException {
        // Given
        RestService service = mock(RestService.class);
        Call<AuthResponse> call = mock(Call.class);

        String token = "test-token";
        Response<AuthResponse> response = Response.success(
            new AuthResponse(token));

        when(call.execute()).thenReturn(response);
        when(service.login(any())).thenReturn(call);

        ClientHandler handler = new ClientHandler(service);

        // When
        assertDoesNotThrow(() -> handler.login("alice", "alice123"));

        // Then
        assertEquals(token, handler.getToken());
    }

    /**
     * Verifies that a successful register response correctly sets
     * the authentication token in the ClientHandler.
     */
    @Test
    void register_whenSuccessfulResponse_setsToken() throws IOException {
        // Given
        RestService service = mock(RestService.class);
        Call<AuthResponse> call = mock(Call.class);

        String token = "test-token";
        Response<AuthResponse> response = Response.success(
            new AuthResponse(token));

        when(call.execute()).thenReturn(response);
        when(service.register(any())).thenReturn(call);

        ClientHandler handler = new ClientHandler(service);

        // When
        assertDoesNotThrow(
            () -> handler.register("alice", "alice123", "alice123")
        );

        // Then
        assertEquals(token, handler.getToken());
    }
}
