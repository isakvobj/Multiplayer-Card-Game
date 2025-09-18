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

public class FileUserRepository implements UserRepository {
    private final File dataFile;
    private final ObjectMapper objectMapper;
    private final ReentrantLock lock = new ReentrantLock();

    private Map<String, UserData> users = new HashMap<>();

    public FileUserRepository(String filename) throws IOException {
        this(Paths.get(System.getProperty("user.dir"), filename).toFile());
    }

    public FileUserRepository(File dataFile) throws IOException {
        this.objectMapper = new ObjectMapper();

        this.dataFile = dataFile;
        if (!dataFile.exists()) {
            createEmptyUserData();
        }
        this.users = this.loadUserData();
    }

    @Override
    public UserData getUser(String username) {
        this.lock.lock();
        try {
            return this.users.get(username);
        } finally {
            this.lock.unlock();
        }
    }

    @Override
    public void createUser(UserData user) throws IOException {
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

    private void saveUserData(Map<String, UserData> userData) throws IOException {
        objectMapper.writeValue(dataFile, userData);
    }

    private Map<String, UserData> loadUserData() throws IOException {
        Map<String, UserData> userData = objectMapper.readValue(dataFile, new TypeReference<Map<String, UserData>>() {
        });
        return userData;
    }

    private void createEmptyUserData() throws IOException {
        dataFile.createNewFile();
        Map<String, UserData> emptyData = new HashMap<>();
        saveUserData(emptyData);
    }
}