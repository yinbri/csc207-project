package use_case.signup;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;

import data_access.InMemoryUserDataAccessObject;
import entity.User;
import entity.UserFactory;
import org.junit.jupiter.api.Test;

class SignupInteractorTest {

    /** A presenter that records what the interactor told it. */
    private static class RecordingPresenter implements SignupOutputBoundary {
        private String successUsername;
        private String error;
        private boolean switchedToLogin;

        @Override
        public void prepareSuccessView(SignupOutputData outputData) {
            successUsername = outputData.getUsername();
        }

        @Override
        public void prepareFailView(String errorMessage) {
            error = errorMessage;
        }

        @Override
        public void switchToLoginView() {
            switchedToLogin = true;
        }
    }

    private final InMemoryUserDataAccessObject userRepository = new InMemoryUserDataAccessObject();
    private final RecordingPresenter presenter = new RecordingPresenter();
    private final SignupInputBoundary interactor =
            new SignupInteractor(userRepository, presenter, new UserFactory());

    private void assertFailsWith(String username, String password, String repeat,
                                 String expectedError) {
        interactor.execute(new SignupInputData(username, password, repeat));
        assertEquals(expectedError, presenter.error);
        if (presenter.successUsername != null) {
            fail("Use case success is unexpected.");
        }
        assertFalse(userRepository.existsByName(username));
    }

    @Test
    void successTest() {
        interactor.execute(new SignupInputData("paul_1", "password", "password"));
        assertEquals("paul_1", presenter.successUsername);
        assertTrue(userRepository.existsByName("paul_1"));
        assertEquals("password", userRepository.get("paul_1").getPassword());
    }

    @Test
    void failurePasswordMismatchTest() {
        assertFailsWith("paul", "password", "wrong", "Passwords don't match.");
    }

    @Test
    void failureUserExistsTest() {
        userRepository.save(new User("paul", "pwd"));
        interactor.execute(new SignupInputData("paul", "password", "password"));
        assertEquals("User already exists.", presenter.error);
        assertEquals("pwd", userRepository.get("paul").getPassword());
    }

    @Test
    void failureEmptyPasswordTest() {
        assertFailsWith("paul", "", "", "New password cannot be empty");
    }

    @Test
    void failureEmptyUsernameTest() {
        assertFailsWith("", "password", "password", "Username cannot be empty");
    }

    @Test
    void failureUppercaseUsernameTest() {
        assertFailsWith("Paul", "password", "password",
                "Username may only contain lowercase letters, numbers and underscores.");
    }

    @Test
    void failureUsernameWithSpaceTest() {
        assertFailsWith("paul smith", "password", "password",
                "Username may only contain lowercase letters, numbers and underscores.");
    }

    @Test
    void failureUsernameWithCommaTest() {
        assertFailsWith("paul,x", "password", "password",
                "Username may only contain lowercase letters, numbers and underscores.");
    }

    @Test
    void failureUsernameWithSymbolTest() {
        assertFailsWith("paul-x", "password", "password",
                "Username may only contain lowercase letters, numbers and underscores.");
    }

    @Test
    void successUsernameWithOnlyDigitsAndUnderscoresTest() {
        interactor.execute(new SignupInputData("_123_", "password", "password"));
        assertEquals("_123_", presenter.successUsername);
    }

    @Test
    void failurePasswordWithCommaTest() {
        assertFailsWith("paul", "pass,word", "pass,word", "Password cannot contain commas.");
    }

    @Test
    void switchToLoginViewTest() {
        interactor.switchToLoginView();
        assertTrue(presenter.switchedToLogin);
    }

    @Test
    void inputDataGettersTest() {
        final SignupInputData data = new SignupInputData("a", "b", "c");
        assertEquals("a", data.getUsername());
        assertEquals("b", data.getPassword());
        assertEquals("c", data.getRepeatPassword());
    }
}
