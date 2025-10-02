package no.ntnu.it1901.kortkompis.repository;

import java.io.File;
import java.io.IOException;
import java.nio.file.Paths;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.locks.ReentrantLock;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import no.ntnu.it1901.gr2510.kortkompis.models.UserData;
import no.ntnu.it1901.gr2510.kortkompis.repository.UserRepository;

public final class FileUserRepository implements UserRepository {

    /**
     * File where the user repository is stored.
     */
    private final File dataFile;

    /**
     * Required to convert from json to object and object to json.
     */
    private final ObjectMapper objectMapper;

    /**
     * Lock to prevent concurrent reads/writes to dataFile.
     */
    private final ReentrantLock lock = new ReentrantLock();

    /**
     * Map of all users with username as key.
     */
    private Map<String, UserData> users = new HashMap<>();

    /**
     * Opens a user repository with the given filename in the working directory.
     * Creates a new file if it does not exist.
     * @param filename the name of the user repository json file
     * @throws IOException if an error occurs when opening the file
     */
    public FileUserRepository(final String filename) throws IOException {
        this(Paths.get(System.getProperty("user.dir"), filename).toFile());
    }

    /**
     * Opens a user repository with the given file.
     * Creates a new file if it does not exist.
     * @param dataFile the json file of the user repository json
     * @throws IOException if an error occurs when opening the file
     */
    public FileUserRepository(final File dataFile) throws IOException {
        this.objectMapper = new ObjectMapper();

        this.dataFile = dataFile;
        if (!dataFile.exists()) {
            createEmptyUserData();
        }
        this.users = this.loadUserData();
    }

    @Override
    public UserData getUser(final String username) {
        this.lock.lock();
        try {
            return this.users.get(username);
        } finally {
            this.lock.unlock();
        }
    }

    @Override
    public void createUser(final UserData user) throws IOException {
        this.lock.lock();
        try {
            if (this.users.containsKey(user.getUsername())) {
                throw new  IllegalArgumentException("Username already used");
            }
            this.users.put(user.getUsername(), user);
            this.saveUserData(this.users);
        } finally {
            this.lock.unlock();
        }
    }

    private void saveUserData(
            final Map<String, UserData> userData) throws IOException {
        objectMapper.writeValue(dataFile, userData);
    }

    private Map<String, UserData> loadUserData() throws IOException {
        Map<String, UserData> userData = objectMapper.readValue(
            dataFile, new TypeReference<Map<String, UserData>>() { });
        return userData;
    }

    private void createEmptyUserData() throws IOException {
        if (!dataFile.createNewFile()) {
            throw new IOException("File should not exist");
        }
        Map<String, UserData> emptyData = new HashMap<>();
        saveUserData(emptyData);
    }
}
