package view;

import interface_adapter.dashboard.DashboardState;
import interface_adapter.dashboard.DashboardViewModel;
import interface_adapter.dashboard.DashboardViewModelListener;
import interface_adapter.edit_expense.EditExpenseController;
import interface_adapter.view_summary.ViewSummaryController;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;

/**
 * The View Monthly Summary part of the dashboard: pick a month, then see that month's expenses,
 * budget, remaining amount, and category totals.
 */
public class SummaryPanel extends JPanel implements DashboardViewModelListener {
    private static final Color OK_GREEN = new Color(0, 128, 0);
    private static final Color OVER_RED = new Color(200, 0, 0);

    private final DashboardViewModel viewModel;
    private ViewSummaryController viewSummaryController;
    private EditExpenseController editExpenseController;

    private final JTextField monthField = new JTextField(8);
    private final JLabel budgetLabel = new JLabel();
    private final JLabel spentLabel = new JLabel();
    private final JLabel remainingLabel = new JLabel();
    private final JTextArea categoryArea = new JTextArea(7, 22);
    private final DefaultTableModel tableModel = new DefaultTableModel(
            new String[] {"Date", "Category", "Description", "Amount"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTable table = new JTable(tableModel);

    /**
     * Creates the panel and redraws it whenever the dashboard state changes.
     *
     * @param viewModel the dashboard view model
     */
    public SummaryPanel(DashboardViewModel viewModel) {
        this.viewModel = viewModel;
        this.viewModel.addListener(this);

        setLayout(new BorderLayout(10, 10));

        final JButton showMonth = new JButton("Show month");
        showMonth.addActionListener(evt -> {
            if (viewSummaryController != null) {
                viewSummaryController.execute(monthField.getText());
            }
        });

        final JPanel monthPanel = new JPanel();
        monthPanel.add(new JLabel("Month (YYYY-MM):"));
        monthPanel.add(monthField);
        monthPanel.add(showMonth);
        add(monthPanel, BorderLayout.NORTH);
        add(buildExpenseTable(), BorderLayout.CENTER);
        add(buildTotals(), BorderLayout.EAST);
    }

    private JPanel buildExpenseTable() {
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent evt) {
                if (evt.getClickCount() == 2 && table.getSelectedRow() >= 0) {
                    editSelectedExpense();
                }
            }
        });

        final JButton edit = new JButton("Edit selected expense");
        edit.addActionListener(evt -> editSelectedExpense());
        final JPanel buttons = new JPanel();
        buttons.add(edit);

        final JPanel panel = new JPanel(new BorderLayout());
        panel.add(new JScrollPane(table), BorderLayout.CENTER);
        panel.add(buttons, BorderLayout.SOUTH);
        return panel;
    }

    /**
     * Opens the edit form for the selected row. If the change is rejected, shows why and
     * reopens the form with what the user typed; if it succeeds, redraws the month.
     */
    private void editSelectedExpense() {
        final int selected = table.getSelectedRow();
        if (editExpenseController == null) {
            return;
        }
        if (selected < 0) {
            JOptionPane.showMessageDialog(this, "Select an expense in the table first.");
            return;
        }
        final String[] row = viewModel.getState().getExpenseRows().get(selected);
        final String id = row[DashboardState.ROW_ID];
        String[] values = {row[DashboardState.ROW_PLAIN_AMOUNT], row[1], row[2], row[0]};
        while (true) {
            values = EditExpenseDialog.show(this, values[0], values[1], values[2], values[3]);
            if (values == null) {
                return;
            }
            editExpenseController.execute(id, values[0], values[1], values[2], values[3]);
            final String error = viewModel.getState().getError();
            if (error.isEmpty()) {
                break;
            }
            JOptionPane.showMessageDialog(this, error, "Could not save",
                    JOptionPane.ERROR_MESSAGE);
        }
        if (viewSummaryController != null) {
            viewSummaryController.execute(viewModel.getState().getMonth());
        }
    }

    private JPanel buildTotals() {
        categoryArea.setEditable(false);
        remainingLabel.setFont(remainingLabel.getFont().deriveFont(Font.BOLD));

        final JPanel totals = new JPanel(new GridLayout(0, 2, 5, 5));
        totals.add(new JLabel("Budget:"));
        totals.add(budgetLabel);
        totals.add(new JLabel("Spent:"));
        totals.add(spentLabel);
        totals.add(new JLabel("Remaining:"));
        totals.add(remainingLabel);

        final JPanel summary = new JPanel(new BorderLayout(0, 8));
        summary.setPreferredSize(new Dimension(260, 0));
        summary.add(titled(totals, "This month"), BorderLayout.NORTH);
        summary.add(titled(new JScrollPane(categoryArea), "By category"), BorderLayout.CENTER);
        return summary;
    }

    private static JPanel titled(java.awt.Component content, String title) {
        final JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createTitledBorder(title));
        panel.add(content, BorderLayout.CENTER);
        return panel;
    }

    /**
     * Connects the Show month button to the use case.
     *
     * @param controller the view summary controller
     */
    public void setController(ViewSummaryController controller) {
        this.viewSummaryController = controller;
    }

    /**
     * Connects the Edit selected expense button (and double-click) to the Edit Expense use case.
     *
     * @param controller the edit expense controller
     */
    public void setEditExpenseController(EditExpenseController controller) {
        this.editExpenseController = controller;
    }

    @Override
    public void stateChanged() {
        final DashboardState state = viewModel.getState();
        monthField.setText(state.getMonth());
        budgetLabel.setText(state.getBudgetText());
        spentLabel.setText(state.getSpentText());
        remainingLabel.setText(state.getRemainingText());
        remainingLabel.setForeground(state.isOverBudget() ? OVER_RED : OK_GREEN);

        tableModel.setRowCount(0);
        for (String[] row : state.getExpenseRows()) {
            tableModel.addRow(row);
        }
        categoryArea.setText(String.join("\n", state.getCategoryLines()));
    }
}
