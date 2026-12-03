package app;

import data_access.FileUserDataAccessObject;
import entity.UserFactory;
import interface_adapter.login.LoginViewModel;
import interface_adapter.signup.SignupViewModel;
import javax.swing.JFrame;
import javax.swing.SwingUtilities;

/**
 * Starts the Budget Abroad application: first the sign in window, then, after a log in,
 * the dashboard with that user's own budget data.
 */
public class Main {
    private static final String USERS_FILE = "users.csv";

    /**
     * Shows the sign up screen. Accounts are saved in users.csv and each user's budget data
     * in budget_data_username.json, both in the folder the app is started from.
     *
     * @param args not used
     */
    public static void main(String[] args) {
        final FileUserDataAccessObject userDataAccess =
                new FileUserDataAccessObject(USERS_FILE, new UserFactory());
        SwingUtilities.invokeLater(() -> showSignIn(userDataAccess, SignupViewModel.VIEW_NAME));
    }

    private static void showSignIn(FileUserDataAccessObject userDataAccess, String startView) {
        final JFrame window = new AuthBuilder(userDataAccess, startView,
                username -> showDashboard(userDataAccess, username))
                .addSignupView()
                .addLoginView()
                .addSignupUseCase()
                .addLoginUseCase()
                .build();
        window.setLocationRelativeTo(null);
        window.setVisible(true);
    }

    private static void showDashboard(FileUserDataAccessObject userDataAccess, String username) {
        // A new AppBuilder per login, so no data carries over from one user to the next.
        final JFrame application = new AppBuilder("budget_data_" + username + ".json")
                .addDashboardView()
                .addAddExpenseUseCase()
                .addSetBudgetUseCase()
                .addViewSummaryUseCase()
                .addEditExpenseUseCase()
                .addConvertCurrencyUseCase()
                .addLogoutUseCase(userDataAccess,
                        () -> showSignIn(userDataAccess, LoginViewModel.VIEW_NAME))
                .build();
        application.setLocationRelativeTo(null);
        application.setVisible(true);
    }
}
