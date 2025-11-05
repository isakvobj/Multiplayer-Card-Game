package no.ntnu.it1901.gr2510.kortkompis.cards;

import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.image.WritableImage;
import no.ntnu.it1901.gr2510.kortkompis.models.card.PlayingCard;
import no.ntnu.it1901.gr2510.kortkompis.models.card.Rank;
import no.ntnu.it1901.gr2510.kortkompis.models.card.Suit;

/**
 * This class is responsible for loading and extracting images of
 * individual playing cards from a full deck image file.
 */
public class CardImageLoader {
    /** Image containing all playing cards in a single deck. */
    private Image fullDeck;

    /** The width of each card. */
    private static final int CARD_WIDTH = 50;

    /** The height of each card. */
    private static final int CARD_HEIGHT = 70;

    /** Field for index of diamonds row in the spritesheet. */
    private static final int INDEXOFDIAMONDS = 2;

    /** Field for index of hearts row in the spritesheet. */
    private static final int INDEXOFHEARTS = 1;

    /** Field for index of spades row in the spritesheet. */
    private static final int INDEXOFSPADES = 3;

    /** Field for index of clubs row in the spritesheet. */
    private static final int INDEXOFCLUBS = 4;

    /** Field for rank of ace. */
    private static final int RANKOFACE = 14;



    /**
     * Creates a new {@code CardImageLoader} and loads
     * the full deck image from the resources folder.
     */
    public CardImageLoader() {
        this.fullDeck = new Image(getClass().getResourceAsStream(
            "New_Deck.png"));
    }

    /**
     * Returns an {@link ImageView} of a specific playing card.
     *
     * @param card the {@link PlayingCard} to get the image for
     * @return an {@link ImageView} containing the
     * cropped image of the specified card
     * @throws IllegalArgumentException if the card is null,
     * or if the card's suit or rank is invalid
     */
    public ImageView getCardImage(final PlayingCard card) {
        int row = getRowForSuit(card.getSuit());
        int col = getColumnForRank(card.getRank());

        int x = col * CARD_WIDTH;
        int y = row * CARD_HEIGHT;

        WritableImage cardImage = new WritableImage(
            fullDeck.getPixelReader(),
            x, y, CARD_WIDTH, CARD_HEIGHT
        );

        return new ImageView(cardImage);
    }

    /**
     * Returns an {@link ImageView} of the back side of a playing card.
     *
     * @return an {@link ImageView} of the card back
     */
    public ImageView getCardBack() {

        int x = 2 * CARD_WIDTH;
        int y = 0;

        WritableImage cardImage = new WritableImage(
            fullDeck.getPixelReader(),
            x, y, CARD_WIDTH, CARD_HEIGHT
        );

        return new ImageView(cardImage);
    }

    /**
     * Returns the row index to a given suit.
     *
     * @param suit the suit
     * @return the row index for the given suit
     * @throws IllegalArgumentException if the suit is invalid
     */
    private int getRowForSuit(final Suit suit) {
        if (suit == null) {
            throw new IllegalArgumentException("Suit cannot be null");
        }
        switch (suit) {
            case CLUBS:
                return INDEXOFCLUBS;
            case SPADES:
                return INDEXOFSPADES;
            case HEARTS:
                return INDEXOFHEARTS;
            case DIAMONDS:
                return INDEXOFDIAMONDS;
            default:
                throw new IllegalArgumentException("Invalid suit: " + suit);
        }
    }

    /**
     * Returns the column index to a given rank.
     *
     * @param rank the rank of the card
     * @return the column index for the given rank
     * @throws IllegalArgumentException if the rank is outside the range 2–14
     */
    private int getColumnForRank(final Rank rank) {
        if (rank == null) {
            throw new IllegalArgumentException("Rank cannot be null");
        }
        if (rank.getValue() > RANKOFACE || rank.getValue() < 2) {
            throw new IllegalArgumentException("Invalid rank: " + rank);
        }
        if (rank == Rank.ACE) {
            return 0;
        }
        return rank.getValue() - 1;
    }
}
