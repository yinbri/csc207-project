package interface_adapter.login;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;
import use_case.login.LoginOutputData;

class LoginPresenterTest {

    private final LoginViewModel viewModel = new LoginViewModel();
    private final LoginPresenter presenter = new LoginPresenter(viewModel);
    private int notifications;

    LoginPresenterTest() {
        viewModel.addListener(() -> notifications++);
    }

    @Test
    void successSetsLoggedInUsernameAndClearsTheForm() {
        viewModel.getState().setUsername("paul");
        viewModel.getState().setPassword("secret");
        viewModel.getState().setLoginError("old error");

        presenter.prepareSuccessView(new LoginOutputData("paul"));

        final LoginState state = viewModel.getState();
        assertEquals("paul", state.getLoggedInUsername());
        assertEquals("", state.getUsername());
        assertEquals("", state.getPassword());
        assertNull(state.getLoginError());
        assertEquals(1, notifications);
    }

    @Test
    void failureSetsErrorWithoutLoggingIn() {
        presenter.prepareFailView("Incorrect password");

        assertEquals("Incorrect password", viewModel.getState().getLoginError());
        assertNull(viewModel.getState().getLoggedInUsername());
        assertEquals(1, notifications);
    }

    @Test
    void switchToSignupViewSetsFlag() {
        assertFalse(viewModel.getState().isSignupRequested());
        presenter.switchToSignupView();
        assertTrue(viewModel.getState().isSignupRequested());
        assertEquals(1, notifications);
    }
}
