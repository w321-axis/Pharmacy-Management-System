package pharmacy.ui;

import pharmacy.model.DataStorage;
import pharmacy.model.Medicine;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.text.DecimalFormat;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Panel for Billing and Point of Sale (POS).
 */
public class BillingPanel extends JPanel {

    private JComboBox<Medicine> medicineComboBox;
    private JSpinner quantitySpinner;
    private JButton addToBillButton;
    private JTable billTable;
    private DefaultTableModel billTableModel;
    private JLabel totalAmountLabel;
    private JButton generateInvoiceButton;

    private List<Medicine> allMedicines;
    private double currentBillTotal = 0.0;
    private static final DecimalFormat df = new DecimalFormat("0.00");

    public BillingPanel() {
        setLayout(new BorderLayout(10, 10));

        // --- Top Panel: Add Item ---
        JPanel addItemPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        addItemPanel.setBorder(BorderFactory.createTitledBorder("Add to Bill"));

        addItemPanel.add(new JLabel("Select Medicine:"));
        medicineComboBox = new JComboBox<>();
        medicineComboBox.setPreferredSize(new Dimension(300, 25));
        addItemPanel.add(medicineComboBox);

        addItemPanel.add(new JLabel("Quantity:"));
        // Spinner for quantity, min value 1
        quantitySpinner = new JSpinner(new SpinnerNumberModel(1, 1, 999, 1));
        addItemPanel.add(quantitySpinner);

        addToBillButton = new JButton("Add to Bill");
        addItemPanel.add(addToBillButton);

        add(addItemPanel, BorderLayout.NORTH);

        // --- Center Panel: Current Bill Table ---
        String[] columnNames = {"Medicine Name", "Quantity", "Price", "Total"};
        billTableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        billTable = new JTable(billTableModel);
        add(new JScrollPane(billTable), BorderLayout.CENTER);

        // --- Bottom Panel: Total and Generate Invoice ---
        JPanel bottomPanel = new JPanel(new BorderLayout());
        totalAmountLabel = new JLabel("Total Amount: 0.00");
        totalAmountLabel.setFont(new Font("Arial", Font.BOLD, 18));
        totalAmountLabel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        bottomPanel.add(totalAmountLabel, BorderLayout.WEST);

        generateInvoiceButton = new JButton("Generate Invoice");
        generateInvoiceButton.setFont(new Font("Arial", Font.BOLD, 16));
        generateInvoiceButton.setMargin(new Insets(10, 10, 10, 10));
        bottomPanel.add(generateInvoiceButton, BorderLayout.EAST);

        add(bottomPanel, BorderLayout.SOUTH);

        // --- Load Data ---
        refreshMedicineDropdown();

        // --- Action Listeners ---
        addToBillButton.addActionListener(e -> addItemToBill());
        generateInvoiceButton.addActionListener(e -> generateInvoice());
    }

    /**
     * This public method allows the MainFrame to refresh this panel when the tab is clicked.
     */
    public void refreshMedicineDropdown() {
        medicineComboBox.removeAllItems(); // Clear old items
        allMedicines = DataStorage.getAllMedicines();
        for (Medicine med : allMedicines) {
            if (med.getQuantity() > 0) { // Only show items that are in stock
                medicineComboBox.addItem(med);
            }
        }
    }

    /**
     * Adds the selected item to the bill JTable.
     */
    private void addItemToBill() {
        Medicine selectedMed = (Medicine) medicineComboBox.getSelectedItem();
        int quantity = (Integer) quantitySpinner.getValue();

        if (selectedMed == null) {
            JOptionPane.showMessageDialog(this, "Please select a medicine.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        // Check for sufficient stock
        if (quantity > selectedMed.getQuantity()) {
            JOptionPane.showMessageDialog(this,
                    "Insufficient stock for " + selectedMed.getName() + ". Only " + selectedMed.getQuantity() + " available.",
                    "Stock Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        double price = selectedMed.getSellingPrice();
        double itemTotal = price * quantity;

        // Add to bill table
        billTableModel.addRow(new Object[]{
                selectedMed.getName(),
                quantity,
                df.format(price),
                df.format(itemTotal)
        });

        // Update total
        currentBillTotal += itemTotal;
        totalAmountLabel.setText("Total Amount: " + df.format(currentBillTotal));
    }

    /**
     * Finalizes the sale, updates stock, and shows an invoice.
     */
    private void generateInvoice() {
        if (billTableModel.getRowCount() == 0) {
            JOptionPane.showMessageDialog(this, "The bill is empty.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        // --- 1. Build the Invoice Text ---
        StringBuilder invoiceText = new StringBuilder();
        invoiceText.append("     *** PHARMACY INVOICE ***\n");
        invoiceText.append("------------------------------------------\n");
        invoiceText.append("Date: ").append(LocalDate.now()).append("\n");
        invoiceText.append("------------------------------------------\n");
        invoiceText.append(String.format("%-20s %5s %7s %8s\n", "Item", "Qty", "Price", "Total"));
        invoiceText.append("------------------------------------------\n");

        // --- 2. Update Stock in DataStorage (This is the critical part) ---
        for (int i = 0; i < billTableModel.getRowCount(); i++) {
            String medName = (String) billTableModel.getValueAt(i, 0);
            int quantitySold = (Integer) billTableModel.getValueAt(i, 1);
            String price = (String) billTableModel.getValueAt(i, 2);
            String total = (String) billTableModel.getValueAt(i, 3);

            // Find the medicine in the main list and decrease its stock
            Medicine med = DataStorage.findMedicineByName(medName);
            if (med != null) {
                med.setQuantity(med.getQuantity() - quantitySold);
            }

            // Add to invoice text
            invoiceText.append(String.format("%-20s %5d %7s %8s\n", medName, quantitySold, price, total));
        }

        invoiceText.append("------------------------------------------\n");
        invoiceText.append(String.format("GRAND TOTAL: %33s\n", df.format(currentBillTotal)));
        invoiceText.append("\n     *** Thank You! ***\n");

        // --- 3. Show Invoice in a JTextArea within a JDialog ---
        JTextArea textArea = new JTextArea(invoiceText.toString());
        textArea.setFont(new Font("Monospaced", Font.PLAIN, 12));
        textArea.setEditable(false);
        JScrollPane scrollPane = new JScrollPane(textArea);
        scrollPane.setPreferredSize(new Dimension(400, 300));
        JOptionPane.showMessageDialog(this, scrollPane, "Invoice Generated", JOptionPane.INFORMATION_MESSAGE);

        // --- 4. Clear the Bill ---
        billTableModel.setRowCount(0);
        currentBillTotal = 0.0;
        totalAmountLabel.setText("Total Amount: 0.00");
        refreshMedicineDropdown(); // Refresh dropdown to remove out-of-stock items
    }
}