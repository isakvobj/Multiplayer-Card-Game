package no.ntnu.it1901.gr2510.kortkompis.server.resources;

import io.smallrye.common.annotation.NonBlocking;
import io.smallrye.mutiny.Uni;
import jakarta.annotation.security.RolesAllowed;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.DELETE;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.SecurityContext;
import no.ntnu.it1901.gr2510.kortkompis.models.lobby.GameLobby;
import no.ntnu.it1901.gr2510.kortkompis.models.lobby.MoveRequest;
import no.ntnu.it1901.gr2510.kortkompis.models.lobby.UserGameState;
import no.ntnu.it1901.gr2510.kortkompis.server.persistence.entities.GameLobbyEntity;
import no.ntnu.it1901.gr2510.kortkompis.server.services.AuthService;
import no.ntnu.it1901.gr2510.kortkompis.server.services.GameLobbyService;
import org.eclipse.microprofile.openapi.annotations.media.Content;
import org.eclipse.microprofile.openapi.annotations.media.Schema;
import org.eclipse.microprofile.openapi.annotations.responses.APIResponse;
import org.jboss.resteasy.reactive.ResponseStatus;
import org.jboss.resteasy.reactive.RestResponse.StatusCode;

import java.util.List;

/**
 * Resource class for managing game lobbies.
 */
@Path("/lobbies")
public final class LobbyResource {
    /**
     * Injected instance of {@link AuthService}.
     */
    @Inject
    private AuthService authService;

    /**
     * Injected instance of {@link GameLobbyService}.
     */
    @Inject
    private GameLobbyService gameLobbyService;

    /**
     * Creates a new game lobby for the authenticated user.
     *
     * @param securityContext the security context of the current request,
     *                        containing authentication information of the user
     * @return a {@link Uni} of the created {@link GameLobby}
     */
    @POST
    @ResponseStatus(StatusCode.CREATED)
    @RolesAllowed(AuthService.ROLE_USER)
    @Transactional
    @NonBlocking
    @APIResponse(responseCode = "201", description = "Lobby created",
        content = @Content(mediaType = MediaType.APPLICATION_JSON,
            schema = @Schema(implementation = GameLobby.class)))
    @APIResponse(responseCode = "400",
        description = "User is already in a " + "lobby")
    public Uni<GameLobby> createLobby(
        final @Context SecurityContext securityContext) {
        return this.authService.getUser(securityContext).onItem()
            .transformToUni(user -> this.gameLobbyService.createLobby(user))
            .onItem().transform(GameLobbyEntity::toModel);
    }

    /**
     * Retrieves a list of all game lobbies.
     *
     * @return a {@link Uni} containing a list of {@link GameLobby}s
     */
    @GET
    @RolesAllowed(AuthService.ROLE_USER)
    @NonBlocking
    public Uni<List<GameLobby>> getLobbies() {
        return this.gameLobbyService.getLobbies().onItem().transform(
            entities -> entities.stream().map(GameLobbyEntity::toModel)
                .toList());
    }

    /**
     * Join a game lobby with the specified ID.
     *
     * @param securityContext the security context of the current request,
     *                        containing authentication information of the user
     * @param id              the ID of the lobby to join
     * @return a {@link Uni} of the joined {@link GameLobby}
     */
    @POST
    @Path("/{id}/join")
    @RolesAllowed(AuthService.ROLE_USER)
    @Transactional
    @NonBlocking
    @APIResponse(responseCode = "200", description = "Lobby joined",
        content = @Content(mediaType = MediaType.APPLICATION_JSON,
            schema = @Schema(implementation = GameLobby.class)))
    @APIResponse(responseCode = "400",
        description = "User is unable to join the lobby")
    public Uni<GameLobby> joinLobby(
        final @Context SecurityContext securityContext,
        final @PathParam("id") long id) {
        return this.authService.getUser(securityContext).onItem()
            .transformToUni(user -> this.gameLobbyService.joinLobby(user, id))
            .onItem().transform(GameLobbyEntity::toModel);
    }

    /**
     * Get the current game lobby of the authenticated user.
     *
     * @param securityContext the security context of the current request,
     *                        containing authentication information of the user
     * @return a {@link Uni} of the current {@link GameLobby}
     */
    @GET
    @Path("/current")
    @RolesAllowed(AuthService.ROLE_USER)
    @Transactional
    @NonBlocking
    @APIResponse(responseCode = "200", description = "Lobby received")
    @APIResponse(responseCode = "400", description = "User is not in a lobby")
    public Uni<GameLobby> currentLobby(
        final @Context SecurityContext securityContext) {
        return this.authService
            .getUser(securityContext)
            .onItem().transformToUni(
                user -> this.gameLobbyService.currentLobby(user))
            .onItem().transform(GameLobbyEntity::toModel);
    }

    /**
     * Leaves the current game lobby of the authenticated user.
     *
     * @param securityContext the security context of the current request,
     *                        containing authentication information of the user
     * @return a {@link Uni} representing the completion of the leave operation
     */
    @DELETE
    @Path("/current")
    @RolesAllowed(AuthService.ROLE_USER)
    @Transactional
    @NonBlocking
    @APIResponse(responseCode = "204", description = "Lobby left")
    @APIResponse(responseCode = "400", description = "User is not in a lobby")
    public Uni<Void> leaveLobby(
        final @Context SecurityContext securityContext) {
        return this.authService.getUser(securityContext).onItem()
            .transformToUni(user -> this.gameLobbyService.leaveLobby(user));
    }

    /**
     * Start the game in the lobby of the user.
     * User must be owner of the lobby.
     *
     * @param securityContext the security context of the current request,
     *                        containing authentication information of the user
     * @return a {@link Uni} representing the completion of the start operation
     */
    @POST
    @Path("/current/start")
    @RolesAllowed(AuthService.ROLE_USER)
    @Transactional
    @NonBlocking
    @APIResponse(responseCode = "200", description = "Game started")
    @APIResponse(responseCode = "400",
        description = "Unable to start the game")
    public Uni<Void> startGame(
        final @Context SecurityContext securityContext) {
        return this.authService.getUser(securityContext).onItem()
            .transformToUni(user -> this.gameLobbyService.startGame(user));
    }

    /**
     * Get the current game state in the perspective of the authenticated user.
     *
     * @param securityContext the security context of the current request,
     *                        containing authentication information of the user
     * @return a {@link Uni} of the current {@link UserGameState}
     */
    @GET
    @Path("/current/game")
    @RolesAllowed(AuthService.ROLE_USER)
    @Transactional
    @NonBlocking
    @APIResponse(responseCode = "200", description = "State received")
    @APIResponse(responseCode = "400", description = "Unable to receive state")
    public Uni<UserGameState> getUserGameState(
        final @Context SecurityContext securityContext) {
        return this.authService.getUser(securityContext).onItem()
            .transformToUni(
                user -> this.gameLobbyService.getUserGameState(user));
    }

    /**
     * Play a move in the game of the authenticated user.
     *
     * @param securityContext the security context of the current request,
     *                        containing authentication information of the user
     * @param move the move to play
     * @return a {@link Uni} of the current {@link UserGameState}
     */
    @POST
    @Path("/current/game")
    @RolesAllowed(AuthService.ROLE_USER)
    @Transactional
    @NonBlocking
    @APIResponse(responseCode = "200", description = "State received")
    @APIResponse(responseCode = "400", description = "Unable to receive state")
    public Uni<UserGameState> playMove(
        final @Context SecurityContext securityContext,
        final MoveRequest move) {
        return this.authService.getUser(securityContext).onItem()
            .transformToUni(
                user -> this.gameLobbyService
                    .playMove(user, move)
                    .replaceWith(user))
            .chain(user -> this.gameLobbyService.getUserGameState(user));
    }
}
