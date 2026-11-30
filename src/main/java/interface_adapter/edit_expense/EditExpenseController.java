package interface_adapter.edit_expense;

import use_case.edit_expense.EditExpenseInputBoundary;
import use_case.edit_expense.EditExpenseInputData;

/**
 * Controller for the Edit Expense use case.
 */
public class EditExpenseController {
    private final EditExpenseInputBoundary interactor;

    /**
     * Creates the controller.
     *
     * @param interactor the Edit Expense use case to start
     */
    public EditExpenseController(EditExpenseInputBoundary interactor) {
        this.interactor = interactor;
    }

    /**
     * Starts the Edit Expense use case.
     *
     * @param id the id of the expense being edited
     * @param amount the new amount as typed
     * @param category the new category name
     * @param description the new description
     * @param date the new date as typed (YYYY-MM-DD)
     */
    public void execute(String id, String amount, String category, String description,
                        String date) {
        interactor.execute(new EditExpenseInputData(id, amount, category, description, date));
    }
}
