package view;

import interface_adapter.dashboard.DashboardViewModel;
import java.awt.Component;
import java.awt.GridLayout;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextField;

/**
 * A pop-up form for correcting an expense, filled in with its current values.
 */
public final class EditExpenseDialog {

    private EditExpenseDialog() {
    }

    /**
     * Shows the form and waits for the user.
     *
     * @param parent the component to centre the dialog on
     * @param amount the current plain amount, e.g. "2500"
     * @param category the current category name
     * @param description the current description
     * @param date the current date (YYYY-MM-DD)
     * @return the edited {amount, category, description, date}, or null if cancelled
     */
    public static String[] show(Component parent, String amount, String category,
                                String description, String date) {
        final JTextField amountField = new JTextField(amount, 10);
        final JComboBox<String> categoryBox =
                new JComboBox<>(DashboardViewModel.getCategoryOptions());
        categoryBox.setSelectedItem(category);
        final JTextField descriptionField = new JTextField(description, 16);
        final JTextField dateField = new JTextField(date, 10);

        final JPanel form = new JPanel(new GridLayout(0, 2, 5, 5));
        form.add(new JLabel("Amount (" + DashboardViewModel.LOCAL_CURRENCY + "):"));
        form.add(amountField);
        form.add(new JLabel("Category:"));
        form.add(categoryBox);
        form.add(new JLabel("Description:"));
        form.add(descriptionField);
        form.add(new JLabel("Date (YYYY-MM-DD):"));
        form.add(dateField);

        final int choice = JOptionPane.showConfirmDialog(parent, form, "Edit expense",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (choice != JOptionPane.OK_OPTION) {
            return null;
        }
        return new String[] {amountField.getText(), (String) categoryBox.getSelectedItem(),
            descriptionField.getText(), dateField.getText()};
    }
}
