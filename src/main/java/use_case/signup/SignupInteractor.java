package use_case.signup;

import entity.User;
import entity.UserFactory;
import java.util.regex.Pattern;

/**
 * The Signup Interactor. Besides the usual checks, it enforces the account rules:
 * usernames use only lowercase letters, numbers and underscores, and passwords
 * contain no commas (the accounts file is comma separated).
 */
public class SignupInteractor implements SignupInputBoundary {
    private static final Pattern VALID_USERNAME = Pattern.compile("[a-z0-9_]+");

    private final SignupUserDataAccessInterface userDataAccessObject;
    private final SignupOutputBoundary userPresenter;
    private final UserFactory userFactory;

    /**
     * Creates the interactor.
     *
     * @param signupDataAccessInterface where the accounts are stored
     * @param signupOutputBoundary the presenter to report the result to
     * @param userFactory creates the new user
     */
    public SignupInteractor(SignupUserDataAccessInterface signupDataAccessInterface,
                            SignupOutputBoundary signupOutputBoundary,
                            UserFactory userFactory) {
        this.userDataAccessObject = signupDataAccessInterface;
        this.userPresenter = signupOutputBoundary;
        this.userFactory = userFactory;
    }

    @Override
    public void execute(SignupInputData signupInputData) {
        final String username = signupInputData.getUsername();
        final String password = signupInputData.getPassword();
        if (userDataAccessObject.existsByName(username)) {
            userPresenter.prepareFailView("User already exists.");
        } else if (!password.equals(signupInputData.getRepeatPassword())) {
            userPresenter.prepareFailView("Passwords don't match.");
        } else if ("".equals(password)) {
            userPresenter.prepareFailView("New password cannot be empty");
        } else if ("".equals(username)) {
            userPresenter.prepareFailView("Username cannot be empty");
        } else if (!VALID_USERNAME.matcher(username).matches()) {
            userPresenter.prepareFailView(
                    "Username may only contain lowercase letters, numbers and underscores.");
        } else if (password.contains(",")) {
            userPresenter.prepareFailView("Password cannot contain commas.");
        } else {
            final User user = userFactory.create(username, password);
            userDataAccessObject.save(user);
            userPresenter.prepareSuccessView(new SignupOutputData(user.getName()));
        }
    }

    @Override
    public void switchToLoginView() {
        userPresenter.switchToLoginView();
    }
}
