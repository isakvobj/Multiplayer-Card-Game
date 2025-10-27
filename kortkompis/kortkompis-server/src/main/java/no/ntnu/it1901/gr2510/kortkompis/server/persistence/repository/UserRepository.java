package no.ntnu.it1901.gr2510.kortkompis.server.persistence.repository;

import io.quarkus.hibernate.reactive.panache.PanacheRepository;
import io.smallrye.mutiny.Uni;
import jakarta.enterprise.context.ApplicationScoped;
import no.ntnu.it1901.gr2510.kortkompis.server.persistence.entities.UserEntity;

/**
 * Repository for managing {@link UserEntity} persistence operations.
 */
@ApplicationScoped
public final class UserRepository implements PanacheRepository<UserEntity> {
    /**
     * Finds a user by their username.
     *
     * @param username the username to search for
     * @return a {@link Uni} emitting the found {@link UserEntity} or null if
     * not found.
     */
    public Uni<UserEntity> findByUsername(final String username) {
        return find("username", username).firstResult();
    }
}
