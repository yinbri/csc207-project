package use_case.edit_expense;

/**
 * Input Boundary for the Edit Expense use case.
 */
public interface EditExpenseInputBoundary {
    /**
     * Replaces an existing expense with corrected details.
     *
     * @param inputData which expense to change and its new details
     */
    void execute(EditExpenseInputData inputData);
}
