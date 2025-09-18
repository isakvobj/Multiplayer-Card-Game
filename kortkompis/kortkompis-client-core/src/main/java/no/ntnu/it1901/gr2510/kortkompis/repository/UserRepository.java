package no.ntnu.it1901.gr2510.kortkompis.repository;

import no.ntnu.it1901.gr2510.kortkompis.models.UserData;

import java.io.IOException;

public interface UserRepository {
    UserData getUser(String username);

    void createUser(UserData user) throws IOException;
}
