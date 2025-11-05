package no.ntnu.it1901.gr2510.kortkompis;

import javafx.scene.text.Font;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.lang.reflect.Constructor;


public class FontLoaderTest {
    @Test
    void testGetStarCrushLoadsFontOrFallback() {
        final int fontSize = 14;
        Font font = FontLoader.getStarCrush(fontSize);
        assertNotNull(font, "Font should never be null");
        assertTrue(font.getSize() == fontSize,
            "Font size should match request");
        assertNotNull(font.getFamily(), "Font should have a family name");
    }

    @Test
    void testSubsequentCallUsesCachedFont() {
        final int firstFontSize = 12;
        final int secondFontSize = 20;
        Font first = FontLoader.getStarCrush(firstFontSize);
        Font second = FontLoader.getStarCrush(secondFontSize);

        assertEquals(first.getFamily(), second.getFamily(),
                "Font family should remain consistent between calls");
        assertEquals(secondFontSize, second.getSize(),
                "Second call should return requested size");
    }

    @Test
    void testPrivateConstructor() throws Exception {
        Constructor<FontLoader> constructor =
            FontLoader.class.getDeclaredConstructor();
        assertTrue(
            java.lang.reflect.Modifier.isPrivate(constructor.getModifiers()),
            "Constructor must be private");
    }
}
