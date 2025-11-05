package no.ntnu.it1901.gr2510.kortkompis.server.persistence.entities;

import edu.umd.cs.findbugs.annotations.SuppressFBWarnings;
import io.quarkus.hibernate.reactive.panache.PanacheEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import no.ntnu.it1901.gr2510.kortkompis.models.lobby.User;

/**
 * Entity representing a user in the system.
 */
@Entity(name = "users")
public final class UserEntity extends PanacheEntity {
    /**
     * The user's username.
     */
    @Column(name = "username", unique = true, nullable = false)
    private String username;

    /**
     * The hashed password of the user.
     */
    @Column(name = "password_hash", nullable = false)
    private String passwordHash;

    /**
     * The association between the user and a game lobby.
     */
    @ManyToOne
    @JoinColumn(name = "lobby_id")
    private GameLobbyEntity lobby;

    /**
     * @return the user's username
     */
    public String getUsername() {
        return username;
    }

    /**
     * Sets the user's username.
     *
     * @param username the user's username
     */
    public void setUsername(final String username) {
        this.username = username;
    }

    /**
     * @return the hashed password of the user
     */
    public String getPasswordHash() {
        return passwordHash;
    }

    /**
     * Sets the hashed password of the user.
     *
     * @param passwordHash the hashed password of the user
     */
    public void setPasswordHash(final String passwordHash) {
        this.passwordHash = passwordHash;
    }

    /**
     * @return the lobby that the uesr has joined
     */
    @SuppressFBWarnings({"EI_EXPOSE_REP"}) // This is intentional
    public GameLobbyEntity getLobby() {
        return lobby;
    }

    /**
     * Sets the lobby of the user.
     *
     * @param lobby the lobby of the user
     */
    @SuppressFBWarnings({"EI_EXPOSE_REP"}) // This is intentional
    public void setLobby(final GameLobbyEntity lobby) {
        this.lobby = lobby;
    }

    /**
     * Converts this entity to a User model.
     *
     * @return the {@link User} model
     */
    public User toModel() {
        return new User(this.id, this.username);
    }
}
