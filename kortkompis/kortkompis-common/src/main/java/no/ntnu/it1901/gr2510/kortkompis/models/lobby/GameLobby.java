package no.ntnu.it1901.gr2510.kortkompis.models.lobby;

import edu.umd.cs.findbugs.annotations.SuppressFBWarnings;

import java.util.List;

public record GameLobby(
    long id,
    GameLobbyState state,
    User owner,
    @SuppressFBWarnings({"EI_EXPOSE_REP"}) List<User> users
) {
}
