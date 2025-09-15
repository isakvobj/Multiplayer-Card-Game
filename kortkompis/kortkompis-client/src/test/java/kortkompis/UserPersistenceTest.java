package kortkompis;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import no.ntnu.it1901.gr2510.kortkompis.UserData;
import no.ntnu.it1901.gr2510.kortkompis.UserPersistence;

public class UserPersistenceTest {

    @Test
    void testSaveLoad(@TempDir Path tempDir) {
        Path dataFilePath = tempDir.resolve("user_data.json");

        UserPersistence persistence = assertDoesNotThrow(() -> {
            return new UserPersistence(dataFilePath.toFile());
        });

        Map<String, UserData> emptyUserData = assertDoesNotThrow(() -> {
            return persistence.loadUserData();
        });
        assertTrue(emptyUserData.isEmpty());

        Map<String, UserData> users = new HashMap<String,UserData>();
        UserData user1 = new UserData("user1", "01234");
        UserData user2 = new UserData("user2", "56789");
        users.put(user1.getUsername(), user1);
        users.put(user2.getUsername(), user2);

        assertDoesNotThrow(() -> {
            persistence.saveUserData(users);
        });

        Map<String, UserData> loadedUsers = assertDoesNotThrow(() -> {
            return persistence.loadUserData();
        });
        assertFalse(loadedUsers.isEmpty());

        UserData loadedUser1 = loadedUsers.get(user1.getUsername());
        assertNotNull(loadedUser1);
        UserData loadedUser2 = loadedUsers.get(user2.getUsername());
        assertNotNull(loadedUser2);

        assertEquals(loadedUser1.getUsername(), user1.getUsername());
        assertEquals(loadedUser2.getUsername(), user2.getUsername());
        assertEquals(loadedUser1.getPassword(), user1.getPassword());
        assertEquals(loadedUser2.getPassword(), user2.getPassword());
    }
}
