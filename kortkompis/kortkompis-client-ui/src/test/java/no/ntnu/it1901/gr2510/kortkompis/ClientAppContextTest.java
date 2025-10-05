package no.ntnu.it1901.gr2510.kortkompis;

import static org.junit.jupiter.api.Assertions.assertNotNull;

import org.junit.jupiter.api.Test;

public class ClientAppContextTest {

    @Test
    void testGetInstance() {
        assertNotNull(ClientAppContext.getInstance());
    }

    @Test
    void testGetLoginHandler() {
        assertNotNull(ClientAppContext.getInstance().getLoginHandler());
    }
}
