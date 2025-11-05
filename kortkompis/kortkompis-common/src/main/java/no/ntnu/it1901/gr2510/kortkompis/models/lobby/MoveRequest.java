package no.ntnu.it1901.gr2510.kortkompis.models.lobby;

import java.util.List;

import edu.umd.cs.findbugs.annotations.SuppressFBWarnings;
import no.ntnu.it1901.gr2510.kortkompis.models.card.PlayingCard;

/**
 * The record containing the request for making a move.
 * @param moveType the type of move to make
 * @param cards the list of cards to play.
 * Null if moveType is TABLE_FACE_DOWN or DRAW_PLAY_PILE.
 * @param cardIndex the card index to play if moveType is TABLE_FACE_DOWN.
 */
public record MoveRequest(
    MoveType moveType,
    @SuppressFBWarnings({"EI_EXPOSE_REP"}) List<PlayingCard> cards,
    int cardIndex
) {

}
