package interface_adapter;

/**
 * Something (the View Manager) that wants to know when the active view changes.
 */
public interface ViewManagerModelListener {

    /**
     * Update which view is currently being displayed.
     */
    void viewChanged();
}
