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
     * Tests that {@link ClientAppContext#getLoginHandler()} returns
     * a non-null {@link no.ntnu.it1901.gr2510.kortkompis.auth.LoginHandler}.
     */
    @Test
    void testGetLoginHandler() {
        assertNotNull(ClientAppContext.getInstance().getLoginHandler());
    }
}
