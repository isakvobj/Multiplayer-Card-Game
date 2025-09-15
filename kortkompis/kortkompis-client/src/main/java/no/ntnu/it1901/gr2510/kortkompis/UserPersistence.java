package no.ntnu.it1901.gr2510.kortkompis;

import java.io.File;
import java.io.IOException;
import java.nio.file.Paths;
import java.util.HashMap;
import java.util.Map;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;

public class UserPersistence {

    private final File dataFile;
    private final ObjectMapper objectMapper;

    public UserPersistence(String filename) throws IOException {
        this(Paths.get(System.getProperty("user.dir"), filename).toFile());
    }

    public UserPersistence(File dataFile) throws IOException {
        this.objectMapper = new ObjectMapper();

        this.dataFile = dataFile;
        if (!dataFile.exists()) {
            createEmptyUserData();
        }
    }

    public void saveUserData(Map<String, UserData> userData) throws IOException {
        objectMapper.writeValue(dataFile, userData);
    }

    public Map<String, UserData> loadUserData() throws IOException {
        Map<String, UserData> userData = objectMapper.readValue(dataFile, new TypeReference<Map<String, UserData>>() {} );
        return userData;
    }

    private void createEmptyUserData() throws IOException {
        dataFile.createNewFile();
        Map<String, UserData> emptyData = new HashMap<>();
        saveUserData(emptyData);
    }
}