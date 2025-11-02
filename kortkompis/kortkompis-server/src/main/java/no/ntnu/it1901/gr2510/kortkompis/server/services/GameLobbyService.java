package no.ntnu.it1901.gr2510.kortkompis.server.services;

import io.quarkus.hibernate.reactive.panache.common.WithTransaction;
import io.smallrye.mutiny.Uni;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.ws.rs.BadRequestException;
import no.ntnu.it1901.gr2510.kortkompis.models.GameLobbyState;
import no.ntnu.it1901.gr2510.kortkompis.server.persistence.entities.GameLobbyEntity;
import no.ntnu.it1901.gr2510.kortkompis.server.persistence.entities.UserEntity;
import no.ntnu.it1901.gr2510.kortkompis.server.persistence.repository.GameLobbyRepository;

import java.util.List;

/**
 * Service for managing game lobbies.
 */
@ApplicationScoped
public final class GameLobbyService {
    /**
     * Injected instance of {@link GameLobbyRepository}.
     */
    @Inject
    private GameLobbyRepository gameLobbyRepository;

    /**
     * Maximum number of users allowed in a lobby.
     */
    private static final int MAX_USERS_PER_LOBBY = 4;

    /**
     * Creates a new game lobby owned by the specified user.
     *
     * @param owner the user who will own the new lobby
     * @return a {@link Uni} of the created {@link GameLobbyEntity}
     */
    @WithTransaction
    public Uni<GameLobbyEntity> createLobby(final UserEntity owner) {
        if (owner.getLobby() != null) {
            return Uni
                .createFrom()
                .failure(new BadRequestException(
                    "The user is already in a lobby"));
        }

        var lobby = new GameLobbyEntity();
        lobby.setState(GameLobbyState.INACTIVE);
        lobby.addUser(owner);
        lobby.setOwner(owner);

        return this.gameLobbyRepository.persist(lobby);
    }

    /**
     * Allows a user to join an existing game lobby.
     *
     * @param user    the user who wants to join the lobby
     * @param lobbyId the ID of the lobby to join
     * @return a {@link Uni} of the joined {@link GameLobbyEntity}
     */
    @WithTransaction
    public Uni<GameLobbyEntity> joinLobby(final UserEntity user,
                                          final Long lobbyId) {
        if (user.getLobby() != null) {
            return Uni
                .createFrom()
                .failure(
                    new BadRequestException("The user is already in a lobby"));
        }

        return this.gameLobbyRepository.findById(lobbyId).onItem()
            .ifNull().failWith(() -> new BadRequestException("Lobby not found"))
            .chain(lobby -> {
                if (lobby.getUsers().size() >= MAX_USERS_PER_LOBBY) {
                    return Uni
                        .createFrom()
                        .failure(new BadRequestException("Lobby is full"));
                }

                lobby.addUser(user);
                return gameLobbyRepository.flush().replaceWith(lobby);
            });
    }

    /**
     * Get the current game lobby of a user.
     *
     * @param user the user to get the current lobby of
     * @return a {@link Uni} of the current {@link GameLobbyEntity}
     */
    @WithTransaction
    public Uni<GameLobbyEntity> currentLobby(final UserEntity user) {
        if (user.getLobby() == null) {
            return Uni
                .createFrom()
                .failure(new BadRequestException("The user is not in a lobby"));
        }
        return Uni.createFrom().item(user.getLobby());
    }

    /**
     * Allows a user to leave their current game lobby.
     *
     * @param user the user who wants to leave the lobby
     * @return a {@link Uni} indicating completion
     */
    @WithTransaction
    public Uni<Void> leaveLobby(final UserEntity user) {
        if (user.getLobby() == null) {
            return Uni
                .createFrom()
                .failure(new BadRequestException("The user is not in a lobby"));
        }

        GameLobbyEntity lobby = user.getLobby();
        lobby.removeUser(user);

        if (lobby.getOwner().equals(user)) {
            if (lobby.getUsers().isEmpty()) {
                return lobby.delete();
            }
            lobby.setOwner(lobby.getUsers().get(0));
        }

        return lobby.flush();
    }

    /**
     * Retrieves a list of all game lobbies.
     *
     * @return a {@link Uni} containing a list of {@link GameLobbyEntity}s
     */
    public Uni<List<GameLobbyEntity>> getLobbies() {
        return this.gameLobbyRepository.listAll();
    }
}
