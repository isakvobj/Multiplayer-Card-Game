package no.ntnu.it1901.gr2510.kortkompis.models;

import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;



public class PlayingCardTest {

    /**
     * A list of cards of all possible ranks.
     */
    private static ArrayList<PlayingCard> testCards = new ArrayList<>();

    /**
     * A list of all "normal" cards,
     * meaning cards that do not have the rank two or ten.
     */
    private static ArrayList<PlayingCard> testNormalCards = new ArrayList<>();

    /**
     * Initializes the lists of cards.
     */
    @BeforeAll
    private static void initializeCards() {
        for (Rank rank : Rank.values()) {
            PlayingCard c = new PlayingCard(rank, Suit.HEARTS);
            testCards.add(c);
            if (!c.isTwo() && !c.isTen()) {
                testNormalCards.add(c);
            }
        }
    }


    /**
     * Tests that getRank returns the expected rank.
     */
    @Test
    public void testGetRank() {

        for (int i = 0; i < Rank.NUMRANKS; i++) {
            int r = i + 2;
            assertTrue(
                new PlayingCard(Rank.fromValue(r), Suit.HEARTS)
                    .getRank().getValue() == r,
                "The card with rank " + String.valueOf(r)
                    + " should have getRank return " + String.valueOf(r)
            );
        }
    }

    /**
     * Tests that getSuit returns the expected suit.
     */
    @Test
    public void testGetSuit() {
        for (Suit suit : Suit.values()) {
            assertTrue(
                new PlayingCard(Rank.ACE, suit).getSuit() == suit,
                "The card with suit " + suit
                    + " should have getSuit return " + suit
            );
        }
    }

    /**
     * Tests that isTwo returns the expected result.
     */
    @Test
    public void testIsTwo() {
        assertTrue(
            new PlayingCard(Rank.TWO, Suit.HEARTS).isTwo()
        );
        assertTrue(
            testCards.stream()
                .filter(c -> c.getRank() != Rank.TWO)
                .allMatch(c -> !c.isTwo()),
            "Only the number two should have isTwo return true"
        );
    }

    /**
     * Tests that isTen returns the expected result.
     */
    @Test
    public void testIsTen() {
        assertTrue(
            new PlayingCard(Rank.TEN, Suit.HEARTS).isTen()
        );
        assertTrue(
            testCards.stream()
                .filter(c -> c.getRank() != Rank.TEN)
                .allMatch(c -> !c.isTen()),
            "Only the number two should have isTwo return true"
        );
    }


    /**
     * Tests that any card with a rank of ten
     * has greater priority than any card with a rank not equal to two or ten.
     */
    @Test
    public void testTenHasHigherPriorityThanNormalNumbers() {
        assertTrue(
            testNormalCards.stream()
                .allMatch(c -> new PlayingCard(
                    Rank.TEN, Suit.HEARTS)
                        .comparePriority(c) > 0),
            "The priority of ten should be larger than all normal numbers");
    }

    /**
     * Tests that any card with a rank not equal to two or ten
     * has lower priority than a card with a rank of ten.
     */
    @Test
    public void testAllNormalNumbersHaveLowerPriorityThanTen() {
        assertTrue(
            testNormalCards.stream()
                .allMatch(c -> c.comparePriority(new PlayingCard(
                    Rank.TEN, Suit.HEARTS)) < 0),
            "The priority of normal numbers should be lower than ten");
    }

    /**
     * Tests that any card with a rank of two
     * has equal priority to every card.
     */
    @Test
    public void testTwoHasEqualPriorityToAllNumbers() {
        assertTrue(
            testCards.stream()
                .allMatch(c -> c.comparePriority(
                    new PlayingCard(Rank.TWO, Suit.HEARTS)) == 0),
            "Two should be equal to all numbers");
    }

    /**
     * Tests that the priority of any card with a rank not equal to two or ten
     * is compared based on their rank.
     */
    @Test
    public void testNormalNumberPrioritiesAreComparedOnRank() {
        assertTrue(
            testNormalCards.stream()
                .allMatch(c1 -> testNormalCards.stream()
                    .allMatch(c2 ->
                        Integer.signum(c1.comparePriority(c2))
                        == Integer.signum(
                            Integer.compare(c1.getRank().getValue(),
                                c2.getRank().getValue()))
                    )),
            "Normal numbers should be compared based on rank");
    }

    /**
     * Tests that cards with ranks of ten are equal in priority.
     */
    @Test
    public void testTenPriorityIsEqualToTen() {
        assertTrue(
            new PlayingCard(Rank.TEN, Suit.HEARTS)
                .comparePriority(new PlayingCard(
                    Rank.TEN, Suit.SPADES)) == 0,
            "Ten should be equal to ten"
        );
    }
}
