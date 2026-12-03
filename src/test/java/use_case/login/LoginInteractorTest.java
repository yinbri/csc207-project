package use_case.login;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import data_access.InMemoryUserDataAccessObject;
import entity.User;
import org.junit.jupiter.api.Test;

class LoginInteractorTest {

    /** A presenter that records what the interactor told it. */
    private static class RecordingPresenter implements LoginOutputBoundary {
        private String successUsername;
        private String error;
        private boolean switchedToSignup;

        @Override
        public void prepareSuccessView(LoginOutputData outputData) {
            successUsername = outputData.getUsername();
        }

        @Override
        public void prepareFailView(String errorMessage) {
            error = errorMessage;
        }

        @Override
        public void switchToSignupView() {
            switchedToSignup = true;
        }
    }

    private final InMemoryUserDataAccessObject userRepository = new InMemoryUserDataAccessObject();
    private final RecordingPresenter presenter = new RecordingPresenter();
    private final LoginInputBoundary interactor = new LoginInteractor(userRepository, presenter);

    @Test
    void successTest() {
        userRepository.save(new User("paul", "password"));
        interactor.execute(new LoginInputData("paul", "password"));
        assertEquals("paul", presenter.successUsername);
        assertNull(presenter.error);
        assertEquals("paul", userRepository.getCurrentUsername());
    }

    @Test
    void failurePasswordMismatchTest() {
        userRepository.save(new User("paul", "password"));
        interactor.execute(new LoginInputData("paul", "wrong"));
        assertEquals("Incorrect password for \"paul\".", presenter.error);
        assertNull(presenter.successUsername);
        assertNull(userRepository.getCurrentUsername());
    }

    @Test
    void failureUserDoesNotExistTest() {
        interactor.execute(new LoginInputData("paul", "password"));
        assertEquals("paul: Account does not exist.", presenter.error);
        assertNull(presenter.successUsername);
        assertNull(userRepository.getCurrentUsername());
    }

    @Test
    void switchToSignupViewTest() {
        interactor.switchToSignupView();
        assertTrue(presenter.switchedToSignup);
    }
}
