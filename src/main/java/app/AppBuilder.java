package app;

import data_access.CachingExchangeRateDataAccessObject;
import data_access.ExchangeRateApiDataAccessObject;
import data_access.FileBudgetDataAccessObject;
import interface_adapter.add_expense.AddExpenseController;
import interface_adapter.add_expense.AddExpensePresenter;
import interface_adapter.convert_currency.ConvertCurrencyController;
import interface_adapter.convert_currency.ConvertCurrencyPresenter;
import interface_adapter.dashboard.DashboardViewModel;
import interface_adapter.edit_expense.EditExpenseController;
import interface_adapter.edit_expense.EditExpensePresenter;
import interface_adapter.logout.LogoutController;
import interface_adapter.logout.LogoutPresenter;
import interface_adapter.set_budget.SetBudgetController;
import interface_adapter.set_budget.SetBudgetPresenter;
import interface_adapter.view_summary.ViewSummaryController;
import interface_adapter.view_summary.ViewSummaryPresenter;
import java.time.LocalDate;
import java.time.YearMonth;
import javax.swing.JFrame;
import javax.swing.WindowConstants;
import use_case.add_expense.AddExpenseInteractor;
import use_case.convert_currency.ConvertCurrencyInteractor;
import use_case.convert_currency.ExchangeRateDataAccessInterface;
import use_case.edit_expense.EditExpenseInteractor;
import use_case.logout.LogoutInteractor;
import use_case.logout.LogoutUserDataAccessInterface;
import use_case.set_budget.SetBudgetInteractor;
import use_case.view_summary.ViewSummaryInteractor;
import view.DashboardView;

/**
 * Builds the application by creating each object and wiring them together (the "Main component"
 * from Clean Architecture). Each addXUseCase method added later plugs in one use case.
 */
public class AppBuilder {
    private final FileBudgetDataAccessObject budgetDataAccess;
    /** File where today's exchange rates are cached (see CachingExchangeRateDataAccessObject). */
    public static final String EXCHANGE_RATE_CACHE_FILE = "exchange_rate_cache.json";

    // Decorator: the real API wrapped in a daily cache. Both implement
    // ExchangeRateDataAccessInterface, so the Convert Currency use case cannot tell them apart.
    private final ExchangeRateDataAccessInterface exchangeRateDataAccess =
            new CachingExchangeRateDataAccessObject(new ExchangeRateApiDataAccessObject(),
                    EXCHANGE_RATE_CACHE_FILE, LocalDate::now);

    private DashboardViewModel dashboardViewModel;
    private DashboardView dashboardView;
    private ViewSummaryController viewSummaryController;
    private Runnable onLogout;

    /**
     * Creates the builder.
     *
     * @param dataFilePath where budget data is saved
     */
    public AppBuilder(String dataFilePath) {
        this.budgetDataAccess = new FileBudgetDataAccessObject(dataFilePath);
    }

    /**
     * Adds the dashboard view.
     *
     * @return this builder
     */
    public AppBuilder addDashboardView() {
        dashboardViewModel = new DashboardViewModel();
        dashboardView = new DashboardView(dashboardViewModel);
        return this;
    }

    /**
     * Adds the Add Expense use case.
     *
     * @return this builder
     */
    public AppBuilder addAddExpenseUseCase() {
        final AddExpenseInteractor interactor = new AddExpenseInteractor(budgetDataAccess,
                new AddExpensePresenter(dashboardViewModel));
        dashboardView.getAddExpensePanel()
                .setAddExpenseController(new AddExpenseController(interactor));
        return this;
    }

    /**
     * Adds the Set Monthly Budget use case.
     *
     * @return this builder
     */
    public AppBuilder addSetBudgetUseCase() {
        final SetBudgetInteractor interactor = new SetBudgetInteractor(budgetDataAccess,
                new SetBudgetPresenter(dashboardViewModel));
        dashboardView.getBudgetPanel().setSetBudgetController(new SetBudgetController(interactor));
        return this;
    }

    /**
     * Adds the View Monthly Summary use case.
     *
     * @return this builder
     */
    public AppBuilder addViewSummaryUseCase() {
        final ViewSummaryInteractor interactor = new ViewSummaryInteractor(budgetDataAccess,
                new ViewSummaryPresenter(dashboardViewModel));
        viewSummaryController = new ViewSummaryController(interactor);
        dashboardView.getBudgetPanel().setViewSummaryController(viewSummaryController);
        dashboardView.getSummaryPanel().setController(viewSummaryController);
        dashboardView.getAddExpensePanel().setViewSummaryController(viewSummaryController);
        return this;
    }

    /**
     * Adds the View Spending in Home Currency use case.
     *
     * @return this builder
     */
    public AppBuilder addConvertCurrencyUseCase() {
        final ConvertCurrencyInteractor interactor = new ConvertCurrencyInteractor(budgetDataAccess,
                exchangeRateDataAccess, new ConvertCurrencyPresenter(dashboardViewModel),
                DashboardViewModel.LOCAL_CURRENCY);
        dashboardView.getCurrencyPanel()
                .setConvertCurrencyController(new ConvertCurrencyController(interactor));
        return this;
    }

    /**
     * Adds the Edit Expense use case (select a row in the summary table, then edit it).
     *
     * @return this builder
     */
    public AppBuilder addEditExpenseUseCase() {
        final EditExpenseInteractor interactor = new EditExpenseInteractor(budgetDataAccess,
                new EditExpensePresenter(dashboardViewModel));
        dashboardView.getSummaryPanel()
                .setEditExpenseController(new EditExpenseController(interactor));
        return this;
    }

    /**
     * Adds the Log out use case.
     *
     * @param userDataAccess where the current user is remembered
     * @param onLogout called when the user has logged out, to open the log in window
     * @return this builder
     */
    public AppBuilder addLogoutUseCase(LogoutUserDataAccessInterface userDataAccess,
                                       Runnable onLogout) {
        final LogoutInteractor interactor = new LogoutInteractor(userDataAccess,
                new LogoutPresenter(dashboardViewModel));
        dashboardView.setLogoutController(new LogoutController(interactor));
        this.onLogout = onLogout;
        return this;
    }

    /**
     * Creates the application window.
     *
     * @return the application window
     */
    public JFrame build() {
        final JFrame application = new JFrame("Budget Abroad");
        application.setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
        application.add(dashboardView);
        application.setSize(1100, 650);
        if (onLogout != null) {
            dashboardViewModel.addListener(() -> {
                if (dashboardViewModel.getState().isLoggedOut()) {
                    // Open the log in window first, then close the dashboard.
                    onLogout.run();
                    application.dispose();
                }
            });
        }
        if (viewSummaryController != null) {
            viewSummaryController.execute(YearMonth.now().toString());
        }
        return application;
    }
}
