package no.ntnu.it1901.gr2510.kortkompis.server.services;

import io.quarkus.test.InjectMock;
import io.quarkus.test.TestReactiveTransaction;
import io.quarkus.test.junit.QuarkusTest;
import io.quarkus.test.vertx.UniAsserter;
import io.smallrye.mutiny.Uni;
import jakarta.inject.Inject;
import jakarta.ws.rs.BadRequestException;
import no.ntnu.it1901.gr2510.kortkompis.models.GameLobbyState;
import no.ntnu.it1901.gr2510.kortkompis.server.persistence.entities.GameLobbyEntity;
import no.ntnu.it1901.gr2510.kortkompis.server.persistence.entities.UserEntity;
import no.ntnu.it1901.gr2510.kortkompis.server.persistence.repository.GameLobbyRepository;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Test class for {@link GameLobbyService}.
 */
@QuarkusTest
class GameLobbyServiceTest {
    /**
     * Injected instance of {@link GameLobbyService}.
     */
    @Inject
    GameLobbyService service;

    /**
     * Injected mock instance of {@link GameLobbyRepository}.
     */
    @InjectMock
    GameLobbyRepository gameLobbyRepository;

    private static UserEntity user(final long id, final String username) {
        var userEntity = new UserEntity();
        userEntity.id = id;
        userEntity.setUsername(username);
        return userEntity;
    }

    private static GameLobbyEntity lobby(final long id,
                                         final UserEntity owner) {
        var gameLobby = new GameLobbyEntity();
        gameLobby.id = id;
        gameLobby.setOwner(owner);
        gameLobby.addUser(owner);
        gameLobby.setState(GameLobbyState.INACTIVE);
        return gameLobby;
    }

    @Test
    @TestReactiveTransaction
    void createLobby_whenNotInLobby_persistsAndReturnsLobby(
        final UniAsserter asserter) {
        // Given
        var owner = user(1L, "alice");
        when(
            gameLobbyRepository.persist(any(GameLobbyEntity.class))).thenAnswer(
            invocation -> Uni.createFrom()
                .item((GameLobbyEntity) invocation.getArgument(0)));

        // When
        asserter.assertThat(() -> service.createLobby(owner),
            // Then
            createdLobby -> {
                assertNotNull(createdLobby);
                assertEquals(GameLobbyState.INACTIVE, createdLobby.getState());
                assertEquals(owner, createdLobby.getOwner());
                assertEquals(List.of(owner), createdLobby.getUsers());
            });
        // Then
        asserter.execute(() -> {
            verify(gameLobbyRepository).persist(any(GameLobbyEntity.class));
            return Uni.createFrom().voidItem();
        });
    }

    @Test
    @TestReactiveTransaction
    void createLobby_whenAlreadyInLobby_throwsBadRequest(
        final UniAsserter asserter) {
        // Given
        var owner = user(2L, "bob");
        lobby(1L, owner);

        // When / Then
        asserter.assertFailedWith(() -> service.createLobby(owner),
            BadRequestException.class);
    }

    @Test
    @TestReactiveTransaction
    void joinLobby_success_returnsLobby(final UniAsserter asserter) {
        // Given
        var joiningUser = user(3L, "c");
        var targetLobby = lobby(10L, user(1L, "owner"));
        when(gameLobbyRepository.findById(10L)).thenReturn(
            Uni.createFrom().item(targetLobby));

        // When / Then
        asserter.assertThat(() -> service.joinLobby(joiningUser, 10L),
            result -> assertEquals(targetLobby, result));
    }

    @Test
    @TestReactiveTransaction
    void joinLobby_whenAlreadyInLobby_throwsBadRequest(
        final UniAsserter asserter) {
        // Given
        var joiningUser = user(4L, "d");

        // When / Then
        asserter.assertFailedWith(() -> service.joinLobby(joiningUser, 1L),
            BadRequestException.class);
    }

    @Test
    @TestReactiveTransaction
    void joinLobby_whenLobbyNotFound_throwsBadRequest(
        final UniAsserter asserter) {
        // Given
        var joiningUser = user(5L, "e");
        when(gameLobbyRepository.findById(99L)).thenReturn(
            Uni.createFrom().nullItem());

        // When / Then
        asserter.assertFailedWith(() -> service.joinLobby(joiningUser, 99L),
            BadRequestException.class);
    }

    @Test
    @TestReactiveTransaction
    void currentLobby_success_returnsLobby(final UniAsserter asserter) {
        // Given
        var existingUser = user(6L, "f");
        var existingLobby = lobby(12L, existingUser);

        // When / Then
        asserter.assertThat(() -> service.currentLobby(existingUser),
            result -> assertEquals(existingLobby, result));
    }

    @Test
    @TestReactiveTransaction
    void leaveLobby_success_deletesRelation(final UniAsserter asserter) {
        // Given
        var leavingUser = user(6L, "f");
        var existingLobby = lobby(12L, user(1L, "owner"));
        existingLobby.addUser(leavingUser);

        // When
        asserter.execute(() -> service.leaveLobby(leavingUser));

        // Then
        asserter.assertThat(
            () -> Uni.createFrom().item(existingLobby.getUsers()),
            users -> assertFalse(users.contains(leavingUser))
        );
    }

    @Test
    @TestReactiveTransaction
    void leaveLobby_whenNotInLobby_throwsBadRequest(
        final UniAsserter asserter) {
        // Given
        var leavingUser = user(7L, "g");

        // When / Then
        asserter.assertFailedWith(() -> service.leaveLobby(leavingUser),
            BadRequestException.class);
    }

    @Test
    @TestReactiveTransaction
    void leaveLobby_whenOwner_setsNewOwner(final UniAsserter asserter) {
        // Given
        var owner = user(8L, "owner");
        var user = user(9L, "user");
        var ownedLobby = lobby(20L, owner);
        ownedLobby.addUser(user);

        when(gameLobbyRepository.findById(20L)).thenReturn(
            Uni.createFrom().item(ownedLobby));

        // When
        asserter.execute(() -> service.leaveLobby(owner));

        // Then
        asserter.assertThat(
            () -> Uni.createFrom().item(ownedLobby.getOwner()),
            currentOwner -> assertEquals(user, currentOwner)
        );
    }

    @Test
    @TestReactiveTransaction
    void getLobbies_returnsList(final UniAsserter asserter) {
        // Given
        var lobby1 = lobby(1L, user(1L, "o1"));
        var lobby2 = lobby(2L, user(2L, "o2"));
        when(gameLobbyRepository.listAll()).thenReturn(
            Uni.createFrom().item(List.of(lobby1, lobby2)));

        // When / Then
        asserter.assertThat(() -> service.getLobbies(),
            items -> assertEquals(List.of(lobby1, lobby2), items));
    }
}
