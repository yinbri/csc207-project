package view;

import interface_adapter.login.LoginController;
import interface_adapter.login.LoginState;
import interface_adapter.login.LoginViewModel;
import interface_adapter.login.LoginViewModelListener;
import java.awt.Component;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;

/**
 * The View for when the user is logging into the program.
 */
public class LoginView extends JPanel implements LoginViewModelListener {

    private final LoginViewModel loginViewModel;

    private final JTextField usernameInputField = new JTextField(15);
    private final JLabel loginErrorField = new JLabel();
    private final JPasswordField passwordInputField = new JPasswordField(15);

    private LoginController loginController;

    /**
     * Creates the log in screen.
     *
     * @param loginViewModel the view model this view observes and updates
     */
    public LoginView(LoginViewModel loginViewModel) {
        this.loginViewModel = loginViewModel;
        this.loginViewModel.addListener(this);

        final JLabel title = new JLabel("Log In");
        title.setAlignmentX(Component.CENTER_ALIGNMENT);

        final LabelTextPanel usernameInfo = new LabelTextPanel(
                new JLabel("Username"), usernameInputField);
        final LabelTextPanel passwordInfo = new LabelTextPanel(
                new JLabel("Password"), passwordInputField);
        loginErrorField.setAlignmentX(Component.CENTER_ALIGNMENT);

        final JPanel buttons = new JPanel();
        final JButton logIn = new JButton("log in");
        buttons.add(logIn);
        final JButton createAccount = new JButton("Create account");
        buttons.add(createAccount);

        logIn.addActionListener(evt -> {
            final LoginState currentState = loginViewModel.getState();
            loginController.execute(currentState.getUsername(), currentState.getPassword());
        });
        createAccount.addActionListener(evt -> loginController.switchToSignupView());

        onTextChange(usernameInputField, () ->
                loginViewModel.getState().setUsername(usernameInputField.getText()));
        onTextChange(passwordInputField, () ->
                loginViewModel.getState().setPassword(
                        new String(passwordInputField.getPassword())));

        this.setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        this.add(title);
        this.add(usernameInfo);
        this.add(passwordInfo);
        this.add(loginErrorField);
        this.add(buttons);
    }

    private static void onTextChange(JTextField field, Runnable action) {
        field.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                action.run();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                action.run();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                action.run();
            }
        });
    }

    @Override
    public void stateChanged() {
        final LoginState state = loginViewModel.getState();
        usernameInputField.setText(state.getUsername());
        passwordInputField.setText(state.getPassword());
        loginErrorField.setText(state.getLoginError());
    }

    public void setLoginController(LoginController loginController) {
        this.loginController = loginController;
    }
}
