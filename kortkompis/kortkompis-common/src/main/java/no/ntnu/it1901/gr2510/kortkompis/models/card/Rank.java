package no.ntnu.it1901.gr2510.kortkompis.models.card;

public enum Rank {
    /**
     * The rank of two/2.
     */
    TWO(2),

    /**
     * The rank of three/3.
     */
    THREE(3),

    /**
     * The rank of four/4.
     */
    FOUR(4),

    /**
     * The rank of five/5.
     */
    FIVE(5),

    /**
     * The rank of six/6.
     */
    SIX(6),

    /**
     * The rank of seven/7.
     */
    SEVEN(7),

    /**
     * The rank of eight/8.
     */
    EIGHT(8),

    /**
     * The rank of nine/9.
     */
    NINE(9),

    /**
     * The rank of ten/10.
     */
    TEN(10),

    /**
     * The rank of a jack.
     */
    JACK(11),

    /**
     * The rank of a queen.
     */
    QUEEN(12),

    /**
     * The rank of a king.
     */
    KING(13),

    /**
     * The rank of an ace.
     */
    ACE(14);

    /**
     * The value of a rank enum.
     */
    private final int value;

    /**
     * The number of different ranks.
     */
    public static final int NUMRANKS = Rank.values().length;

    /**
     * The constructor for each rank enum,
     * which sets their value.
     * @param value the value of the rank
     */
    Rank(final int value) {
        this.value = value;
    }

    /**
     * Returns the value of a rank enum.
     * @return the value of a rank enum
     */
    public int getValue() {
        return value;
    }

    /**
     * Finds the corresponding Rank of an int value.
     * @param value the value of the Rank
     * @return the Rank with the correct value
     * @throws IllegalArgumentException if an incorrect value
     * is provided
     */
    public static Rank fromValue(final int value) {
        for (Rank rank : Rank.values()) {
            if (rank.value == value) {
                return rank;
            }
        }
        throw new IllegalArgumentException("Invalid rank value: " + value);
    }
}
