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

    /** The width of each card in the spritesheet. */
    private static final int CARD_READ_WIDTH = 40;

    /** The height of each card in the spritesheet. */
    private static final int CARD_READ_HEIGHT = 60;

    /** The horisontal gap between each card in the spritesheet. */
    private static final int CARD_READ_X_GAP = 24;

    /** The vertical gap between each card in the spritesheet. */
    private static final int CARD_READ_Y_GAP = 4;

    /** Field for index of diamonds row in the spritesheet. */
    private static final int INDEXOFDIAMONDS = 3;

    /** Field for index of hearts row in the spritesheet. */
    private static final int INDEXOFHEARTS = 1;

    /** Field for index of spades row in the spritesheet. */
    private static final int INDEXOFSPADES = 0;

    /** Field for index of clubs row in the spritesheet. */
    private static final int INDEXOFCLUBS = 2;

    /** Field for rank of ace. */
    private static final int RANKOFACE = 14;

    /** Field for number of ranks. */
    private static final int NUM_RANKS = 13;

    /** Field for number of suits. */
    private static final int NUM_SUITS = 4;

    /** The scaling factor between read card and generated. */
    private static final int SCALE = 2;

    /** The width of the generated card. */
    public static final int CARD_WIDTH = CARD_READ_WIDTH * SCALE;

    /** The height of the generated card. */
    public static final int CARD_HEIGHT = CARD_READ_HEIGHT * SCALE;


    /**
     * Creates a new {@code CardImageLoader} and loads
     * the full deck image from the resources folder.
     */
    public CardImageLoader() {
        this.fullDeck = new Image(getClass().getResourceAsStream(
            "card_deck.png"));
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

        int x = col * (CARD_READ_WIDTH + CARD_READ_X_GAP);
        int y = row * (CARD_READ_HEIGHT + CARD_READ_Y_GAP);

        WritableImage cardImage = new WritableImage(
            fullDeck.getPixelReader(),
            x, y, CARD_READ_WIDTH, CARD_READ_HEIGHT
        );

        ImageView cardView = new ImageView(cardImage);
        cardView.setScaleX(SCALE);
        cardView.setScaleY(SCALE);

        return cardView;
    }

    /**
     * Returns an {@link ImageView} of the back side of a playing card.
     *
     * @return an {@link ImageView} of the card back
     */
    public ImageView getCardBack() {

        int x = NUM_RANKS * (CARD_READ_WIDTH + CARD_READ_X_GAP);
        int y = (NUM_SUITS - 1) * (CARD_READ_HEIGHT + CARD_READ_Y_GAP);

        WritableImage cardImage = new WritableImage(
            fullDeck.getPixelReader(),
            x, y, CARD_READ_WIDTH, CARD_READ_HEIGHT
        );

        ImageView backView = new ImageView(cardImage);
        backView.setScaleX(SCALE);
        backView.setScaleY(SCALE);

        return backView;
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
