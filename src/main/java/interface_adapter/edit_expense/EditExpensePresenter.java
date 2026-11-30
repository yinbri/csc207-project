package interface_adapter.edit_expense;

import interface_adapter.dashboard.DashboardState;
import interface_adapter.dashboard.DashboardViewModel;
import use_case.edit_expense.EditExpenseOutputBoundary;
import use_case.edit_expense.EditExpenseOutputData;

/**
 * Presenter for the Edit Expense use case.
 */
public class EditExpensePresenter implements EditExpenseOutputBoundary {
    private final DashboardViewModel viewModel;

    /**
     * Creates the presenter.
     *
     * @param viewModel the dashboard view model to update with the result
     */
    public EditExpensePresenter(DashboardViewModel viewModel) {
        this.viewModel = viewModel;
    }

    @Override
    public void prepareSuccessView(EditExpenseOutputData outputData) {
        final String amount = DashboardViewModel.formatMoney(DashboardViewModel.LOCAL_CURRENCY,
                outputData.getAmount());
        final DashboardState state = viewModel.getState();
        state.setError("");
        state.setMessage("Updated expense: " + amount + " for " + outputData.getCategory()
                + " on " + outputData.getDate() + ".");
        viewModel.notifyStateChanged();
    }

    @Override
    public void prepareFailView(String errorMessage) {
        final DashboardState state = viewModel.getState();
        state.setMessage("");
        state.setError(errorMessage);
        viewModel.notifyStateChanged();
    }
}
