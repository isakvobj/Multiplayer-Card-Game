package no.ntnu.it1901.gr2510.kortkompis.cards;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.lang.reflect.Method;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import javafx.scene.image.ImageView;
import no.ntnu.it1901.gr2510.kortkompis.models.card.PlayingCard;
import no.ntnu.it1901.gr2510.kortkompis.models.card.Rank;
import no.ntnu.it1901.gr2510.kortkompis.models.card.Suit;

/**
 * Unit tests for the {@link CardImageLoader} class.
 */
public class CardImageLoaderTest {

    /**
     * Field for a new {@link CardImageLoader}.
     */
    private CardImageLoader loader;

    /**
     * Field for a new testing rank number.
     */
    private static final Rank TEST_RANK = Rank.TEN;

    /**
     * Expected row index for HEARTS suit in the sprite sheet.
     */
    private static final int EXPECTED_ROW_HEARTS = 1;

    /**
     * Expected row index for DIAMONDS suit in the sprite sheet.
     */
    private static final int EXPECTED_ROW_DIAMONDS = 3;

    /**
     * Expected row index for SPADES suit in the sprite sheet.
     */
    private static final int EXPECTED_ROW_SPADES = 0;

    /**
     * Expected row index for CLUBS suit in the sprite sheet.
     */
    private static final int EXPECTED_ROW_CLUBS = 2;

    /**
     * Expected column index for KING rank in the sprite sheet.
     */
    private static final int EXPECTED_COLUMN_KING = 12;

    /**
     * Initializes a new {@link CardImageLoader} before each test.
     */
    @BeforeEach
    void setUp() {
        loader = new CardImageLoader();
    }

    /**
     * Tests that the {@link CardImageLoader} constructor
     * loads without throwing exceptions.
     */
    @Test
    void givenValidResource_whenCreateCardImageLoader_shouldNotThrow() {
        // When / Then
        loader = assertDoesNotThrow(() -> new CardImageLoader());
    }

    /**
     * Tests that {@link CardImageLoader#getCardBack()}
     * returns a non-null {@link ImageView}.
     */
    @Test
    void givenCardImageLoader_whenGetCardBack_shouldReturnImageView() {
        // When
        ImageView cardBack = assertDoesNotThrow(() -> loader.getCardBack());

        // Then
        assertNotNull(cardBack);
        assertNotNull(cardBack.getImage());
    }

    /**
     * Tests that {@link CardImageLoader#getCardImage(PlayingCard)}
     * returns a non-null {@link ImageView} for a valid card.
     */
    @Test
    void givenValidPlayingCard_whenGetCardImage_shouldReturnImageView() {
        // Given
        PlayingCard validCard = new PlayingCard(TEST_RANK, Suit.HEARTS);

        // When
        ImageView imageView = assertDoesNotThrow(
            () -> loader.getCardImage(validCard));

        // Then
        assertNotNull(imageView);
        assertNotNull(imageView.getImage());
    }

    /**
     * Tests the private method getRowForSuit using reflection.
     */
    @Test
    void givenAllSuits_whenGetRowForSuit_shouldReturnCorrectRow()
        throws Exception {
        // Given
        Method method = CardImageLoader.class.getDeclaredMethod(
            "getRowForSuit", Suit.class);
        method.setAccessible(true);

        // When / Then
        assertEquals(EXPECTED_ROW_CLUBS, method.invoke(loader, Suit.CLUBS));
        assertEquals(EXPECTED_ROW_SPADES, method.invoke(loader, Suit.SPADES));
        assertEquals(EXPECTED_ROW_HEARTS, method.invoke(loader, Suit.HEARTS));
        assertEquals(EXPECTED_ROW_DIAMONDS,
        method.invoke(loader, Suit.DIAMONDS));
    }

    /**
     * Tests that getRowForSuit throws exception for invalid input.
     */
    @Test
    void givenInvalidSuit_whenGetRowForSuit_shouldThrowException()
        throws Exception {
        // Given
        Method method = CardImageLoader.class.getDeclaredMethod(
            "getRowForSuit", Suit.class);
        method.setAccessible(true);

        // When / Then
        Exception ex = assertThrows(Exception.class,
        () -> method.invoke(loader, (Suit) null));
        assertTrue(ex.getCause() instanceof IllegalArgumentException);
    }

    /**
     * Tests the private method getColumnForRank using reflection.
     */
    @Test
    void givenValidRank_whenGetColumnForRank_shouldReturnCorrectColumn()
        throws Exception {
        // Given
        Method method = CardImageLoader.class.getDeclaredMethod(
            "getColumnForRank", Rank.class);
        method.setAccessible(true);

        // When / Then
        assertEquals(1, method.invoke(loader, Rank.TWO));
        assertEquals(0, method.invoke(loader, Rank.ACE));
        assertEquals(EXPECTED_COLUMN_KING, method.invoke(loader, Rank.KING));
    }

    /**
     * Tests that getColumnForRank throws exception for invalid rank.
     */
    @Test
    void givenInvalidRank_whenGetColumnForRank_shouldThrowException()
        throws Exception {
        // Given
        Method method = CardImageLoader.class.getDeclaredMethod(
            "getColumnForRank", Rank.class);
        method.setAccessible(true);

        // When / Then
        Exception ex = assertThrows(Exception.class,
        () -> method.invoke(loader, (Rank) null));
        assertTrue(ex.getCause() instanceof IllegalArgumentException);
    }
}
