package no.ntnu.it1901.gr2510.kortkompis.server.persistence.entities;

import edu.umd.cs.findbugs.annotations.SuppressFBWarnings;
import io.quarkus.hibernate.reactive.panache.PanacheEntity;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Convert;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OneToOne;
import no.ntnu.it1901.gr2510.kortkompis.game.Game;
import no.ntnu.it1901.gr2510.kortkompis.models.lobby.GameLobby;
import no.ntnu.it1901.gr2510.kortkompis.models.lobby.GameLobbyState;
import no.ntnu.it1901.gr2510.kortkompis.server.persistence.converters.GameJsonConverter;

import java.util.ArrayList;
import java.util.List;

/**
 * Entity representing a game lobby in the system.
 */
@Entity(name = "game_lobbies")
public final class GameLobbyEntity extends PanacheEntity {
    /**
     * The current state of the lobby.
     */
    @Enumerated(EnumType.ORDINAL)
    @Column(name = "state", nullable = false)
    private GameLobbyState state;

    /**
     * The owning user for this lobby.
     */
    @OneToOne
    @JoinColumn(name = "owner_id", unique = true)
    private UserEntity owner;

    /**
     * The current game in the lobby.
     */
    @Convert(converter = GameJsonConverter.class)
    @Column(name = "game", columnDefinition = "jsonb")
    private Game game;

    /**
     * The users associated with this lobby.
     */
    @OneToMany(
        mappedBy = "lobby",
        cascade = CascadeType.PERSIST,
        orphanRemoval = false,
        fetch = FetchType.EAGER)
    private List<UserEntity> users;

    /**
     * Construct new empty lobby.
     */
    public GameLobbyEntity() {
        users = new ArrayList<>();
    }

    /**
     * Get the lobby state.
     *
     * @return current GameLobbyState
     */
    public GameLobbyState getState() {
        return state;
    }

    /**
     * Set the lobby state.
     *
     * @param state new GameLobbyState
     */
    public void setState(final GameLobbyState state) {
        this.state = state;
    }

    /**
     * Get the owner entity.
     *
     * @return associated UserEntity
     */
    @SuppressFBWarnings({"EI_EXPOSE_REP"}) // This is intentional
    public UserEntity getOwner() {
        return owner;
    }

    /**
     * Set the owner entity.
     *
     * @param owner UserEntity to associate as owner
     */
    @SuppressFBWarnings({"EI_EXPOSE_REP"}) // This is intentional
    public void setOwner(final UserEntity owner) {
        this.owner = owner;
    }

    /**
     * Get the list of users in the lobby.
     *
     * @return list of associated {@link UserEntity}s
     */
    @SuppressFBWarnings({"EI_EXPOSE_REP"}) // This is intentional
    public List<UserEntity> getUsers() {
        return users;
    }

    /**
     * Add new user to the lobby.
     *
     * @param user user to add to the lobby.
     */
    public void addUser(final UserEntity user) {
        this.users.add(user);
        user.setLobby(this);
    }

    /**
     * Remove user from the lobby.
     *
     * @param user user to remove from the lobby.
     */
    public void removeUser(final UserEntity user) {
        this.users.remove(user);
        user.setLobby(null);
    }

    /**
     * Set the game of the lobby.
     *
     * @param game new Game
     */
    public void setGame(final Game game) {
        this.game = game;
    }

    /**
     * Current game of the lobby.
     *
     * @return current Game
     */
    public Game getGame() {
        return this.game;
    }

    /**
     * Convert this entity to a {@link GameLobby} model.
     *
     * @return the {@link GameLobby} model
     */
    public GameLobby toModel() {
        return new GameLobby(
            this.id,
            this.state,
            this.owner.toModel(),
            this.users.stream()
                .map(UserEntity::toModel)
                .toList()
        );
    }
}
