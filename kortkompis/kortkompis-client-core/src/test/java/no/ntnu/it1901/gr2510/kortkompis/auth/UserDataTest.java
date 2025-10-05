package no.ntnu.it1901.gr2510.kortkompis.auth;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

import no.ntnu.it1901.gr2510.kortkompis.models.UserData;

public class UserDataTest {
    /**
     * Username used to test the login handler.
     */
    private static final String TEST_USERNAME1 = "user_1";
    /**
     * Secondary username used to test the login handler.
     */
    private static final String TEST_USERNAME2 = "user_2";

    /**
     * Password used to test the login handler.
     */
    private static final String TEST_PASSWORD1 = "01234";
    /**
     * Secondary password used to test the login handler.
     */
    private static final String TEST_PASSWORD2 = "56789";

    @Test
    void givenValidUserData_whenConstructor_succeeds() {
        // Given
        UserData user1 = new UserData(TEST_USERNAME1, TEST_PASSWORD1);

        // When & Then
        assertEquals(TEST_USERNAME1, user1.getUsername());
        assertEquals(TEST_PASSWORD1, user1.getPassword());
    }

    @Test
    void givenEmptyConstructor_whenConstructor_returnsNullFields() {
        // Given
        UserData user1 = new UserData();

        // When & Then
        assertEquals(null, user1.getUsername());
        assertEquals(null, user1.getPassword());
    }

    @Test
    void givenSameUserData_whenEquals_returnsTrue() {
        // Given
        UserData user1 = new UserData(TEST_USERNAME1, TEST_PASSWORD1);
        UserData user2 = new UserData(TEST_USERNAME1, TEST_PASSWORD1);

        // When & Then
        assertTrue(user1.equals(user2));
        assertTrue(user2.equals(user1));
    }

    @Test
    void givenDifferentUsername_whenEquals_returnsFalse() {
        // Given
        UserData user1 = new UserData(TEST_USERNAME1, TEST_PASSWORD1);
        UserData user2 = new UserData(TEST_USERNAME2, TEST_PASSWORD1);

        // When & Then
        assertFalse(user1.equals(user2));
        assertFalse(user2.equals(user1));
    }

    @Test
    void givenDifferentPassword_whenEquals_returnsFalse() {
        // Given
        UserData user1 = new UserData(TEST_USERNAME1, TEST_PASSWORD1);
        UserData user2 = new UserData(TEST_USERNAME1, TEST_PASSWORD2);

        // When & Then
        assertFalse(user1.equals(user2));
        assertFalse(user2.equals(user1));
    }

    @Test
    void givenDifferentClass_whenEquals_returnsFalse() {
        // Given
        UserData user1 = new UserData(TEST_USERNAME1, TEST_PASSWORD1);
        String notUserdata = "notUserData";

        // When & Then
        assertFalse(user1.equals(notUserdata));
    }

    @Test
    void givenNull_whenEquals_returnsFalse() {
        // Given
        UserData user1 = new UserData(TEST_USERNAME1, TEST_PASSWORD1);

        // When & Then
        assertFalse(user1.equals(null));
    }

    @Test
    void givenSameUserData_whenHash_returnsEqualValues() {
        // Given
        UserData user1 = new UserData(TEST_USERNAME1, TEST_PASSWORD1);
        UserData user2 = new UserData(TEST_USERNAME1, TEST_PASSWORD1);

        // When & Then
        assertEquals(user1.hashCode(), user2.hashCode());
    }

    @Test
    void givenDifferentUserData_whenEquals_notEquals() {
        // Given
        UserData user1 = new UserData(TEST_USERNAME1, TEST_PASSWORD1);
        UserData user2 = new UserData(TEST_USERNAME2, TEST_PASSWORD2);

        // When & Then
        assertNotEquals(user1.hashCode(), user2.hashCode());
    }
}
