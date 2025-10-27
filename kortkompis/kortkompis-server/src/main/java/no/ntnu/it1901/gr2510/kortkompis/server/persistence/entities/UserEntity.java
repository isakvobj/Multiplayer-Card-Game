package no.ntnu.it1901.gr2510.kortkompis.server.persistence.entities;

import io.quarkus.hibernate.reactive.panache.PanacheEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;

/**
 * Entity representing a user in the system.
 */
@Entity(name = "users")
public final class UserEntity extends PanacheEntity {
    /**
     * The user's username.
     */
    @Column(unique = true, nullable = false)
    private String username;

    /**
     * The hashed password of the user.
     */
    @Column(nullable = false)
    private String passwordHash;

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
}
