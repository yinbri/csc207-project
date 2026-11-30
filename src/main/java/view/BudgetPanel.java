package view;

import interface_adapter.dashboard.DashboardViewModel;
import interface_adapter.set_budget.SetBudgetController;
import interface_adapter.view_summary.ViewSummaryController;
import java.awt.Component;
import java.awt.GridLayout;
import java.time.YearMonth;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;

/**
 * The form for the Set Monthly Budget use case: a month and a spending limit.
 * After a budget is saved, the monthly summary switches to that month so the new budget shows.
 */
public class BudgetPanel extends JPanel {
    private final DashboardViewModel viewModel;
    private SetBudgetController setBudgetController;
    private ViewSummaryController viewSummaryController;

    private final JTextField monthField = new JTextField(YearMonth.now().toString(), 8);
    private final JTextField limitField = new JTextField(8);

    /**
     * Creates the Set Monthly Budget form.
     *
     * @param viewModel the dashboard view model, used to check whether saving succeeded
     */
    public BudgetPanel(DashboardViewModel viewModel) {
        this.viewModel = viewModel;

        setLayout(new GridLayout(0, 2, 5, 5));
        setBorder(BorderFactory.createTitledBorder(
                "Monthly budget (" + DashboardViewModel.LOCAL_CURRENCY + ")"));
        setAlignmentX(Component.LEFT_ALIGNMENT);

        final JButton setBudget = new JButton("Set budget");
        setBudget.addActionListener(evt -> submit());

        add(new JLabel("Month (YYYY-MM):"));
        add(monthField);
        add(new JLabel("Limit:"));
        add(limitField);
        add(new JLabel());
        add(setBudget);
    }

    private void submit() {
        setBudgetController.execute(monthField.getText(), limitField.getText());
        if (viewModel.getState().getError().isEmpty() && viewSummaryController != null) {
            // Show the month whose budget was just set,
            // so the new budget and remaining amount appear.
            viewSummaryController.execute(monthField.getText());
        }
    }

    public void setSetBudgetController(SetBudgetController controller) {
        this.setBudgetController = controller;
    }

    /**
     * Lets the panel refresh the monthly summary after a budget is set.
     *
     * @param controller the view summary controller
     */
    public void setViewSummaryController(ViewSummaryController controller) {
        this.viewSummaryController = controller;
    }
}
