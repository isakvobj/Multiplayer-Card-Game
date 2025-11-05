package no.ntnu.it1901.gr2510.kortkompis.models.card;

import java.util.Objects;

import com.fasterxml.jackson.annotation.JsonAutoDetect;
import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;

@JsonAutoDetect(
    getterVisibility = JsonAutoDetect.Visibility.NONE,
    isGetterVisibility = JsonAutoDetect.Visibility.NONE,
    fieldVisibility = JsonAutoDetect.Visibility.ANY
)
public final class PlayingCard {

    /**
     * The rank of a card, value in the range [2, 14],
     * where 11, 12 and 13 represent jacks, queens and kings,
     * and 14 represents aces.
     */
    private final Rank rank;

    /**
     * The suit of the card, one of four valid suits
     * "HEARTS", "CLUBS", "SPADES" and "DIAMONDS".
     */
    private final Suit suit;


    /**
     * Constructs new PlayingCard with the provided rank and suit.
     * @param rank The rank of the card
     * @param suit The suit of the card
     */
    @JsonCreator
    public PlayingCard(
        @JsonProperty("rank") final Rank rank,
        @JsonProperty("suit") final Suit suit
    ) {
        this.rank = rank;
        this.suit = suit;
    }


    /**
     * Get function for the cards rank.
     * @return the cards rank
     */
    public Rank getRank() {
        return rank;
    }


    /**
     * Get function for the cards suit.
     * @return the cards suit
     */
    public Suit getSuit() {
        return suit;
    }


    /**
     * Function that checks whether the card is ten or not.
     * @return <code>false</code> if the cards rank is not ten,
     * <code>true</code> if it is
     */
    public boolean isTen() {
        return rank == Rank.TEN;
    }


    /**
     * Function that checks whether the card is two or not.
     * @return <code>false</code> if the cards rank is not two,
     * <code>true</code> if it is
     */
    public boolean isTwo() {
        return rank == Rank.TWO;
    }


    /**
     * Compares this cards priority with another card.
     * Return -1 if this card can not be played on the other card,
     * 1 if this card can be played on the other card
     * and 0 if they both can be played on each other.
     * @param otherCard the card to compare <code>this</code> to
     * @return -1 if this card can not be played on the other card,
     * 1 if this card can be played on the other card
     * and 0 if they both can be played on each other.
     */
    public int comparePriority(final PlayingCard otherCard) {
        if (this.isTwo() || otherCard.isTwo()) {
            return 0;
        }
        if (this.isTen() && !otherCard.isTen()) {
            return 1;
        }
        if (!this.isTen() && otherCard.isTen()) {
            return -1;
        }
        return Integer.signum(Integer.compare(
            this.getRank().getValue(), otherCard.getRank().getValue()));
    }

    @Override
    public int hashCode() {
        return Objects.hash(rank, suit);
    }

    @Override
    public boolean equals(final Object other) {
        if (other == null || getClass() != other.getClass()) {
            return false;
        }

        PlayingCard otherCard = (PlayingCard) other;
        return rank == otherCard.rank && suit == otherCard.suit;
    }
}
