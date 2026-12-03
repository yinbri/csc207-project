package interface_adapter.login;

/**
 * Something (the Login View) that wants to know when the login state changes.
 */
public interface LoginViewModelListener {

    /**
     * The login state was updated.
     */
    void stateChanged();
}
