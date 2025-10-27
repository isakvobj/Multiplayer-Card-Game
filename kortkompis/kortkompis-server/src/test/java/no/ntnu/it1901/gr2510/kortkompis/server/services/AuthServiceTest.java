package no.ntnu.it1901.gr2510.kortkompis.server.services;

import de.mkammerer.argon2.Argon2;
import de.mkammerer.argon2.Argon2Factory;
import io.quarkus.test.InjectMock;
import io.quarkus.test.junit.QuarkusTest;
import io.smallrye.mutiny.Uni;
import io.smallrye.mutiny.helpers.test.UniAssertSubscriber;
import jakarta.inject.Inject;
import no.ntnu.it1901.gr2510.kortkompis.server.persistence.entities.UserEntity;
import no.ntnu.it1901.gr2510.kortkompis.server.persistence.repository.UserRepository;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.verify;

@QuarkusTest
public class AuthServiceTest {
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
     * Parallelism parameter for Argon2.
     */
    private static final int ARGON2_PARALLELISM = 1;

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
    private ArgumentCaptor<UserEntity> userEntityArgCaptor =
        ArgumentCaptor.forClass(UserEntity.class);

    /**
     * Service under test for authentication logic.
     */
    @Inject
    AuthService authService;

    /**
     * Mocked repository for users.
     */
    @InjectMock
    UserRepository userRepository;

    /**
     * Sets up Argon2 hashing and finds the hash of the testing password.
     */
    @BeforeAll
    static void setUp() {
        argon2 = Argon2Factory.create(Argon2Factory.Argon2Types.ARGON2id);
        testPasswordHashed = argon2.hash(
            ARGON2_ITERATIONS,
            ARGON2_MEMORY_KIB,
            ARGON2_PARALLELISM,
            TEST_PASSWORD.toCharArray());
    }

    /**
     * Tests that attempting to login with a non-existent user
     * throws {@link IllegalArgumentException}.
     */
    @Test
    void givenNonExistentUser_whenLogin_throwsError() {
        // When
        authService.login(TEST_USERNAME, TEST_PASSWORD)
            .subscribe()
            .withSubscriber(UniAssertSubscriber.create())
            .assertFailedWith(IllegalArgumentException.class, "Invalid "
                + "username");

        // Then
        verify(userRepository).findByUsername(TEST_USERNAME);
    }

    /**
     * Tests that login with valid existing user succeeds.
     */
    @Test
    void givenExistingUser_whenLogin_succeeds() {
        // Given
        var returnUser = new UserEntity();
        returnUser.setUsername(TEST_USERNAME);
        returnUser.setPasswordHash(testPasswordHashed);

        lenient()
            .when(userRepository.findByUsername(TEST_USERNAME))
            .thenReturn(Uni.createFrom().item(returnUser));

        // When
        var userEntity = authService.login(TEST_USERNAME, TEST_PASSWORD)
            .subscribe()
            .withSubscriber(UniAssertSubscriber.create())
            .assertCompleted()
            .getItem();

        // Then
        assertEquals(TEST_USERNAME, userEntity.getUsername());
        assertEquals(testPasswordHashed, userEntity.getPasswordHash());

        verify(userRepository).findByUsername(TEST_USERNAME);
    }

    /**
     * Tests that registration with valid credentials succeeds.
     */
    @Test
    void givenValidCredentials_whenRegister_succeeds() {
        // When
        authService.newUser(TEST_USERNAME, TEST_PASSWORD, TEST_PASSWORD)
            .subscribe()
            .withSubscriber(UniAssertSubscriber.create())
            .assertCompleted();

        // Then
        verify(userRepository).persistAndFlush(userEntityArgCaptor.capture());

        assertTrue(
            argon2.verify(
                userEntityArgCaptor.getValue().getPasswordHash(),
                TEST_PASSWORD.toCharArray()
            )
        );
        assertEquals(TEST_USERNAME,
            userEntityArgCaptor.getValue().getUsername());
    }


    /**
     * Tests that registration with invalid usernames
     * throws {@link IllegalArgumentException}.
     *
     * @param username username provided by JUnit as a parameter
     */
    @ParameterizedTest
    @ValueSource(strings = {"", "test test", "test!"})
    void givenInvalidUsername_whenRegister_throwsError(final String username) {
        authService.newUser(username, TEST_PASSWORD, TEST_PASSWORD)
            .subscribe().withSubscriber(UniAssertSubscriber.create())
            .assertFailedWith(IllegalArgumentException.class, "Invalid "
                + "username. Valid symbols in username: [0-9, a-z, A-Z, _]");
    }

    /**
     * Tests that registration with an empty/invalid password
     * throws {@link IllegalArgumentException}.
     */
    @Test
    void givenInvalidPassword_whenRegister_throwsError() {
        authService.newUser(TEST_USERNAME, "", "")
            .subscribe()
            .withSubscriber(UniAssertSubscriber.create())
            .assertFailedWith(IllegalArgumentException.class, "Invalid "
                + "password");
    }

    /**
     * Tests that registration with confirmation password not matching password
     * throws {@link IllegalArgumentException}.
     */
    @Test
    void givenInvalidConfirmPassword_whenRegister_throwsError() {
        authService.newUser(TEST_USERNAME, TEST_PASSWORD, "abc")
            .subscribe()
            .withSubscriber(UniAssertSubscriber.create())
            .assertFailedWith(IllegalArgumentException.class, "Passwords are "
                + "not equal");
    }

    /**
     * Tests that login with existing username but wrong password
     * throws {@link IllegalArgumentException}.
     */
    @Test
    void givenExistingUserWithWrongPassword_whenLogin_throwsError() {
        // Given
        var returnUser = new UserEntity();
        returnUser.setUsername(TEST_USERNAME);
        returnUser.setPasswordHash("correctPassword");

        lenient()
            .when(userRepository.findByUsername(TEST_USERNAME))
            .thenReturn(Uni.createFrom().item(returnUser));

        // When
        authService.login(TEST_USERNAME, "wrongPassword")
            .subscribe().withSubscriber(UniAssertSubscriber.create())
            .assertFailedWith(IllegalArgumentException.class, "Invalid "
                + "password");
    }
}
