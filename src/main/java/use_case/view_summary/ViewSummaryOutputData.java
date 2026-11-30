package use_case.view_summary;

import java.util.List;
import java.util.Map;

/**
 * Output Data for the View Monthly Summary use case.
 */
public class ViewSummaryOutputData {
    private final String month;
    private final boolean hasBudget;
    private final double budget;
    private final double totalSpent;
    private final double remaining;
    private final boolean overBudget;
    private final Map<String, Double> categoryTotals;
    private final List<ExpenseRow> expenses;

    /**
     * Creates the output data. All amounts are in the local currency.
     *
     * @param month the month in YYYY-MM format
     * @param hasBudget whether a budget is set for the month
     * @param budget the budget (0 if none is set)
     * @param totalSpent the total spent
     * @param remaining budget minus spent (0 if no budget is set)
     * @param overBudget whether spending is above the budget
     * @param categoryTotals the amount spent per category display name
     * @param expenses the month's expenses, oldest first
     */
    public ViewSummaryOutputData(String month, boolean hasBudget, double budget, double totalSpent,
                                 double remaining, boolean overBudget,
                                 Map<String, Double> categoryTotals, List<ExpenseRow> expenses) {
        this.month = month;
        this.hasBudget = hasBudget;
        this.budget = budget;
        this.totalSpent = totalSpent;
        this.remaining = remaining;
        this.overBudget = overBudget;
        this.categoryTotals = categoryTotals;
        this.expenses = expenses;
    }

    public String getMonth() {
        return month;
    }

    /**
     * Returns whether a budget is set for the month.
     *
     * @return true if a budget is set
     */
    public boolean hasBudget() {
        return hasBudget;
    }

    public double getBudget() {
        return budget;
    }

    public double getTotalSpent() {
        return totalSpent;
    }

    public double getRemaining() {
        return remaining;
    }

    public boolean isOverBudget() {
        return overBudget;
    }

    public Map<String, Double> getCategoryTotals() {
        return categoryTotals;
    }

    public List<ExpenseRow> getExpenses() {
        return expenses;
    }
}
