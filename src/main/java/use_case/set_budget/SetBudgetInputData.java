package use_case.set_budget;

/**
 * Input Data for the Set Budget use case.
 */
public class SetBudgetInputData {
    private final String month;
    private final String limit;

    /**
     * Creates the input data, keeping each value exactly as the user typed it.
     *
     * @param month the month in YYYY-MM format
     * @param limit the spending limit, e.g. "1500"
     */
    public SetBudgetInputData(String month, String limit) {
        this.month = month;
        this.limit = limit;
    }

    public String getMonth() {
        return month;
    }

    public String getLimit() {
        return limit;
    }
}
