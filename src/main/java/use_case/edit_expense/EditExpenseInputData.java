package use_case.edit_expense;

/**
 * Input Data for the Edit Expense use case. Values are kept as the user typed them
 * so the interactor can validate them and report a helpful error.
 */
public class EditExpenseInputData {
    private final String id;
    private final String amount;
    private final String category;
    private final String description;
    private final String date;

    /**
     * Creates the input data.
     *
     * @param id the id of the expense being edited
     * @param amount the new amount, e.g. "12.50"
     * @param category the new category display name, e.g. "Food"
     * @param description the new description (may be empty)
     * @param date the new date in YYYY-MM-DD format
     */
    public EditExpenseInputData(String id, String amount, String category, String description,
                                String date) {
        this.id = id;
        this.amount = amount;
        this.category = category;
        this.description = description;
        this.date = date;
    }

    public String getId() {
        return id;
    }

    public String getAmount() {
        return amount;
    }

    public String getCategory() {
        return category;
    }

    public String getDescription() {
        return description;
    }

    public String getDate() {
        return date;
    }
}
