package no.ntnu.it1901.gr2510.kortkompis.game;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import no.ntnu.it1901.gr2510.kortkompis.models.card.PlayingCard;
import no.ntnu.it1901.gr2510.kortkompis.models.card.Rank;
import no.ntnu.it1901.gr2510.kortkompis.models.card.Suit;
import no.ntnu.it1901.gr2510.kortkompis.models.lobby.UserGameState;

public class GameTest {

    /**
     * A list containing all playing cards in a full deck.
     */
    private static List<PlayingCard> fullDeck;

    /**
     * Number of starting playing cards, face up,
     * face down and in hand per player.
     */
    private static final int NUM_PLAYER_CARDS = 3;

    @BeforeAll
    static void setUp() {
        fullDeck = new ArrayList<>();
        for (Rank rank : Rank.values()) {
            for (Suit suit : Suit.values()) {
                fullDeck.add(new PlayingCard(rank, suit));
            }
        }
    }

    /**
     * Tests that the constructor will throw an error when given zero players.
     */
    @Test
    void givenZeroPlayers_whenConstructor_throwsError() {
        // Given
        List<Long> players = Collections.emptyList();

        // When
        var exception = assertThrows(IllegalArgumentException.class, () -> {
            new Game(players, false, fullDeck);
        });

        // Then
        assertEquals(
            "Number of players must be at least 1",
            exception.getMessage()
        );
    }

    /**
     * Tests that the constructor will throw an error when given an emtpy deck.
     */
    @Test
    void givenEmptyDeck_whenConstructor_throwsError() {
        // Given
        List<Long> players = List.of(0L, 1L, 2L, 3L);
        List<PlayingCard> deck = List.of();

        // When
        var exception = assertThrows(IllegalArgumentException.class, () -> {
            new Game(players, false, deck);
        });

        // Then
        assertEquals("Deck can't be empty", exception.getMessage());
    }

    /**
     * Tests that the an initial game has the correct state.
     */
    @Test
    void givenInitialGame_whenGetUserGameState_returnsCorrectState() {
        // Given
        List<Long> players = List.of(0L, 1L, 2L, 3L);
        final int containersPerPlayer = 3;
        Game game = assertDoesNotThrow(() -> {
            return new Game(players, false, fullDeck);
        });

        // When
        List<UserGameState> states = new ArrayList<>();
        for (Long playerId : players) {
            UserGameState state = assertDoesNotThrow(() -> {
                return game.getUserGameState(playerId);
            });
            states.add(state);
        }

        // Then
        for (int i = 0; i < players.size(); i++) {
            UserGameState state = states.get(i);

            assertEquals(0, state.currentTurn());

            for (int j = 0; j < players.size(); j++) {
                int playerIndex = (j + i) % players.size();
                assertEquals(
                    players.get(playerIndex),
                    state.turnOrder().get(j));
            }

            final int cardsPerPlayer = NUM_PLAYER_CARDS * containersPerPlayer;
            assertEquals(
                fullDeck.size() - players.size() * cardsPerPlayer,
                state.drawPileSize()
            );

            assertEquals(0, state.playPileSize());
            assertNull(state.playPileTop());

            for (int numFaceDown : state.tableFaceDown()) {
                assertEquals(NUM_PLAYER_CARDS, numFaceDown);
            }

            for (List<PlayingCard> faceUpCards : state.tableFaceUp()) {
                assertEquals(NUM_PLAYER_CARDS, faceUpCards.size());
            }
            int deckIndex = fullDeck.size()
                            - NUM_PLAYER_CARDS * players.size() - 1;
            for (int cardNum = 0; cardNum < NUM_PLAYER_CARDS; cardNum++) {
                for (int j = 0; j < players.size(); j++) {
                    PlayingCard expected = fullDeck.get(deckIndex);
                    int playerIndex = (j + players.size() - i) % players.size();
                    PlayingCard got = state
                        .tableFaceUp()
                        .get(playerIndex)
                        .get(cardNum);
                    assertEquals(expected, got);

                    deckIndex--;
                }
            }

            for (int handSize : state.handSizes()) {
                assertEquals(NUM_PLAYER_CARDS, handSize);
            }

            assertEquals(NUM_PLAYER_CARDS, state.cardHand().size());
            final int tableCards = NUM_PLAYER_CARDS * players.size() * 2;
            deckIndex = fullDeck.size() - tableCards - i - 1;
            for (int cardNum = 0; cardNum < NUM_PLAYER_CARDS; cardNum++) {
                PlayingCard expected = fullDeck.get(deckIndex);
                PlayingCard got = state.cardHand().get(cardNum);
                assertEquals(expected, got);

                deckIndex -= players.size();
            }
        }
    }

    /**
     * Tests that if a not-first player plays in an inital game,
     * an error is thrown.
     */
    @Test
    void givenInitialGame_whenNotFirstPlayerPlays_throwsError() {
        // Given
        List<Long> players = List.of(0L, 1L, 2L, 3L);
        Game game = assertDoesNotThrow(() -> {
            return new Game(players, false, fullDeck);
        });

        // When
        List<String> messages = new ArrayList<>();
        for (int i = 1; i < players.size(); i++) {
            int playerIndex = i;

            final int tableCards = players.size() * NUM_PLAYER_CARDS * 2;
            final int handIndex = tableCards - playerIndex;
            var exception = assertThrows(IllegalStateException.class, () -> {
                game.playCardFromHand(
                    playerIndex,
                    List.of(fullDeck.get(fullDeck.size() - handIndex - 1))
                );
            });
            messages.add(exception.getMessage());

            final int faceDownCards = players.size() * NUM_PLAYER_CARDS;
            final int faceUpIndex = faceDownCards - playerIndex;
            exception = assertThrows(IllegalStateException.class, () -> {
                game.playCardFromFaceUp(
                    playerIndex,
                    List.of(fullDeck.get(fullDeck.size() - faceUpIndex - 1))
                );
            });
            messages.add(exception.getMessage());

            exception = assertThrows(IllegalStateException.class, () -> {
                game.playCardFromFaceDown(playerIndex, 0);
            });
            messages.add(exception.getMessage());

            exception = assertThrows(IllegalStateException.class, () -> {
                game.drawPlayPile(playerIndex);
            });
            messages.add(exception.getMessage());
        }

        // Then
        for (String message : messages) {
            assertEquals("It is not this player's turn", message);
        }
    }

    /**
     * Tests that an error is thrown when face up cards are
     * played in an inital game.
     */
    @Test
    void givenInitialGame_whenPlayCardFromFaceUp_throwsError() {
        // Given
        List<Long> players = List.of(0L, 1L, 2L, 3L);
        Game game = assertDoesNotThrow(() -> {
            return new Game(players, false, fullDeck);
        });

        // When
        final int faceUpIndex = players.size() * NUM_PLAYER_CARDS;
        var exception = assertThrows(IllegalStateException.class, () -> {
            game.playCardFromFaceUp(
                0,
                List.of(fullDeck.get(fullDeck.size() - faceUpIndex - 1))
            );
        });

        // Then
        assertEquals("Player hand is not empty", exception.getMessage());
    }

    /**
     * Tests that an error is thrown when face down cards are
     * played in an inital game.
     */
    @Test
    void givenInitialGame_whenPlayCardFromFaceDown_throwsError() {
        // Given
        List<Long> players = List.of(0L, 1L, 2L, 3L);
        Game game = assertDoesNotThrow(() -> {
            return new Game(players, false, fullDeck);
        });

        // When
        var exception = assertThrows(IllegalStateException.class, () -> {
            game.playCardFromFaceDown(0, 0);
        });

        // Then
        assertEquals("Player hand is not empty", exception.getMessage());
    }

    /**
     * Tests that an error is thrown when face down cards are
     * played when there still are face up cards.
     */
    @Test
    void givenFaceUpCardsNotEmpty_whenPlayCardFromFaceDwon_throwsError() {
        // Given
        List<Long> players = List.of(0L, 1L, 2L, 3L);
        final int numCards = players.size() * NUM_PLAYER_CARDS * 2;
        Game game = assertDoesNotThrow(() -> {
            return new Game(players, false, fullDeck.subList(0, numCards));
        });

        // When
        var exception = assertThrows(IllegalStateException.class, () -> {
            game.playCardFromFaceDown(0, 0);
        });

        // Then
        assertEquals(
            "Player face up cards is not empty",
            exception.getMessage()
        );
    }

    /**
     * Tests that an error is thrown when the play pile is drawn
     * in an inital game.
     */
    @Test
    void givenInitialGame_whenDrawPlayPile_throwsError() {
        // Given
        List<Long> players = List.of(0L, 1L, 2L, 3L);
        Game game = assertDoesNotThrow(() -> {
            return new Game(players, false, fullDeck);
        });

        // When
        var exception = assertThrows(IllegalStateException.class, () -> {
            game.drawPlayPile(0);
        });

        // Then
        assertEquals(
            "Illegal move, play pile is empty",
            exception.getMessage()
        );
    }

    /**
     * Tests that an error is thrown when play cards is called with no cards.
     */
    @Test
    void givenEmptyCards_whenPlayCards_throwsError() {
        // Given
        List<Long> players = List.of(0L, 1L, 2L, 3L);
        int numCards = players.size() * NUM_PLAYER_CARDS * 2;
        Game game = assertDoesNotThrow(() -> {
            return new Game(players, false, fullDeck.subList(0, numCards));
        });

        // When
        var exception = assertThrows(IllegalArgumentException.class, () -> {
            game.playCardFromFaceUp(0, List.of());
        });

        // Then
        assertEquals("List of cards to play is empty", exception.getMessage());
    }

    /**
     * Tests that an error is thrown when play cards is called
     * with cards the player does not have.
     */
    @Test
    void givenWrongCards_whenPlayCards_throwsError() {
        // Given
        List<Long> players = List.of(0L, 1L, 2L, 3L);
        int numCards = players.size() * NUM_PLAYER_CARDS * 2;
        List<PlayingCard> deck = fullDeck.subList(0, numCards);
        Game game = assertDoesNotThrow(() -> {
            return new Game(players, false, deck);
        });

        // When
        var exception = assertThrows(IllegalArgumentException.class, () -> {
            game.playCardFromFaceUp(0, List.of(deck.get(deck.size() - 1)));
        });

        // Then
        assertEquals("Player does not have the cards", exception.getMessage());
    }

    /**
     * Tests that an error is thrown when play cards is called with
     * multiple cards of different rank.
     */
    @Test
    void givenNotEqualCards_whenPlayCards_throwsError() {
        // Given
        List<Long> players = List.of(0L, 1L, 2L, 3L);
        final int numCards = players.size() * NUM_PLAYER_CARDS * 2;
        List<PlayingCard> deck = fullDeck.subList(0, numCards);
        Game game = assertDoesNotThrow(() -> {
            return new Game(players, false, deck);
        });

        // When
        var exception = assertThrows(IllegalArgumentException.class, () -> {
            final int index1 = players.size() * NUM_PLAYER_CARDS;
            final int index2 = players.size() * (NUM_PLAYER_CARDS + 1);
            PlayingCard firstCard = deck.get(deck.size() - index1 - 1);
            PlayingCard secondCard = deck.get(deck.size() - index2 - 1);
            game.playCardFromFaceUp(0, List.of(firstCard, secondCard));
        });

        // Then
        assertEquals("Card ranks are not equal", exception.getMessage());
    }

    /**
     * Tests that an error is thrown when an invalid face down card is played.
     */
    @Test
    void givenInvalidIndex_whenPlayCardFromFaceDown_throwsError() {
        // Given
        List<Long> players = List.of(0L, 1L, 2L, 3L);
        final int numCards = players.size() * NUM_PLAYER_CARDS;
        List<PlayingCard> deck = fullDeck.subList(0, numCards);
        Game game = assertDoesNotThrow(() -> {
            return new Game(players, false, deck);
        });

        // When
        var exception = assertThrows(IllegalArgumentException.class, () -> {
            game.playCardFromFaceDown(0, NUM_PLAYER_CARDS);
        });

        // Then
        assertEquals("Invalid card index", exception.getMessage());
    }

    /**
     * Tests that the state is updated correctly when a card is
     * played from the hand.
     */
    @Test
    void givenEmptyPlayPile_whenPlayCardFromHand_updatesState() {
        // Given
        List<Long> players = List.of(0L, 1L, 2L, 3L);
        Game game = assertDoesNotThrow(() -> {
            return new Game(players, false, fullDeck);
        });

        // When
        final int index = players.size() * NUM_PLAYER_CARDS * 2;
        PlayingCard card = fullDeck.get(fullDeck.size() - index - 1);
        assertDoesNotThrow(() -> {
            game.playCardFromHand(0, List.of(card));
        });

        // Then
        UserGameState state = assertDoesNotThrow(() -> {
            return game.getUserGameState(0);
        });

        assertEquals(1, state.currentTurn());
        final int cardsPerPlayer = NUM_PLAYER_CARDS * 3;
        assertEquals(
            fullDeck.size() - players.size() * cardsPerPlayer - 1,
            state.drawPileSize()
        );
        assertEquals(1, state.playPileSize());
        assertEquals(card, state.playPileTop());
        assertEquals(NUM_PLAYER_CARDS, state.cardHand().size());
        assertFalse(state.cardHand().contains(card));
    }

    /**
     * Tests that the state is updated correctly when a card is
     * played from face up cards.
     */
    @Test
    void givenEmptyPlayPile_whenPlayCardFromFaceUp_updatesState() {
        // Given
        List<Long> players = List.of(0L, 1L, 2L, 3L);
        int numCards = players.size() * NUM_PLAYER_CARDS * 2;
        List<PlayingCard> deck = fullDeck.subList(0, numCards);
        Game game = assertDoesNotThrow(() -> {
            return new Game(players, false, deck);
        });

        // When
        final int index = players.size() * NUM_PLAYER_CARDS;
        PlayingCard card = deck.get(deck.size() - index - 1);
        assertDoesNotThrow(() -> {
            game.playCardFromFaceUp(0, List.of(card));
        });

        // Then
        UserGameState state = assertDoesNotThrow(() -> {
            return game.getUserGameState(0);
        });

        assertEquals(1, state.currentTurn());
        assertEquals(1, state.playPileSize());
        assertEquals(card, state.playPileTop());
        assertEquals(2, state.tableFaceUp().get(0).size());
        assertFalse(state.tableFaceUp().get(0).contains(card));
    }

    /**
     * Tests that the state is updated correctly when a card is
     * played from face down cards.
     */
    @Test
    void givenEmptyPlayPile_whenPlayCardFromFaceDown_updatesState() {
        // Given
        List<Long> players = List.of(0L, 1L, 2L, 3L);
        final int numCards = players.size() * NUM_PLAYER_CARDS;
        List<PlayingCard> deck = fullDeck.subList(0, numCards);
        Game game = assertDoesNotThrow(() -> {
            return new Game(players, false, deck);
        });

        // When
        PlayingCard card = deck.get(deck.size() - 1);
        assertDoesNotThrow(() -> {
            game.playCardFromFaceDown(0, 0);
        });

        // Then
        UserGameState state = assertDoesNotThrow(() -> {
            return game.getUserGameState(0);
        });

        assertEquals(1, state.currentTurn());
        assertEquals(1, state.playPileSize());
        assertEquals(card, state.playPileTop());
        assertEquals(2, state.tableFaceDown().get(0));
    }

    /**
     * Tests that the play pile is removed when a card with rank 10 is played.
     */
    @Test
    void givenRankTen_whenPlayCards_removesPlayPile() {
        // Given
        List<Long> players = List.of(0L, 1L, 2L, 3L);
        final int numCards = players.size() * NUM_PLAYER_CARDS;

        List<PlayingCard> deck = fullDeck.subList(0, numCards);
        PlayingCard card = new PlayingCard(Rank.TEN, Suit.HEARTS);
        deck.addFirst(card);
        Game game = assertDoesNotThrow(() -> {
            return new Game(players, false, deck);
        });

        // When
        assertDoesNotThrow(() -> {
            game.playCardFromFaceUp(0, List.of(card));
        });

        // Then
        UserGameState state = assertDoesNotThrow(() -> {
            return game.getUserGameState(0);
        });

        assertEquals(0, state.currentTurn());
        assertEquals(0, state.playPileSize());
        assertNull(state.playPileTop());
    }

    /**
     * Tests that the play pile is removed when
     * four cards of equal rank are played.
     */
    @Test
    void givenEqualCards_whenPlayCards_removesPlayPile() {
        // Given
        List<Long> players = List.of(0L, 1L, 2L, 3L);
        int numCards = players.size() * NUM_PLAYER_CARDS;

        List<PlayingCard> deck = fullDeck.subList(0, numCards);
        PlayingCard card = new PlayingCard(Rank.THREE, Suit.HEARTS);
        for (int i = 0; i < players.size(); i++) {
            deck.addFirst(card);
        }

        Game game = assertDoesNotThrow(() -> {
            return new Game(players, false, deck);
        });

        // When
        for (int i = 0; i < players.size(); i++) {
            int playerIndex = i;
            assertDoesNotThrow(() -> {
                game.playCardFromFaceUp(playerIndex, List.of(card));
            });
        }

        // Then
        UserGameState state = assertDoesNotThrow(() -> {
            return game.getUserGameState(0);
        });

        assertEquals(players.size() - 1, state.currentTurn());
        assertEquals(0, state.playPileSize());
        assertNull(state.playPileTop());
    }

    /**
     * Tests that an error is thrown when a card lower than the play pile
     * is played for the face up cards.
     */
    @Test
    void givenLowerCard_whenPlayCardFromFaceUp_throwsError() {
        // Given
        List<Long> players = List.of(0L, 1L, 2L, 3L);
        final int numCards = players.size() * NUM_PLAYER_CARDS;

        List<PlayingCard> deck = fullDeck.subList(0, numCards);
        PlayingCard card1 = new PlayingCard(Rank.FIVE, Suit.HEARTS);
        PlayingCard card2 = new PlayingCard(Rank.THREE, Suit.HEARTS);
        deck.addFirst(card1);
        deck.addFirst(card2);

        Game game = assertDoesNotThrow(() -> {
            return new Game(players, false, deck);
        });

        // When
        assertDoesNotThrow(() -> {
            game.playCardFromFaceUp(0, List.of(card1));
        });
        var exception = assertThrows(IllegalArgumentException.class, () -> {
            game.playCardFromFaceUp(1, List.of(card2));
        });

        // Then
        assertEquals("Illegal move", exception.getMessage());
    }

    /**
     * Tests that an the play pile is drawn when a card lower than the play pile
     * is played for the face down cards.
     */
    @Test
    void givenLowerCard_whenPlayCardFromFaceDown_drawsPile() {
        // Given
        List<Long> players = List.of(0L, 1L, 2L, 3L);
        final int numCards = players.size();

        List<PlayingCard> deck = fullDeck.subList(0, numCards);
        PlayingCard card1 = new PlayingCard(Rank.FIVE, Suit.HEARTS);
        PlayingCard card2 = new PlayingCard(Rank.THREE, Suit.HEARTS);
        deck.addFirst(card1);
        deck.addFirst(card2);

        Game game = assertDoesNotThrow(() -> {
            return new Game(players, false, deck);
        });

        // When
        assertDoesNotThrow(() -> {
            game.playCardFromFaceDown(0, 1);
        });
        assertDoesNotThrow(() -> {
            game.playCardFromFaceDown(1, 1);
        });

        // Then
        UserGameState state = assertDoesNotThrow(() -> {
            return game.getUserGameState(1);
        });

        assertEquals(2, state.currentTurn());
        assertEquals(0, state.playPileSize());
        assertNull(state.playPileTop());
        assertEquals(1, state.tableFaceDown().get(1));
        assertEquals(NUM_PLAYER_CARDS - 1, state.cardHand().size());
        assertTrue(state.cardHand().contains(card1));
        assertTrue(state.cardHand().contains(card2));
    }

    /**
     * Tests that an error is thrown when play cards is called
     * when the game is finished.
     */
    @Test
    void givenFinishedGame_whenPlayCards_throwsError() {
        // Given
        List<Long> players = List.of(0L);

        PlayingCard card = new PlayingCard(Rank.TEN, Suit.HEARTS);
        List<PlayingCard> deck = List.of(card);
        Game game = assertDoesNotThrow(() -> {
            return new Game(players, false, deck);
        });
        assertDoesNotThrow(() -> {
            game.playCardFromFaceDown(0, 0);
        });

        // When
        var exception1 = assertThrows(IllegalStateException.class, () -> {
            game.playCardFromFaceDown(0, 0);
        });
        var exception2 = assertThrows(IllegalStateException.class, () -> {
            game.playCardFromFaceUp(0, null);
        });
        var exception3 = assertThrows(IllegalStateException.class, () -> {
            game.playCardFromHand(0, null);
        });
        var exception4 = assertThrows(IllegalStateException.class, () -> {
            game.drawPlayPile(0);
        });

        // Then
        String expected = "Can't play card when game is finished";
        assertEquals(expected, exception1.getMessage());
        assertEquals(expected, exception2.getMessage());
        assertEquals(expected, exception3.getMessage());
        assertEquals(expected, exception4.getMessage());
    }
}
