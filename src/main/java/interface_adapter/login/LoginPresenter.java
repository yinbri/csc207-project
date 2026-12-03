package interface_adapter.login;

import use_case.login.LoginOutputBoundary;
import use_case.login.LoginOutputData;

/**
 * The Presenter for the Login Use Case. It only updates the login view model;
 * whoever listens to that view model (the sign in window) decides what to do next.
 */
public class LoginPresenter implements LoginOutputBoundary {

    private final LoginViewModel loginViewModel;

    /**
     * Creates the presenter.
     *
     * @param loginViewModel the login view model to update with the result
     */
    public LoginPresenter(LoginViewModel loginViewModel) {
        this.loginViewModel = loginViewModel;
    }

    @Override
    public void prepareSuccessView(LoginOutputData response) {
        // A fresh state clears the typed username, password and any old error.
        final LoginState loginState = new LoginState();
        loginState.setLoggedInUsername(response.getUsername());
        loginViewModel.setState(loginState);
        loginViewModel.notifyStateChanged();
    }

    @Override
    public void prepareFailView(String error) {
        final LoginState loginState = loginViewModel.getState();
        loginState.setLoginError(error);
        loginViewModel.notifyStateChanged();
    }

    @Override
    public void switchToSignupView() {
        final LoginState loginState = loginViewModel.getState();
        loginState.setSignupRequested(true);
        loginViewModel.notifyStateChanged();
    }
}
