package no.ntnu.it1901.gr2510.kortkompis.server.resources;

import io.smallrye.mutiny.Uni;
import jakarta.inject.Inject;
import jakarta.ws.rs.BadRequestException;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.core.MediaType;
import no.ntnu.it1901.gr2510.kortkompis.models.ProblemResponse;
import no.ntnu.it1901.gr2510.kortkompis.models.auth.AuthLoginRequest;
import no.ntnu.it1901.gr2510.kortkompis.models.auth.AuthRegisterRequest;
import no.ntnu.it1901.gr2510.kortkompis.models.auth.AuthResponse;
import no.ntnu.it1901.gr2510.kortkompis.server.services.AuthService;
import no.ntnu.it1901.gr2510.kortkompis.server.services.TokenService;

import org.eclipse.microprofile.openapi.annotations.media.Content;
import org.eclipse.microprofile.openapi.annotations.media.Schema;
import org.eclipse.microprofile.openapi.annotations.responses.APIResponse;
import org.jboss.resteasy.reactive.ResponseStatus;
import org.jboss.resteasy.reactive.RestResponse;

/**
 * Resource controller for authentication-related endpoints.
 */
@Path("/auth")
public final class AuthResource {
    /**
     * Injected instance of {@link AuthService}.
     */
    @Inject
    private AuthService authService;

    /**
     * Injected instance of {@link TokenService}.
     */
    @Inject
    private TokenService tokenService;

    /**
     * Handles user login requests.
     *
     * @param request the login request containing username and password
     * @return a {@link Uni} emitting {@link AuthResponse} with access token if
     * the login is successful.
     */
    @POST
    @Path("/login")
    @APIResponse(responseCode = "200", description = "Login successful",
        content = @Content(mediaType = MediaType.APPLICATION_JSON,
            schema = @Schema(implementation = AuthResponse.class)))
    @APIResponse(responseCode = "400", description = "Login failed",
        content = @Content(mediaType = ProblemResponse.MEDIA_TYPE,
            schema = @Schema(implementation = ProblemResponse.class)))
    public Uni<AuthResponse> login(final AuthLoginRequest request) {
        return this.authService.login(
                request.getUsername(),
                request.getPassword()
            )
            .onFailure().transform(ignored -> new BadRequestException(
                "Invalid username or password"))
            .map(user -> {
                var accessToken = tokenService.issueAccessToken(user);
                return new AuthResponse(accessToken);
            });
    }


    /**
     * Handles user register requests.
     *
     * @param request the register request containing username and password
     * @return a {@link Uni} emitting {@link AuthResponse} with access token if
     * the registration is successful.
     */
    @POST
    @Path("/register")
    @ResponseStatus(RestResponse.StatusCode.CREATED)
    @APIResponse(responseCode = "201", description = "Registration successful",
        content = @Content(mediaType = MediaType.APPLICATION_JSON,
            schema = @Schema(implementation = AuthResponse.class)))
    @APIResponse(responseCode = "400", description = "Registration failed",
        content = @Content(mediaType = ProblemResponse.MEDIA_TYPE,
            schema = @Schema(implementation = ProblemResponse.class)))
    @APIResponse(responseCode = "409", description = "Registration failed",
        content = @Content(mediaType = ProblemResponse.MEDIA_TYPE,
            schema = @Schema(implementation = ProblemResponse.class)))
    public Uni<AuthResponse> register(final AuthRegisterRequest request) {
        return this.authService.newUser(
                request.getUsername(),
                request.getPassword(),
                request.getConfirmPassword()
            )
            .map(user -> {
                var accessToken = tokenService.issueAccessToken(user);
                return new AuthResponse(accessToken);
            });
    }
}
