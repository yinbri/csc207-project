package interface_adapter.logout;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import interface_adapter.dashboard.DashboardViewModel;
import org.junit.jupiter.api.Test;
import use_case.logout.LogoutOutputData;

class LogoutPresenterTest {

    @Test
    void successMarksDashboardLoggedOutAndNotifies() {
        final DashboardViewModel viewModel = new DashboardViewModel();
        final int[] notifications = new int[1];
        viewModel.addListener(() -> {
            notifications[0]++;
            assertTrue(viewModel.getState().isLoggedOut());
        });
        assertFalse(viewModel.getState().isLoggedOut());

        new LogoutPresenter(viewModel).prepareSuccessView(new LogoutOutputData("paul"));

        assertTrue(viewModel.getState().isLoggedOut());
        assertEquals(1, notifications[0]);
    }
}
