package interface_adapter.signup;

import java.util.ArrayList;
import java.util.List;

/**
 * The ViewModel for the Signup View.
 */
public class SignupViewModel {

    public static final String TITLE_LABEL = "Sign Up";
    public static final String USERNAME_LABEL = "Choose username";
    public static final String PASSWORD_LABEL = "Choose password";
    public static final String REPEAT_PASSWORD_LABEL = "Enter password again";
    public static final String RULES_LABEL =
            "Username: lowercase letters, numbers and underscores. Password: no commas.";

    public static final String SIGNUP_BUTTON_LABEL = "Sign up";
    public static final String TO_LOGIN_BUTTON_LABEL = "Go to Login";

    public static final String VIEW_NAME = "sign up";

    private final List<SignupViewModelListener> listeners = new ArrayList<>();

    private SignupState state = new SignupState();

    public SignupState getState() {
        return this.state;
    }

    public void setState(SignupState state) {
        this.state = state;
    }

    /**
     * Registers a listener to be told whenever the state changes.
     *
     * @param listener the listener, usually a view
     */
    public void addListener(SignupViewModelListener listener) {
        listeners.add(listener);
    }

    /**
     * Tells every listener that the state changed.
     */
    public void notifyStateChanged() {
        for (SignupViewModelListener listener : listeners) {
            listener.stateChanged();
        }
    }
}
