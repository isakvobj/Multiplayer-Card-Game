package no.ntnu.it1901.gr2510.kortkompis.server.services;

import io.quarkus.hibernate.reactive.panache.common.WithTransaction;
import io.smallrye.mutiny.Uni;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.ws.rs.BadRequestException;
import no.ntnu.it1901.gr2510.kortkompis.game.Game;
import no.ntnu.it1901.gr2510.kortkompis.models.lobby.GameLobbyState;
import no.ntnu.it1901.gr2510.kortkompis.models.lobby.MoveRequest;
import no.ntnu.it1901.gr2510.kortkompis.models.lobby.MoveType;
import no.ntnu.it1901.gr2510.kortkompis.models.lobby.UserGameState;
import no.ntnu.it1901.gr2510.kortkompis.server.persistence.entities.GameLobbyEntity;
import no.ntnu.it1901.gr2510.kortkompis.server.persistence.entities.UserEntity;
import no.ntnu.it1901.gr2510.kortkompis.server.persistence.repository.GameLobbyRepository;

import java.util.List;
import java.util.stream.Collectors;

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
        lobby.setState(GameLobbyState.NOT_STARTED);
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
        GameLobbyEntity lobby = user.getLobby();
        if (lobby == null) {
            return Uni
                .createFrom()
                .failure(new BadRequestException("The user is not in a lobby"));
        }
        if (lobby.getState().equals(GameLobbyState.ACTIVE)) {
            return Uni
                .createFrom()
                .failure(new BadRequestException("The game is active"));
        }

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

    /**
     * Start the game in the lobby.
     *
     * @param owner owner of the lobby.
     * @return a {@link Uni} indicating completion
     */
    public Uni<Void> startGame(final UserEntity owner) {
        GameLobbyEntity lobby = owner.getLobby();
        if (lobby == null) {
            return Uni
                .createFrom()
                .failure(new BadRequestException("The user is not in a lobby"));
        }
        if (!lobby.getOwner().equals(owner)) {
            return Uni
                .createFrom()
                .failure(new BadRequestException("The user is not the owner"));
        }
        if (!lobby.getState().equals(GameLobbyState.NOT_STARTED)) {
            return Uni
                .createFrom()
                .failure(
                    new BadRequestException("The game has started"));
        }

        Game game = new Game(
            lobby.getUsers().stream()
                .map(user -> user.id).collect(Collectors.toList()),
            true
        );
        lobby.setGame(game);
        lobby.setState(GameLobbyState.ACTIVE);

        return lobby.flush();
    }

    /**
     * Get the state of the game from the perspective of the provided user.
     *
     * @param user the user to show the perspective from
     * @return a {@link Uni} containing a {@link UserGameState}
     */
    public Uni<UserGameState> getUserGameState(final UserEntity user) {
        GameLobbyEntity lobby = user.getLobby();
        if (lobby == null) {
            return Uni
                .createFrom()
                .failure(new BadRequestException("The user is not in a lobby"));
        }
        if (lobby.getState().equals(GameLobbyState.NOT_STARTED)) {
            return Uni
                .createFrom()
                .failure(new BadRequestException("The game has not started"));
        }

        UserGameState state = lobby.getGame().getUserGameState(user.id);
        return Uni.createFrom().item(state);
    }

    /**
     * Play a move from the given user.
     *
     * @param user the user to play from
     * @param move the move to play
     * @return a {@link Uni} indicating completion
     */
    public Uni<Void> playMove(final UserEntity user, final MoveRequest move) {
        GameLobbyEntity lobby = user.getLobby();
        if (lobby == null) {
            return Uni
                .createFrom()
                .failure(new BadRequestException("The user is not in a lobby"));
        }
        if (!lobby.getState().equals(GameLobbyState.ACTIVE)) {
            return Uni
                .createFrom()
                .failure(new BadRequestException("The game is not active"));
        }

        Game game = lobby.getGame();
        try {
            switch (move.moveType()) {
                case MoveType.HAND:
                    if (move.cards() == null) {
                        throw new IllegalArgumentException("Card list is null");
                    }
                    game.playCardFromHand(user.id, move.cards());
                    break;
                case MoveType.TABLE_FACE_UP:
                    if (move.cards() == null) {
                        throw new IllegalArgumentException("Card list is null");
                    }
                    game.playCardFromFaceUp(user.id, move.cards());
                    break;
                case MoveType.TABLE_FACE_DOWN:
                    game.playCardFromFaceDown(user.id, move.cardIndex());
                    break;
                case MoveType.DRAW_PLAY_PILE:
                    game.drawPlayPile(user.id);
                    break;
                default:
                    throw new IllegalArgumentException("Invalid move type");
            }
        } catch (IllegalArgumentException ex) {
            return Uni
                .createFrom()
                .failure(new BadRequestException(ex.getMessage()));
        } catch (IllegalStateException ex) {
            return Uni
                .createFrom()
                .failure(new BadRequestException(ex.getMessage()));
        }

        if (game.isGameFinished()) {
            lobby.setState(GameLobbyState.FINISHED);
        }

        return lobby.flush();
    }
}
