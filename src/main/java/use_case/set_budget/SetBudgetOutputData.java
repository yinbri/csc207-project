package use_case.set_budget;

/**
 * Output Data for the Set Budget use case.
 */
public class SetBudgetOutputData {
    private final String month;
    private final double limit;

    /**
     * Creates the output data for a saved budget.
     *
     * @param month the month in YYYY-MM format
     * @param limit the spending limit that was saved
     */
    public SetBudgetOutputData(String month, double limit) {
        this.month = month;
        this.limit = limit;
    }

    public String getMonth() {
        return month;
    }

    public double getLimit() {
        return limit;
    }
}
