package no.ntnu.it1901.gr2510.kortkompis.game;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonAutoDetect;

import no.ntnu.it1901.gr2510.kortkompis.models.card.PlayingCard;
import no.ntnu.it1901.gr2510.kortkompis.models.card.Rank;
import no.ntnu.it1901.gr2510.kortkompis.models.card.Suit;
import no.ntnu.it1901.gr2510.kortkompis.models.lobby.UserGameState;


@JsonAutoDetect(
    getterVisibility = JsonAutoDetect.Visibility.NONE,
    isGetterVisibility = JsonAutoDetect.Visibility.NONE,
    fieldVisibility = JsonAutoDetect.Visibility.ANY
)
public final class Game {

    /**
     * Number of starting playing cards, face up,
     * face down and in hand per player.
     */
    private static final int NUM_PLAYER_CARDS = 3;

    /**
     * Number of equal playing cards required
     * before the playing pile is removed.
     */
    private static final int NUM_EQUAL = 4;

    /**
     * The current draw pile of the game.
     */
    private List<PlayingCard> drawPile;

    /**
     * The current play pile of the game.
     */
    private List<PlayingCard> playPile;

    /**
     * Number of players in the game.
     */
    private int numPlayers;

    /**
     * The user IDs of the players in the game.
     */
    private List<Long> users;

    /**
     * Card container for each player hand.
     */
    private List<List<PlayingCard>> playerHands;

    /**
     * Card container for face down cards for each player.
     */
    private List<List<PlayingCard>> playerFaceDownCards;

    /**
     * Card container for face up cards for each player.
     */
    private List<List<PlayingCard>> playerFaceUpCards;

    /**
     * The index of the player that has their turn now.
     */
    private int currentTurn;

    /**
     * Empty constructor, required by Jackson.
     */
    public Game() {

    }

    /**
     * Constructs a new game with the inital state.
     * @param users user IDs for the players in the game.
     * @param randomOrder if true, the order of the users will be shuffled.
     * @param deck the inital deck that is used as the draw pile.
     * @throws IllegalArgumentException if deck is empty or number
     * of players is less than one.
     */
    public Game(
        final List<Long> users,
        final boolean randomOrder,
        final List<PlayingCard> deck
    ) {
        if (users.isEmpty()) {
            throw new IllegalArgumentException(
                "Number of players must be at least 1"
            );
        }
        if (deck.isEmpty()) {
            throw new IllegalArgumentException("Deck can't be empty");
        }

        this.users = new ArrayList<>(users);
        this.numPlayers = users.size();
        if (randomOrder) {
            Collections.shuffle(this.users);
        }

        this.drawPile = new ArrayList<>(deck);

        this.playPile = new ArrayList<>();

        this.playerHands = new ArrayList<>();
        this.playerFaceDownCards = new ArrayList<>();
        this.playerFaceUpCards = new ArrayList<>();

        for (int i = 0; i < this.numPlayers; i++) {
            this.playerHands.add(new ArrayList<>());
            this.playerFaceDownCards.add(new ArrayList<>());
            this.playerFaceUpCards.add(new ArrayList<>());
        }

        dealCards();
        currentTurn = 0;
    }

    private static List<PlayingCard> createShuffledDeck() {
        List<PlayingCard> deck = new ArrayList<>();
        for (Rank rank : Rank.values()) {
            for (Suit suit : Suit.values()) {
                deck.add(new PlayingCard(rank, suit));
            }
        }
        Collections.shuffle(deck);

        return deck;
    }

    /**
     * Constructs a new game with a shuffled full deck.
     * @param users user IDs for the players in the game.
     * @param randomOrder if true, the order of the users will be shuffled.
     * @throws IllegalArgumentException if number of players is less than one.
     */
    public Game(final List<Long> users, final boolean randomOrder) {
        this(users, randomOrder, createShuffledDeck());
    }

    /**
     * Plays cards from the hand of the given player.
     * @param userId ID of the player.
     * @param cards the cards the player wants to play.
     * @throws IllegalStateException if it is not the player's turn
     * or if the game is finished.
     * @throws IllegalArgumentException if the move is invalid or illegal.
     */
    public void playCardFromHand(
        final long userId,
        final List<PlayingCard> cards
    ) {
        if (isGameFinished()) {
            throw new IllegalStateException(
                "Can't play card when game is finished"
            );
        }
        if (!users.contains(userId)) {
            throw new IllegalStateException("Invalid user ID");
        }
        int playerIndex = users.indexOf(userId);
        if (playerIndex != currentTurn) {
            throw new IllegalStateException("It is not this player's turn");
        }

        playCards(playerIndex, playerHands.get(playerIndex), cards, false);
    }

    /**
     * Plays cards from the face up cards of the given player.
     * @param userId ID of the player.
     * @param cards the cards the player wants to play
     * @throws IllegalStateException if it is not the player's turn,
     * if the game is finished, or if the player still has cards in hand.
     * @throws IllegalArgumentException if the move is invalid or illegal.
     */
    public void playCardFromFaceUp(
        final long userId,
        final List<PlayingCard> cards
    ) {
        if (isGameFinished()) {
            throw new IllegalStateException(
                "Can't play card when game is finished"
            );
        }
        if (!users.contains(userId)) {
            throw new IllegalStateException("Invalid user ID");
        }
        int playerIndex = users.indexOf(userId);
        if (playerIndex != currentTurn) {
            throw new IllegalStateException("It is not this player's turn");
        }
        if (!playerHands.get(playerIndex).isEmpty()) {
            throw new IllegalStateException("Player hand is not empty");
        }

        playCards(
            playerIndex,
            playerFaceUpCards.get(playerIndex),
            cards,
            false
        );
    }

    /**
     * Plays the card from the face down cards of the given player.
     * @param userId ID of the player.
     * @param cardIndex the index of the card.
     * @throws IllegalStateException if it is not the player's turn,
     * if the game is finished, or if the player still has cards in hand
     * or face up.
     * @throws IllegalArgumentException if the move is invalid or illegal.
     */
    public void playCardFromFaceDown(
        final long userId,
        final int cardIndex
    ) {
        if (isGameFinished()) {
            throw new IllegalStateException(
                "Can't play card when game is finished"
            );
        }
        if (!users.contains(userId)) {
            throw new IllegalStateException("Invalid user ID");
        }
        int playerIndex = users.indexOf(userId);
        if (playerIndex != currentTurn) {
            throw new IllegalStateException("It is not this player's turn");
        }
        if (!playerHands.get(playerIndex).isEmpty()) {
            throw new IllegalStateException("Player hand is not empty");
        }
        if (!playerFaceUpCards.get(playerIndex).isEmpty()) {
            throw new IllegalStateException(
                "Player face up cards is not empty"
            );
        }
        if (cardIndex < 0
         || cardIndex >= playerFaceDownCards.get(playerIndex).size()) {
            throw new IllegalArgumentException("Invalid card index");
        }

        PlayingCard card = playerFaceDownCards
            .get(playerIndex)
            .get(cardIndex);
        playCards(
            playerIndex,
            playerFaceDownCards.get(playerIndex),
            List.of(card),
            true
        );
    }

    /**
     * Draws the entire play pile into the given player's hand.
     * @param userId ID of the player.
     * @throws IllegalStateException if it is not the player's turn,
     * if the game is finished, or the play pile is empty.
     */
    public void drawPlayPile(final long userId) {
        if (isGameFinished()) {
            throw new IllegalStateException(
                "Can't play card when game is finished"
            );
        }
        if (!users.contains(userId)) {
            throw new IllegalStateException("Invalid user ID");
        }
        int playerIndex = users.indexOf(userId);
        if (playerIndex != currentTurn) {
            throw new IllegalStateException("It is not this player's turn");
        }

        if (playPile.isEmpty()) {
            throw new IllegalStateException(
                "Illegal move, play pile is empty"
            );
        }
        while (!playPile.isEmpty()) {
            playerHands.get(playerIndex).add(playPile.removeLast());
        }
        updateTurn();
    }

    /**
     * Returns the state of the game from the perspective of the give player.
     * @param userId ID of the player.
     * @return the current state of the game.
     * @throws IllegalArgumentException if the player ID is invalid.
     */
    public UserGameState getUserGameState(final long userId) {
        if (!users.contains(userId)) {
            throw new IllegalStateException("Invalid user ID");
        }
        int playerIndex = users.indexOf(userId);

        List<Long> turnOrder = new ArrayList<>();
        List<Integer> relativeFaceDownNum = new ArrayList<>();
        List<Integer> relativeHandSizes = new ArrayList<>();
        List<List<PlayingCard>> relativeFaceUpCards = new ArrayList<>();

        for (int i = 0; i < numPlayers; i++) {
            int currentIndex = (playerIndex + i) % numPlayers;

            turnOrder.add(users.get(currentIndex));
            relativeFaceDownNum
                .add(playerFaceDownCards.get(currentIndex).size());
            relativeHandSizes
                .add(playerHands.get(currentIndex).size());
            relativeFaceUpCards
                .add(playerFaceUpCards.get(currentIndex));
        }

        PlayingCard playPileTop = null;
        if (playPile.size() > 0) {
            playPileTop = playPile.getLast();
        }

        return new UserGameState(
            currentTurn,
            turnOrder,
            drawPile.size(),
            playPile.size(),
            playPileTop,
            relativeFaceDownNum,
            relativeFaceUpCards,
            relativeHandSizes,
            playerHands.get(playerIndex)
        );
    }

    /**
     * Checks if the game is finished.
     * @return true if game is finished.
     */
    public boolean isGameFinished() {
        return currentTurn == -1;
    }

    private void dealCards() {
        // Deal face down cards
        for (int j = 0; j < NUM_PLAYER_CARDS; j++) {
            for (int i = 0; i < this.numPlayers; i++) {
                if (drawPile.size() > 0) {
                    this.playerFaceDownCards
                        .get(i)
                        .add(drawPile.removeLast());
                }
            }
        }

        // Deal face up cards
        for (int j = 0; j < NUM_PLAYER_CARDS; j++) {
            for (int i = 0; i < this.numPlayers; i++) {
                if (drawPile.size() > 0) {
                    this.playerFaceUpCards
                        .get(i)
                        .add(drawPile.removeLast());
                }
            }
        }

        // Deal hand cards
        for (int j = 0; j < NUM_PLAYER_CARDS; j++) {
            for (int i = 0; i < this.numPlayers; i++) {
                if (drawPile.size() > 0) {
                    this.playerHands
                        .get(i)
                        .add(drawPile.removeLast());
                }
            }
        }
    }

    private void playCards(
        final int playerIndex,
        final List<PlayingCard> source,
        final List<PlayingCard> cardsPlayed,
        final boolean allowDrawCards
    ) {

        if (cardsPlayed.isEmpty()) {
            throw new IllegalArgumentException(
                "List of cards to play is empty"
            );
        }

        // Checks if the cards are contained in the source
        List<PlayingCard> sourceCopy = new ArrayList<>(source);
        for (PlayingCard card : cardsPlayed) {
            if (!sourceCopy.contains(card)) {
                throw new IllegalArgumentException(
                    "Player does not have the cards"
                );
            }
            sourceCopy.remove(card);
        }

        // Check that all card ranks are equal
        Rank cardsRank = cardsPlayed.get(0).getRank();
        for (PlayingCard card : cardsPlayed) {
            if (card.getRank() != cardsRank) {
                throw new IllegalArgumentException("Card ranks are not equal");
            }
        }

        // Check if move is legal
        boolean drawCards = false;
        if (!playPile.isEmpty()
         && cardsPlayed.get(0).comparePriority(playPile.getLast()) == -1) {
            if (!allowDrawCards) {
                throw new IllegalArgumentException("Illegal move");
            }
            drawCards = true;
        }


        // Add cards to play pile, and remove from source
        for (PlayingCard card : cardsPlayed) {
            playPile.add(card);
            source.remove(card);
        }

        if (drawCards) {
            drawPlayPile(users.get(playerIndex));
            return;
        }

        // Fill player hand with new cards
        fillHand(playerIndex);

        if (lastEqual() || cardsRank == Rank.TEN) {
            // Remove all cards from play pile,
            // and only update turn if player is finished
            playPile = new ArrayList<>();
            if (playerFinished(playerIndex)) {
                updateTurn();
            }
        } else {
            updateTurn();
        }
    }

    private void updateTurn() {
        boolean gameFinished = true;
        for (int i = 0; i < numPlayers; i++) {
            if (!playerFinished(i)) {
                gameFinished = false;
            }
        }
        if (gameFinished) {
            currentTurn = -1;
            return;
        }

        do {
            currentTurn = (currentTurn + 1) % numPlayers;
        } while (playerFinished(currentTurn));
    }

    private boolean lastEqual() {
        if (playPile.size() < NUM_EQUAL) {
            return false;
        }

        int playPileSize = playPile.size();
        Rank lastRank = playPile.getLast().getRank();
        for (int i = 0; i < NUM_EQUAL; i++) {
            if (playPile.get(playPileSize - 1 - i).getRank() != lastRank) {
                return false;
            }
        }

        return true;
    }

    private boolean playerFinished(final int playerIndex) {
        if (!playerHands.get(playerIndex).isEmpty()) {
            return false;
        }
        if (!playerFaceUpCards.get(playerIndex).isEmpty()) {
            return false;
        }
        if (!playerFaceDownCards.get(playerIndex).isEmpty()) {
            return false;
        }

        return true;
    }

    private void fillHand(final int playerIndex) {
        while (playerHands.get(playerIndex).size() < NUM_PLAYER_CARDS) {
            if (drawPile.isEmpty()) {
                break;
            }
            playerHands.get(playerIndex).add(drawPile.removeLast());
        }
    }
}
