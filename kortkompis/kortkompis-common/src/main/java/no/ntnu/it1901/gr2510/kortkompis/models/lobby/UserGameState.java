package no.ntnu.it1901.gr2510.kortkompis.models.lobby;

import java.util.ArrayList;
import java.util.List;

import no.ntnu.it1901.gr2510.kortkompis.models.card.PlayingCard;

/**
 * A record containing the game state fields for each player.
 * @param currentTurn a players turn represented by an int
 * @param turnOrder the order of the turns
 * @param drawPileSize size of the draw pile
 * @param playPileSize the size of the playing pile
 * @param playPileTop top card of the play pile
 * @param tableFaceDown number of table face down cards for each player
 * @param tableFaceUp the table face-up cards for each player
 * @param handSizes the number of cards in opponents hands
 * @param cardHand this players hand
*/
public final record UserGameState(
    int currentTurn,
    List<Long> turnOrder,
    int drawPileSize,
    int playPileSize,
    PlayingCard playPileTop,
    List<Integer> tableFaceDown,
    List<List<PlayingCard>> tableFaceUp,
    List<Integer> handSizes,
    List<PlayingCard> cardHand) {

    /**
     * Construct a new user game state.
     * @param currentTurn a players turn represented by an int
     * @param turnOrder the order of the turns
     * @param drawPileSize size of the draw pile
     * @param playPileSize the size of the playing pile
     * @param playPileTop top card of the play pile
     * @param tableFaceDown number of table face down cards for each player
     * @param tableFaceUp the table face-up cards for each player
     * @param handSizes the number of cards in opponents hands
     * @param cardHand this players hand
    */
    public UserGameState {
        turnOrder = new ArrayList<>(turnOrder);
        tableFaceDown = new ArrayList<>(tableFaceDown);
        tableFaceUp = new ArrayList<>(tableFaceUp);
        handSizes = new ArrayList<>(handSizes);
        cardHand = new ArrayList<>(cardHand);
    }

    /**
     * The order of turns.
     */
    public List<Long> turnOrder() {
        return new ArrayList<>(turnOrder);
    }

    /**
     * Number of table face down cards for each player.
     */
    public List<Integer> tableFaceDown() {
        return new ArrayList<>(tableFaceDown);
    }

    /**
     * The table face-up cards for each player.
     */
    public List<List<PlayingCard>> tableFaceUp() {
        return new ArrayList<>(tableFaceUp);
    }

    /**
     * The number of cards in opponents hands.
     */
    public List<Integer> handSizes() {
        return new ArrayList<>(handSizes);
    }

    /**
     * This players hand.
     */
    public List<PlayingCard> cardHand() {
        return new ArrayList<>(cardHand);
    }
}
