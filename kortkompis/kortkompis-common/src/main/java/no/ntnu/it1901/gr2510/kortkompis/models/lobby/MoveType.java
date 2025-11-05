package no.ntnu.it1901.gr2510.kortkompis.models.lobby;

public enum MoveType {
    /**
     * Play a move from the cards in the player hand.
     */
    HAND,
    /**
     * Play a move from the face up cards on the table.
     */
    TABLE_FACE_UP,
    /**
     * Play a move from the face down cards on the table.
     */
    TABLE_FACE_DOWN,
    /**
     * Draw the play pile.
     */
    DRAW_PLAY_PILE
}
