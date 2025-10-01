package no.ntnu.it1901.gr2510.kortkompis.repository;

import no.ntnu.it1901.gr2510.kortkompis.models.UserData;

import java.io.IOException;

public interface UserRepository {
    /**
     * Retrieves the UserData for the given username.
     * @param username the user's username
     * @return UserData for the given username
     */
    UserData getUser(String username);

    /**
     * Creates a new user.
     * @param user the UserData of the new user
     * @throws IOException if writing to user data file fails
     */
    void createUser(UserData user) throws IOException;
}
