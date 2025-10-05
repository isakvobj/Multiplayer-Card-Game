package no.ntnu.it1901.gr2510.kortkompis.auth;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.Mock;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.verify;
import org.mockito.junit.jupiter.MockitoExtension;

import de.mkammerer.argon2.Argon2;
import de.mkammerer.argon2.Argon2Factory;
import no.ntnu.it1901.gr2510.kortkompis.models.UserData;
import no.ntnu.it1901.gr2510.kortkompis.repository.UserRepository;

@ExtendWith(MockitoExtension.class)
public final class LoginHandlerTest {
    /**
     * Username used to test the login handler.
     */
    private static final String TEST_USERNAME = "user_1";

    /**
     * Password used to test the login handler.
     */
    private static final String TEST_PASSWORD = "01234";

    /**
     * Iterations parameter for Argon2.
     */
    private static final int ARGON2_ITERATIONS = 1;

    /**
     * Memory size parameter for Argon2.
     */
    private static final int ARGON2_MEMORY_KIB = 47104;

    /**
     * Parallellism parameter for Argon2.
     */
    private static final int ARGON2_PARALLELLISM = 1;

    /**
     * Reusable instance of Argon2.
     */
    private static Argon2 argon2;

    /**
     * Argon2 hash of TEST_PASSWORD.
     */
    private static String testPasswordHashed;

    /**
     * Argument captor used in givenValidCredentials_whenRegister_succeeds.
     */
    @Captor
    private ArgumentCaptor<UserData> userDataArgCaptor;

    @BeforeAll
    static void setUp() {
        argon2 = Argon2Factory.create(Argon2Factory.Argon2Types.ARGON2id);
        testPasswordHashed = argon2.hash(
            ARGON2_ITERATIONS,
            ARGON2_MEMORY_KIB,
            ARGON2_PARALLELLISM,
            TEST_PASSWORD.toCharArray());
    }

    @Test
    void givenNonExistentUser_whenLogin_throwsError(
            @Mock final UserRepository userRepository) {
        // Given
        LoginHandler loginHandler = assertDoesNotThrow(
            () -> new LoginHandler(userRepository)
        );

        // When
        var exception = assertThrows(IllegalArgumentException.class, () -> {
            loginHandler.login(TEST_USERNAME, TEST_PASSWORD);
        });

        // Then
        assertEquals("Invalid username", exception.getMessage());
        verify(userRepository).getUser(TEST_USERNAME);
    }

    @Test
    void givenExistingUser_whenLogin_succeeds(
            @Mock final UserRepository userRepository) {
        // Given
        LoginHandler loginHandler = assertDoesNotThrow(
            () -> new LoginHandler(userRepository)
        );
        lenient()
            .when(userRepository.getUser(TEST_USERNAME))
            .thenReturn(new UserData(TEST_USERNAME, testPasswordHashed));

        // When
        var userData = assertDoesNotThrow(
            () -> loginHandler.login(TEST_USERNAME, TEST_PASSWORD)
        );

        // Then
        assertEquals(TEST_USERNAME, userData.getUsername());
        assertEquals(testPasswordHashed, userData.getPassword());

        verify(userRepository).getUser(TEST_USERNAME);
    }

    @Test
    void givenValidCredentials_whenRegister_succeeds(
            @Mock final UserRepository userRepository) {
        // Given
        LoginHandler loginHandler = assertDoesNotThrow(
            () -> new LoginHandler(userRepository)
        );

        // When
        assertDoesNotThrow(() -> {
            loginHandler.newUser(TEST_USERNAME, TEST_PASSWORD, TEST_PASSWORD);
        });

        // Then
        assertDoesNotThrow(() -> {
            verify(userRepository).createUser(userDataArgCaptor.capture());
        });

        assertTrue(
            argon2.verify(
                userDataArgCaptor.getValue().getPassword(),
                TEST_PASSWORD.toCharArray()
            )
        );
        assertEquals(TEST_USERNAME, userDataArgCaptor.getValue().getUsername());
    }

    @ParameterizedTest
    @ValueSource(strings = { "", "test test", "test!" })
    void givenInvalidUsername_whenRegister_throwsError(
            final String username, @Mock final UserRepository userRepository) {
        // Given
        LoginHandler loginHandler = assertDoesNotThrow(
            () -> new LoginHandler(userRepository)
        );

        // When
        var exception = assertThrows(IllegalArgumentException.class, () -> {
            loginHandler.newUser(username, TEST_PASSWORD, TEST_PASSWORD);
        });

        // Then
        assertEquals(
            "Invalid username. Valid symbols in username: [0-9, a-z, A-Z, _]",
            exception.getMessage()
        );
    }

    @Test
    void givenInvalidPassword_whenRegister_throwsError(
            @Mock final UserRepository userRepository) {
        // Given
        LoginHandler loginHandler = assertDoesNotThrow(
            () -> new LoginHandler(userRepository)
        );

        // When
        var exception = assertThrows(IllegalArgumentException.class, () -> {
            loginHandler.newUser(TEST_USERNAME, "", "");
        });

        // Then
        assertEquals("Invalid password", exception.getMessage());
    }

    @Test
    void givenInvalidConfirmPassword_whenRegister_throwsError(
            @Mock final UserRepository userRepository) {
        // Given
        LoginHandler loginHandler = assertDoesNotThrow(
            () -> new LoginHandler(userRepository)
        );

        // When
        var exception = assertThrows(IllegalArgumentException.class, () -> {
            loginHandler.newUser(TEST_USERNAME, TEST_PASSWORD, "abc");
        });

        // Then
        assertEquals("Passwords are not equal", exception.getMessage());
    }

    @Test
    void givenExistingUserWithWrongPassword_whenLogin_throwsError(
            @Mock final UserRepository userRepository) {
        //Given
        LoginHandler loginHandler = assertDoesNotThrow(
            () -> new LoginHandler(userRepository)
        );
        lenient()
                .when(userRepository.getUser(TEST_USERNAME))
                .thenReturn(new UserData(TEST_USERNAME, "correctPassword"));

        // When
        var exception = assertThrows(IllegalArgumentException.class, () -> {
            loginHandler.login(TEST_USERNAME, "wrongPassword");
        });

        // Then
        assertEquals("Invalid username or password", exception.getMessage());
    }
}
