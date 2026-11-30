package use_case.convert_currency;

import java.util.Map;

/**
 * Output Data for the View Spending in Home Currency use case.
 * All amounts are in the home currency.
 */
public class ConvertCurrencyOutputData {
    private final String localCurrency;
    private final String homeCurrency;
    private final double rate;
    private final boolean hasBudget;
    private final double budget;
    private final double totalSpent;
    private final double remaining;
    private final Map<String, Double> categoryTotals;

    /**
     * Creates the output data. All amounts are in the home currency.
     *
     * @param localCurrency the currency expenses are recorded in, e.g. "CAD"
     * @param homeCurrency the currency converted to, e.g. "CNY"
     * @param rate units of home currency per 1 unit of local currency
     * @param hasBudget whether a budget is set for the month
     * @param budget the budget (0 if none is set)
     * @param totalSpent the total spent
     * @param remaining budget minus spent (0 if no budget is set)
     * @param categoryTotals the amount spent per category display name
     */
    public ConvertCurrencyOutputData(String localCurrency, String homeCurrency, double rate,
                                     boolean hasBudget, double budget, double totalSpent,
                                     double remaining, Map<String, Double> categoryTotals) {
        this.localCurrency = localCurrency;
        this.homeCurrency = homeCurrency;
        this.rate = rate;
        this.hasBudget = hasBudget;
        this.budget = budget;
        this.totalSpent = totalSpent;
        this.remaining = remaining;
        this.categoryTotals = categoryTotals;
    }

    public String getLocalCurrency() {
        return localCurrency;
    }

    public String getHomeCurrency() {
        return homeCurrency;
    }

    public double getRate() {
        return rate;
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

    public Map<String, Double> getCategoryTotals() {
        return categoryTotals;
    }
}
