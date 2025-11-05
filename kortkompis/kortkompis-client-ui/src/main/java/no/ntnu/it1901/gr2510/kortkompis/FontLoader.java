package no.ntnu.it1901.gr2510.kortkompis;

import javafx.scene.text.Font;
import java.io.InputStream;

public final class FontLoader {

    private FontLoader() {
    }

    /**
     * The Star Crush font.
     * Is null until it is loaded for the first time.
     * @see https://www.1001fonts.com/star-crush-font.html
     */
    private static Font starCrush;

    /**
     * A getter method to get the star crush font.
     * @param size the size of the font
     * @return the Star Crush {@link Font}
     * if the loading worked, or else the system font
     */
    public static Font getStarCrush(final double size) {
        if (starCrush == null) {
            try (InputStream in = FontLoader.class.getResourceAsStream(
                    "./fonts/StarCrush.ttf")) {
                if (in != null) {
                    starCrush = Font.loadFont(in, size);
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
            if (starCrush == null) {
                starCrush = Font.font("System", size);
            }
        }
        return Font.font(starCrush.getFamily(), size);
    }
}
