package use_case.edit_expense;

import entity.Expense;

/**
 * Data access needed by the Edit Expense use case.
 */
public interface EditExpenseDataAccessInterface {
    /**
     * Returns whether an expense with this id has been saved.
     *
     * @param id the expense id
     * @return true if it exists
     */
    boolean hasExpense(String id);

    /**
     * Replaces the saved expense that has the same id as the given expense.
     * Only call this if hasExpense(expense.getId()) is true.
     *
     * @param expense the corrected expense
     */
    void updateExpense(Expense expense);
}
