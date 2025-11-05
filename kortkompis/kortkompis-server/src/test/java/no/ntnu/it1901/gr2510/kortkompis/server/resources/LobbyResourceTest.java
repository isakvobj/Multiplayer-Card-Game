package no.ntnu.it1901.gr2510.kortkompis.server.resources;

import io.quarkus.test.InjectMock;
import io.quarkus.test.junit.QuarkusTest;
import io.quarkus.test.security.TestSecurity;
import io.restassured.http.ContentType;
import io.smallrye.mutiny.Uni;
import jakarta.inject.Inject;
import no.ntnu.it1901.gr2510.kortkompis.models.card.PlayingCard;
import no.ntnu.it1901.gr2510.kortkompis.models.card.Rank;
import no.ntnu.it1901.gr2510.kortkompis.models.card.Suit;
import no.ntnu.it1901.gr2510.kortkompis.models.lobby.GameLobbyState;
import no.ntnu.it1901.gr2510.kortkompis.models.lobby.MoveRequest;
import no.ntnu.it1901.gr2510.kortkompis.models.lobby.MoveType;
import no.ntnu.it1901.gr2510.kortkompis.models.lobby.UserGameState;
import no.ntnu.it1901.gr2510.kortkompis.server.persistence.entities.GameLobbyEntity;
import no.ntnu.it1901.gr2510.kortkompis.server.persistence.entities.UserEntity;
import no.ntnu.it1901.gr2510.kortkompis.server.services.AuthService;
import no.ntnu.it1901.gr2510.kortkompis.server.services.GameLobbyService;
import org.jboss.resteasy.reactive.RestResponse.StatusCode;
import org.junit.jupiter.api.Test;

import java.util.List;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.contains;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Test class for {@link LobbyResource}.
 */
@QuarkusTest
class LobbyResourceTest {
    /**
     * Injected instance of {@link LobbyResource}.
     */
    @Inject
    LobbyResource resource;

    /**
     * Injected mock instance of {@link AuthService}.
     */
    @InjectMock
    AuthService authService;

    /**
     * Injected mock instance of {@link GameLobbyService}.
     */
    @InjectMock
    GameLobbyService gameLobbyService;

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
        gameLobby.setState(GameLobbyState.NOT_STARTED);
        return gameLobby;
    }

    @Test
    @TestSecurity(user = "alice", roles = {AuthService.ROLE_USER})
    void createLobby_returnsCreatedLobby() {
        var alice = user(1L, "alice");
        var l = lobby(10L, alice);

        when(
            authService.getUser(org.mockito.ArgumentMatchers.any())).thenReturn(
            Uni.createFrom().item(alice));
        when(gameLobbyService.createLobby(alice)).thenReturn(
            Uni.createFrom().item(l));

        given().when().post("/lobbies").then().statusCode(StatusCode.CREATED)
            .contentType(ContentType.JSON)
            .body("id", is(10))
            .body("state", is("NOT_STARTED"))
            .body("owner.username", is("alice"));

        verify(gameLobbyService).createLobby(alice);
    }

    @Test
    @TestSecurity(user = "bob", roles = {AuthService.ROLE_USER})
    void getLobbies_returnsList() {
        var bob = user(2L, "bob");
        var l1 = lobby(11L, bob);
        var l2 = lobby(12L, bob);

        when(gameLobbyService.getLobbies()).thenReturn(
            Uni.createFrom().item(List.of(l1, l2)));

        given().when().get("/lobbies").then().statusCode(StatusCode.OK)
            .contentType(ContentType.JSON).body("size()", is(2))
            .body("[0].id", is(11)).body("[1].id", is(12));
    }

    @Test
    @TestSecurity(user = "carol", roles = {AuthService.ROLE_USER})
    void joinLobby_returnsLobby() {
        var carol = user(3L, "carol");
        var l = lobby(13L, user(9L, "owner"));

        when(
            authService.getUser(org.mockito.ArgumentMatchers.any())).thenReturn(
            Uni.createFrom().item(carol));
        when(gameLobbyService.joinLobby(carol, 13L)).thenReturn(
            Uni.createFrom().item(l));

        given().when().post("/lobbies/13/join").then().statusCode(StatusCode.OK)
            .contentType(ContentType.JSON)
            .body("id", is(13))
            .body("state", is("NOT_STARTED"))
            .body("owner.username", is("owner"));

        verify(gameLobbyService).joinLobby(carol, 13L);
    }

    @Test
    @TestSecurity(user = "carol", roles = {AuthService.ROLE_USER})
    void currentLobby_returnsLobby() {
        var carol = user(3L, "carol");
        var l = lobby(13L, carol);

        when(
            authService.getUser(org.mockito.ArgumentMatchers.any())).thenReturn(
            Uni.createFrom().item(carol));
        when(gameLobbyService.currentLobby(carol)).thenReturn(
            Uni.createFrom().item(l));

        given().when().get("/lobbies/current").then().statusCode(StatusCode.OK)
            .contentType(ContentType.JSON)
            .body("id", is(13))
            .body("state", is("NOT_STARTED"))
            .body("owner.username", is("carol"));

        verify(gameLobbyService).currentLobby(carol);
    }


    @Test
    @TestSecurity(user = "dave", roles = {AuthService.ROLE_USER})
    void leaveLobby_returnsNoContent() {
        var dave = user(4L, "dave");

        when(
            authService.getUser(org.mockito.ArgumentMatchers.any())).thenReturn(
            Uni.createFrom().item(dave));
        when(gameLobbyService.leaveLobby(dave)).thenReturn(
            Uni.createFrom().voidItem());

        given().when().delete("/lobbies/current").then()
            .statusCode(StatusCode.NO_CONTENT);

        verify(gameLobbyService).leaveLobby(dave);
    }

    @Test
    @TestSecurity(user = "dave", roles = {AuthService.ROLE_USER})
    void startGame_returnsNoContent() {
        var dave = user(4L, "dave");

        when(
            authService.getUser(org.mockito.ArgumentMatchers.any())).thenReturn(
            Uni.createFrom().item(dave));
        when(gameLobbyService.startGame(dave)).thenReturn(
            Uni.createFrom().voidItem());

        given().when().post("/lobbies/current/start").then()
            .statusCode(StatusCode.NO_CONTENT);

        verify(gameLobbyService).startGame(dave);
    }

    @Test
    @TestSecurity(user = "dave", roles = {AuthService.ROLE_USER})
    void getUserGameState_returnsUserGameState() {
        var dave = user(4L, "dave");
        var state = new UserGameState(
            0,                                               // currentTurn
            List.of(1L),                                     // turnOrder
            20,                                              // drawPileSize
            10,                                              // playPileSize
            new PlayingCard(Rank.FIVE, Suit.CLUBS),          // playPileTop
            List.of(2),                                      // tableFaceDown
            List.of(List.of(
                new PlayingCard(Rank.JACK, Suit.DIAMONDS))), // tableFaceUp
            List.of(1),                                      // handSizes
            List.of(new PlayingCard(Rank.TEN, Suit.HEARTS))  // cardHand
        );

        when(
            authService.getUser(org.mockito.ArgumentMatchers.any())).thenReturn(
            Uni.createFrom().item(dave));
        when(gameLobbyService.getUserGameState(dave)).thenReturn(
            Uni.createFrom().item(state));

        given().when().get("/lobbies/current/game").then()
            .statusCode(StatusCode.OK)
            .contentType(ContentType.JSON)
            .body("currentTurn", is(0))
            .body("turnOrder", contains(1))
            .body("drawPileSize", is(20))
            .body("playPileSize", is(10))
            .body("playPileTop.rank", is("FIVE"))
            .body("playPileTop.suit", is("CLUBS"))
            .body("tableFaceDown", contains(2))
            .body("tableFaceUp[0][0].rank", is("JACK"))
            .body("tableFaceUp[0][0].suit", is("DIAMONDS"))
            .body("handSizes", contains(1))
            .body("cardHand[0].rank", is("TEN"))
            .body("cardHand[0].suit", is("HEARTS"));

        verify(gameLobbyService).getUserGameState(dave);
    }

    @Test
    @TestSecurity(user = "dave", roles = {AuthService.ROLE_USER})
    void playMove_returnsUserGameState() {
        var dave = user(4L, "dave");
        var state = new UserGameState(
            0,                                               // currentTurn
            List.of(1L),                                     // turnOrder
            20,                                              // drawPileSize
            10,                                              // playPileSize
            new PlayingCard(Rank.FIVE, Suit.CLUBS),          // playPileTop
            List.of(2),                                      // tableFaceDown
            List.of(List.of(
                new PlayingCard(Rank.JACK, Suit.DIAMONDS))), // tableFaceUp
            List.of(1),                                      // handSizes
            List.of(new PlayingCard(Rank.TEN, Suit.HEARTS))  // cardHand
        );
        var move = new MoveRequest(
            MoveType.HAND,
            List.of(new PlayingCard(Rank.TEN, Suit.HEARTS)),
            0
        );

        when(
            authService.getUser(org.mockito.ArgumentMatchers.any())).thenReturn(
            Uni.createFrom().item(dave));
        when(gameLobbyService.playMove(dave, move)).thenReturn(
            Uni.createFrom().voidItem());
        when(gameLobbyService.getUserGameState(dave)).thenReturn(
            Uni.createFrom().item(state));

        given()
            .contentType(ContentType.JSON)
            .body("{\"moveType\":\"HAND\",\"cards\":[{\"rank\""
            + ":\"TEN\",\"suit\":\"HEARTS\"}],\"cardIndex\":0}")
            .when().post("/lobbies/current/game").then()
            .statusCode(StatusCode.OK)
            .contentType(ContentType.JSON)
            .body("currentTurn", is(0))
            .body("turnOrder", contains(1))
            .body("drawPileSize", is(20))
            .body("playPileSize", is(10))
            .body("playPileTop.rank", is("FIVE"))
            .body("playPileTop.suit", is("CLUBS"))
            .body("tableFaceDown", contains(2))
            .body("tableFaceUp[0][0].rank", is("JACK"))
            .body("tableFaceUp[0][0].suit", is("DIAMONDS"))
            .body("handSizes", contains(1))
            .body("cardHand[0].rank", is("TEN"))
            .body("cardHand[0].suit", is("HEARTS"));

        verify(gameLobbyService).playMove(dave, move);
        verify(gameLobbyService).getUserGameState(dave);
    }
}

