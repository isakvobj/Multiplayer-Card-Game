package kortkompis;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.nio.file.Path;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import no.ntnu.it1901.gr2510.kortkompis.LoginHandler;
import no.ntnu.it1901.gr2510.kortkompis.UserData;

public class LoginHandlerTest {

    @Test
    void testLogin(@TempDir Path tempDir) {
        Path dataFilePath = tempDir.resolve("user_data.json");
        LoginHandler loginHandler = assertDoesNotThrow(() -> {
            return new LoginHandler(dataFilePath.toFile());
        });

        String testUsername = "user1";
        String testPassword = "01234";

        assertThrows(IllegalArgumentException.class, () -> {
            loginHandler.login(testUsername, testPassword);
        });

        assertDoesNotThrow(() -> {
            loginHandler.newUser(testUsername, testPassword, testPassword);
        });

        UserData userData = assertDoesNotThrow(() -> {
            return loginHandler.login(testUsername, testPassword);
        });
        assertEquals(userData.getUsername(), testUsername);
        assertEquals(userData.getPassword(), testPassword);
    }
    
    @Test
    void testNewUser(@TempDir Path tempDir) {
        Path dataFilePath = tempDir.resolve("user_data.json");
        LoginHandler loginHandler = assertDoesNotThrow(() -> {
            return new LoginHandler(dataFilePath.toFile());
        });

        String validUsername = "user_1";
        String validPassword = "01234abc";

        // Test invalid usernames
        assertThrows(IllegalArgumentException.class, () -> {
            loginHandler.newUser("", validPassword, validPassword);
        });
        assertThrows(IllegalArgumentException.class, () -> {
            loginHandler.newUser("test test", validPassword, validPassword);
        });
        assertThrows(IllegalArgumentException.class, () -> {
            loginHandler.newUser("test!", validPassword, validPassword);
        });

        // Test invalid password
        assertThrows(IllegalArgumentException.class, () -> {
            loginHandler.newUser(validPassword, "", "");
        });
        assertThrows(IllegalArgumentException.class, () -> {
            loginHandler.newUser(validPassword, validPassword, "test");
        });

        // Test duplicate username
        assertDoesNotThrow(() -> {
            loginHandler.newUser(validUsername, validPassword, validPassword);
        });
        assertThrows(IllegalArgumentException.class, () -> {
            loginHandler.newUser(validUsername, validPassword, validPassword);
        });
    }

}
