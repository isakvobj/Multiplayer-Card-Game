package no.ntnu.it1901.gr2510.kortkompis.server.persistence.converters;

import java.io.IOException;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;
import no.ntnu.it1901.gr2510.kortkompis.game.Game;

@Converter(autoApply = true)
public final class GameJsonConverter
    implements AttributeConverter<Game, String> {

    /**
     * Jackson Object Mapper used to serialize and deserialize the Game.
     */
    private static final ObjectMapper OBJECT_MAPPER = new ObjectMapper();

    @Override
    public String convertToDatabaseColumn(final Game game) {
        if (game == null) {
            return null;
        }
        try {
            return OBJECT_MAPPER.writeValueAsString(game);
        } catch (JsonProcessingException ex) {
            ex.printStackTrace();
            return null;
        }
    }

    @Override
    public Game convertToEntityAttribute(final String column) {
        if (column == null) {
            return null;
        }
        try {
            return OBJECT_MAPPER.readValue(column, Game.class);
        } catch (IOException ex) {
            ex.printStackTrace();
            return null;
        }
    }
}
