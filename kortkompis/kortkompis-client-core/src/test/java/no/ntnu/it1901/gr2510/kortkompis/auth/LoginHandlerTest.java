package no.ntnu.it1901.gr2510.kortkompis.auth;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.verify;

import no.ntnu.it1901.gr2510.kortkompis.models.UserData;
import no.ntnu.it1901.gr2510.kortkompis.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
public class LoginHandlerTest {
    private static final String TEST_USERNAME = "user1";
    private static final String TEST_PASSWORD = "01234";

    @Test
    void givenNonExistentUser_whenLogin_throwsError(@Mock UserRepository userRepository) {
        // Given
        LoginHandler loginHandler = assertDoesNotThrow(() -> new LoginHandler(userRepository));

        // When
        var exception = assertThrows(IllegalArgumentException.class, () -> {
            loginHandler.login(TEST_USERNAME, TEST_PASSWORD);
        });

        // Then
        assertEquals("Invalid username", exception.getMessage());
        verify(userRepository).getUser(TEST_USERNAME);
    }

    @Test
    void givenExistingUser_whenLogin_succeeds(@Mock UserRepository userRepository) {
        // Given
        LoginHandler loginHandler = assertDoesNotThrow(() -> new LoginHandler(userRepository));
        lenient().when(userRepository.getUser(TEST_USERNAME)).thenReturn(new UserData(TEST_USERNAME, TEST_PASSWORD));

        // When
        var userData = assertDoesNotThrow(() -> loginHandler.login(TEST_USERNAME, TEST_PASSWORD));

        // Then
        assertEquals(TEST_USERNAME, userData.getUsername());
        assertEquals(TEST_PASSWORD, userData.getPassword());

        verify(userRepository).getUser(TEST_USERNAME);
    }

    @Test
    void givenValidCredentials_whenRegister_succeeds(@Mock UserRepository userRepository) {
        // Given
        LoginHandler loginHandler = assertDoesNotThrow(() -> new LoginHandler(userRepository));

        // When
        assertDoesNotThrow(() -> {
            loginHandler.newUser(TEST_USERNAME, TEST_PASSWORD, TEST_PASSWORD);
        });

        // Then
        var expectedUser = new UserData(TEST_USERNAME, TEST_PASSWORD);
        assertDoesNotThrow(() -> {
            verify(userRepository).createUser(expectedUser);
        });
    }

    @ParameterizedTest
    @ValueSource(strings = {"", "test test", "test!"})
    void givenInvalidUsername_whenRegister_throwsError(String username, @Mock UserRepository userRepository) {
        // Given
        LoginHandler loginHandler = assertDoesNotThrow(() -> new LoginHandler(userRepository));

        // When
        var exception = assertThrows(IllegalArgumentException.class, () -> {
            loginHandler.newUser(username, TEST_PASSWORD, TEST_PASSWORD);
        });

        // Then
        assertEquals("Invalid username. Valid symbols in username: [0-9, a-z, A-Z, _]", exception.getMessage());
    }

    @Test
    void givenInvalidPassword_whenRegister_throwsError(@Mock UserRepository userRepository) {
        // Given
        LoginHandler loginHandler = assertDoesNotThrow(() -> new LoginHandler(userRepository));

        // When
        var exception = assertThrows(IllegalArgumentException.class, () -> {
            loginHandler.newUser(TEST_USERNAME, "", "");
        });

        // Then
        assertEquals("Invalid password", exception.getMessage());
    }

    @Test
    void givenInvalidConfirmPassword_whenRegister_throwsError(@Mock UserRepository userRepository) {
        // Given
        LoginHandler loginHandler = assertDoesNotThrow(() -> new LoginHandler(userRepository));

        // When
        var exception = assertThrows(IllegalArgumentException.class, () -> {
            loginHandler.newUser(TEST_USERNAME, TEST_PASSWORD, "abc");
        });

        // Then
        assertEquals("Passwords are not equal", exception.getMessage());
    }
}
