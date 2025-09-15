package no.ntnu.it1901.gr2510.kortkompis;

public class UserData {
    
    private String username;
    private String password;

    // Empty constructor required by jackson
    public UserData() {}

    public UserData(String username, String password) {
        this.username = username;
        this.password = password;
    }

    public String getPassword() {
        return password;
    }

    public String getUsername() {
        return username;
    }

}
