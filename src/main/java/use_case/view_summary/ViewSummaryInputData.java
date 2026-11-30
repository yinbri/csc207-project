package use_case.view_summary;

/**
 * Input Data for the View Monthly Summary use case.
 */
public class ViewSummaryInputData {
    private final String month;

    /**
     * Creates the input data.
     *
     * @param month the month to summarize, in YYYY-MM format
     */
    public ViewSummaryInputData(String month) {
        this.month = month;
    }

    public String getMonth() {
        return month;
    }
}
