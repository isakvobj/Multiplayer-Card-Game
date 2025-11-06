package no.ntnu.it1901.gr2510.kortkompis;

import static org.junit.jupiter.api.Assertions.assertNotNull;

import org.junit.jupiter.api.Test;

public class ClientAppContextTest {

    /**
     * Tests that {@link ClientAppContext#getInstance()} returns
     * a non-null instance.
     */
    @Test
    void testGetInstance() {
        assertNotNull(ClientAppContext.getInstance());
    }

    /**
     * Tests that {@link ClientAppContext#getClientHandler()} returns
     * a non-null {@link no.ntnu.it1901.gr2510.kortkompis.ClientHandler}.
     */
    @Test
    void testGetClientHandler() {
        assertNotNull(ClientAppContext.getInstance().getClientHandler());
    }
}
