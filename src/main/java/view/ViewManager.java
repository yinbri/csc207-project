package view;

import interface_adapter.ViewManagerModel;
import interface_adapter.ViewManagerModelListener;
import java.awt.CardLayout;
import javax.swing.JPanel;

/**
 * The View Manager for the sign in window. It listens for changes in the
 * ViewManagerModel and updates which View should be visible.
 */
public class ViewManager implements ViewManagerModelListener {
    private final CardLayout cardLayout;
    private final JPanel views;
    private final ViewManagerModel viewManagerModel;

    /**
     * Creates the view manager and starts listening to the model.
     *
     * @param views the panel holding one card per view
     * @param cardLayout the layout that shows one card at a time
     * @param viewManagerModel the model holding the name of the active view
     */
    public ViewManager(JPanel views, CardLayout cardLayout, ViewManagerModel viewManagerModel) {
        this.views = views;
        this.cardLayout = cardLayout;
        this.viewManagerModel = viewManagerModel;
        this.viewManagerModel.addListener(this);
    }

    @Override
    public void viewChanged() {
        cardLayout.show(views, viewManagerModel.getCurrentViewName());
    }
}
