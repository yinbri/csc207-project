package use_case.edit_expense;

/**
 * Output Boundary for the Edit Expense use case.
 */
public interface EditExpenseOutputBoundary {
    /**
     * Prepares the view after the expense was updated.
     *
     * @param outputData the updated expense
     */
    void prepareSuccessView(EditExpenseOutputData outputData);

    /**
     * Prepares the view when the expense could not be updated.
     *
     * @param errorMessage why it failed
     */
    void prepareFailView(String errorMessage);
}
