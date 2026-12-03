package interface_adapter.signup;

/**
 * Something (the Signup View) that wants to know when the signup state changes.
 */
public interface SignupViewModelListener {

    /**
     * The signup state was updated.
     */
    void stateChanged();
}
