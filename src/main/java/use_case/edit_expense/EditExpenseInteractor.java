package use_case.edit_expense;

import entity.Category;
import entity.Expense;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;

/**
 * The Edit Expense Interactor: checks that the expense exists, validates the corrected
 * details, and replaces the saved expense (keeping its id).
 */
public class EditExpenseInteractor implements EditExpenseInputBoundary {
    private final EditExpenseDataAccessInterface dataAccess;
    private final EditExpenseOutputBoundary presenter;

    /**
     * Creates the interactor.
     *
     * @param dataAccess where expenses are looked up and saved
     * @param presenter the output boundary to report the result to
     */
    public EditExpenseInteractor(EditExpenseDataAccessInterface dataAccess,
                                 EditExpenseOutputBoundary presenter) {
        this.dataAccess = dataAccess;
        this.presenter = presenter;
    }

    @Override
    public void execute(EditExpenseInputData inputData) {
        if (!dataAccess.hasExpense(inputData.getId())) {
            presenter.prepareFailView("That expense no longer exists.");
            return;
        }

        final double amount;
        try {
            amount = Double.parseDouble(inputData.getAmount().trim());
        } catch (NumberFormatException ex) {
            presenter.prepareFailView("Amount must be a number, e.g. 12.50");
            return;
        }
        if (amount <= 0) {
            presenter.prepareFailView("Amount must be greater than zero.");
            return;
        }

        final Category category;
        try {
            category = Category.fromDisplayName(inputData.getCategory());
        } catch (IllegalArgumentException ex) {
            presenter.prepareFailView("Please choose a valid category.");
            return;
        }

        final LocalDate date;
        try {
            date = LocalDate.parse(inputData.getDate().trim());
        } catch (DateTimeParseException ex) {
            presenter.prepareFailView("Date must be in YYYY-MM-DD format.");
            return;
        }

        dataAccess.updateExpense(new Expense(inputData.getId(), amount, category,
                inputData.getDescription().trim(), date));

        presenter.prepareSuccessView(new EditExpenseOutputData(amount, category.getDisplayName(),
                date.toString()));
    }
}
