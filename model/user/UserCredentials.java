package Ap.Sut.model.user;

public class UserCredentials {

    private String username;
    private String password;
    private boolean stayLoggedIn;

    public UserCredentials(String username, String password, boolean stayLoggedIn) {
        this.username = username;
        this.password = password;
        this.stayLoggedIn = stayLoggedIn;
    }

    public UserCredentials(String username, String password) {
        this(username, password, false);
    }

    public String getUsername() { return username; }
    public String getPassword() { return password; }
    public boolean isStayLoggedIn() { return stayLoggedIn; }

    public void setUsername(String username) { this.username = username; }
    public void setPassword(String password) { this.password = password; }
    public void setStayLoggedIn(boolean stayLoggedIn) { this.stayLoggedIn = stayLoggedIn; }
}
