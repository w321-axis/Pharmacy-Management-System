package pharmacy.ui;

import javax.swing.*;
import javax.swing.event.ChangeEvent;
import javax.swing.event.ChangeListener;
import java.awt.*;

/**
 * The main application window.
 * Holds the JTabbedPane with all the functional panels.
 */
public class MainFrame extends JFrame {

    private JTabbedPane tabbedPane;
    private ManageMedicinesPanel manageMedicinesPanel;
    private BillingPanel billingPanel;
    private StockPanel stockPanel;

    public MainFrame() {
        // Set title with project and member details
        setTitle("Pharmacy Management System (Arundati Nair, Archi Mishra - Batch A3)");
        setSize(900, 700);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null); // Center the window

        tabbedPane = new JTabbedPane();

        // Create the panels
        manageMedicinesPanel = new ManageMedicinesPanel();
        billingPanel = new BillingPanel();
        stockPanel = new StockPanel();

        // Add panels to the tabbed pane
        tabbedPane.addTab("Manage Medicines", manageMedicinesPanel);
        tabbedPane.addTab("Point of Sale (Billing)", billingPanel);
        tabbedPane.addTab("Stock View", stockPanel);

        // Add a listener to refresh data when a tab is selected
        tabbedPane.addChangeListener(new ChangeListener() {
            @Override
            public void stateChanged(ChangeEvent e) {
                Component selectedPanel = tabbedPane.getSelectedComponent();
                if (selectedPanel == stockPanel) {
                    // When user clicks "Stock View", refresh its table
                    stockPanel.refreshStockTable();
                } else if (selectedPanel == billingPanel) {
                    // When user clicks "Billing", refresh the medicine dropdown
                    billingPanel.refreshMedicineDropdown();
                } else if (selectedPanel == manageMedicinesPanel) {
                    // When user clicks "Manage Medicines", refresh its table
                    manageMedicinesPanel.refreshMedicineTable();
                }
            }
        });

        add(tabbedPane);
    }
}