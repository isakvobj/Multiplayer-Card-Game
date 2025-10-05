package no.ntnu.it1901.kortkompis.repository;

import java.nio.file.Path;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import no.ntnu.it1901.gr2510.kortkompis.models.UserData;

import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;

public class FileUserRepositoryTest {

    @Test
    void givenEmptyRepository_whenGetUser_shouldReturnNull(
            @TempDir final Path tempDir) {
        // Given
        Path dataFilePath = tempDir.resolve("user_data.json");
        var repository = assertDoesNotThrow(
            () -> new FileUserRepository(dataFilePath.toFile())
        );

        // When / Then
        assertNull(repository.getUser("user1"));
    }

    @Test
    void givenExistingUser_whenGetUser_shouldReturnUserData(
            @TempDir final Path tempDir) {
        // Given
        Path dataFilePath = tempDir.resolve("user_data.json");
        var repository = assertDoesNotThrow(
            () -> new FileUserRepository(dataFilePath.toFile())
        );
        assertDoesNotThrow(() -> {
            repository.createUser(new UserData("test", "0123"));
        });

        // When / Then
        var userData = repository.getUser("test");
        assertNotNull(userData);
        assertEquals("test", userData.getUsername());
        assertEquals("0123", userData.getPassword());
    }

    @Test
    void givenExistingRepository_whenLoad_shouldPersistUsers(
            @TempDir final Path tempDir) {
        // Given
        Path dataFilePath = tempDir.resolve("user_data.json");
        var repository1 = assertDoesNotThrow(
            () -> new FileUserRepository(dataFilePath.toFile())
        );
        assertDoesNotThrow(() -> {
            repository1.createUser(new UserData("test", "0123"));
        });

        // When
        var repository2 = assertDoesNotThrow(
            () -> new FileUserRepository(dataFilePath.toFile())
        );

        // Then
        var userData = repository2.getUser("test");
        assertNotNull(userData);
        assertEquals("test", userData.getUsername());
        assertEquals("0123", userData.getPassword());
    }

    @Test
    void givenExistingUser_whenCreateUserWithSameUsername_shouldThrowExeption(
            @TempDir final Path tempDir) {
        // Given
        Path dataFilePath = tempDir.resolve("user_data.json");
        var repository = assertDoesNotThrow(
            () -> new FileUserRepository(dataFilePath.toFile())
        );
        assertDoesNotThrow(() -> {
            repository.createUser(new UserData("test", "0123"));
        });

        // When / Then
        IllegalArgumentException exception = assertThrows(
            IllegalArgumentException.class,
            () -> repository.createUser(new UserData("test", "different"))
        );
        assertEquals("Username already used", exception.getMessage());
    }

    @Test
    void givenNonExistentUser_whenGetUser_shouldReturnNull(
            @TempDir final Path tempDir) {
        // Given
        Path dataFilePath = tempDir.resolve("user_data.json");
        var repository = assertDoesNotThrow(
            () -> new FileUserRepository(dataFilePath.toFile())
        );
        assertDoesNotThrow(() -> {
            repository.createUser(new UserData("existingUser", "0123"));
        });

        // When / Then
        assertNull(repository.getUser("nonExistingUser"));
    }
}
