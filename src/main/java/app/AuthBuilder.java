package app;

import data_access.FileUserDataAccessObject;
import entity.UserFactory;
import interface_adapter.ViewManagerModel;
import interface_adapter.login.LoginController;
import interface_adapter.login.LoginPresenter;
import interface_adapter.login.LoginState;
import interface_adapter.login.LoginViewModel;
import interface_adapter.signup.SignupController;
import interface_adapter.signup.SignupPresenter;
import interface_adapter.signup.SignupViewModel;
import java.awt.CardLayout;
import java.awt.Dimension;
import java.util.function.Consumer;
import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.WindowConstants;
import use_case.login.LoginInteractor;
import use_case.signup.SignupInteractor;
import view.LoginView;
import view.SignupView;
import view.ViewManager;

/**
 * Builds the sign in window (sign up and log in screens). Like AppBuilder, it creates each
 * object and wires them together. When the user logs in, the window hands the username to
 * the caller and closes itself.
 */
public class AuthBuilder {
    private final CardLayout cardLayout = new CardLayout();
    private final JPanel cardPanel = new JPanel(cardLayout);
    private final UserFactory userFactory = new UserFactory();
    private final ViewManagerModel viewManagerModel = new ViewManagerModel();
    private final FileUserDataAccessObject userDataAccessObject;
    private final String startViewName;
    private final Consumer<String> onLogin;

    private SignupViewModel signupViewModel;
    private SignupView signupView;
    private LoginViewModel loginViewModel;
    private LoginView loginView;

    /**
     * Creates the builder.
     *
     * @param userDataAccessObject the shared store of accounts
     * @param startViewName which screen to show first: SignupViewModel.VIEW_NAME or
     *                      LoginViewModel.VIEW_NAME
     * @param onLogin called with the username after a successful log in
     */
    public AuthBuilder(FileUserDataAccessObject userDataAccessObject, String startViewName,
                       Consumer<String> onLogin) {
        this.userDataAccessObject = userDataAccessObject;
        this.startViewName = startViewName;
        this.onLogin = onLogin;
        new ViewManager(cardPanel, cardLayout, viewManagerModel);
    }

    /**
     * Adds the sign up view.
     *
     * @return this builder
     */
    public AuthBuilder addSignupView() {
        signupViewModel = new SignupViewModel();
        signupView = new SignupView(signupViewModel);
        cardPanel.add(signupView, SignupViewModel.VIEW_NAME);
        return this;
    }

    /**
     * Adds the log in view.
     *
     * @return this builder
     */
    public AuthBuilder addLoginView() {
        loginViewModel = new LoginViewModel();
        loginView = new LoginView(loginViewModel);
        cardPanel.add(loginView, LoginViewModel.VIEW_NAME);
        return this;
    }

    /**
     * Adds the Sign Up use case.
     *
     * @return this builder
     */
    public AuthBuilder addSignupUseCase() {
        final SignupInteractor interactor = new SignupInteractor(userDataAccessObject,
                new SignupPresenter(viewManagerModel, signupViewModel, loginViewModel),
                userFactory);
        signupView.setSignupController(new SignupController(interactor));
        return this;
    }

    /**
     * Adds the Log In use case.
     *
     * @return this builder
     */
    public AuthBuilder addLoginUseCase() {
        final LoginInteractor interactor = new LoginInteractor(userDataAccessObject,
                new LoginPresenter(loginViewModel));
        loginView.setLoginController(new LoginController(interactor));
        return this;
    }

    /**
     * Creates the sign in window.
     *
     * @return the window, not yet visible
     */
    public JFrame build() {
        final JFrame window = new JFrame("Budget Abroad - Sign in");
        window.setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
        window.add(cardPanel);
        window.setMinimumSize(new Dimension(520, 260));
        window.pack();

        loginViewModel.addListener(() -> reactToLoginState(window));

        viewManagerModel.setState(startViewName);
        viewManagerModel.notifyViewChanged();
        return window;
    }

    private void reactToLoginState(JFrame window) {
        final LoginState state = loginViewModel.getState();
        if (state.isSignupRequested()) {
            state.setSignupRequested(false);
            viewManagerModel.setState(SignupViewModel.VIEW_NAME);
            viewManagerModel.notifyViewChanged();
        } else if (state.getLoggedInUsername() != null) {
            // Open the dashboard first, then close this window, so the app never has
            // zero windows open in between.
            onLogin.accept(state.getLoggedInUsername());
            window.dispose();
        }
    }
}
