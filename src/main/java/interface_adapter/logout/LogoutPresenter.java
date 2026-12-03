package interface_adapter.logout;

import interface_adapter.dashboard.DashboardState;
import interface_adapter.dashboard.DashboardViewModel;
import use_case.logout.LogoutOutputBoundary;
import use_case.logout.LogoutOutputData;

/**
 * The Presenter for the Logout Use Case. It marks the dashboard state as logged out;
 * whoever listens to the dashboard view model decides what to show next.
 */
public class LogoutPresenter implements LogoutOutputBoundary {

    private final DashboardViewModel dashboardViewModel;

    /**
     * Creates the presenter.
     *
     * @param dashboardViewModel the dashboard view model to update with the result
     */
    public LogoutPresenter(DashboardViewModel dashboardViewModel) {
        this.dashboardViewModel = dashboardViewModel;
    }

    @Override
    public void prepareSuccessView(LogoutOutputData response) {
        final DashboardState state = dashboardViewModel.getState();
        state.setLoggedOut(true);
        dashboardViewModel.notifyStateChanged();
    }
}
