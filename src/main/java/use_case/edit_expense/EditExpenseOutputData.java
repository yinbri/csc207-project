package use_case.edit_expense;

/**
 * Output Data for the Edit Expense use case.
 */
public class EditExpenseOutputData {
    private final double amount;
    private final String category;
    private final String date;

    /**
     * Creates the output data for an updated expense.
     *
     * @param amount the new amount
     * @param category the new category display name
     * @param date the new date in YYYY-MM-DD format
     */
    public EditExpenseOutputData(double amount, String category, String date) {
        this.amount = amount;
        this.category = category;
        this.date = date;
    }

    public double getAmount() {
        return amount;
    }

    public String getCategory() {
        return category;
    }

    public String getDate() {
        return date;
    }
}
