package interface_adapter.login;

/**
 * The state for the Login View Model.
 */
public class LoginState {
    private String username = "";
    private String loginError;
    private String password = "";
    private String loggedInUsername;
    private boolean signupRequested;

    public String getUsername() {
        return username;
    }

    public String getLoginError() {
        return loginError;
    }

    public String getPassword() {
        return password;
    }

    /**
     * Returns the username of the user who just logged in successfully.
     *
     * @return the username, or null if nobody has logged in
     */
    public String getLoggedInUsername() {
        return loggedInUsername;
    }

    /**
     * Returns whether the user asked to go to the sign up screen.
     *
     * @return true if the sign up screen was requested
     */
    public boolean isSignupRequested() {
        return signupRequested;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public void setLoginError(String usernameError) {
        this.loginError = usernameError;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public void setLoggedInUsername(String loggedInUsername) {
        this.loggedInUsername = loggedInUsername;
    }

    public void setSignupRequested(boolean signupRequested) {
        this.signupRequested = signupRequested;
    }
}
