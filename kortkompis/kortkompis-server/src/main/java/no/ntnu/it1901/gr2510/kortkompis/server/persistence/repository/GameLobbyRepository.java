package no.ntnu.it1901.gr2510.kortkompis.server.persistence.repository;

import io.quarkus.hibernate.reactive.panache.PanacheRepository;
import jakarta.enterprise.context.ApplicationScoped;
import no.ntnu.it1901.gr2510.kortkompis.server.persistence.entities.GameLobbyEntity;

/**
 * Repository for managing {@link GameLobbyEntity} persistence operations.
 */
@ApplicationScoped
public final class GameLobbyRepository
    implements PanacheRepository<GameLobbyEntity> {
}
