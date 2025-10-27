package pharmacy.ui;

import pharmacy.model.DataStorage;
import pharmacy.model.Medicine;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;
import java.awt.*;
import java.time.LocalDate;
import java.util.List;

/**
 * Panel to view all stock and check for expiry dates.
 */
public class StockPanel extends JPanel {

    private JTable stockTable;
    private DefaultTableModel tableModel;
    private TableRowSorter<DefaultTableModel> sorter;
    private JTextField searchField;

    public StockPanel() {
        setLayout(new BorderLayout(10, 10));

        // --- Top Panel: Search and Actions ---
        JPanel topPanel = new JPanel(new BorderLayout());

        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        searchPanel.add(new JLabel("Search Stock:"));
        searchField = new JTextField(30);
        searchPanel.add(searchField);
        topPanel.add(searchPanel, BorderLayout.WEST);

        JPanel actionPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton checkExpiryButton = new JButton("Check Expiring Soon (30 Days)");
        actionPanel.add(checkExpiryButton);
        topPanel.add(actionPanel, BorderLayout.EAST);

        add(topPanel, BorderLayout.NORTH);

        // --- Center Panel: Table ---
        String[] columnNames = {"Name", "Manufacturer", "Batch No", "Expiry Date", "Composition", "Sell Price", "Quantity"};
        tableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false; // Make table non-editable
            }
        };
        stockTable = new JTable(tableModel);
        sorter = new TableRowSorter<>(tableModel);
        stockTable.setRowSorter(sorter);

        // Add a listener to the search field to filter the table
        searchField.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
            public void changedUpdate(javax.swing.event.DocumentEvent e) { filter(); }
            public void removeUpdate(javax.swing.event.DocumentEvent e) { filter(); }
            public void insertUpdate(javax.swing.event.DocumentEvent e) { filter(); }
            private void filter() {
                String text = searchField.getText();
                if (text.trim().length() == 0) {
                    sorter.setRowFilter(null);
                } else {
                    sorter.setRowFilter(RowFilter.regexFilter("(?i)" + text));
                }
            }
        });

        add(new JScrollPane(stockTable), BorderLayout.CENTER);

        // --- Load Initial Data ---
        refreshStockTable();

        // --- Button Listener ---
        checkExpiryButton.addActionListener(e -> checkExpiry());
    }

    /**
     * This public method allows the MainFrame to refresh this panel when the tab is clicked.
     */
    public void refreshStockTable() {
        tableModel.setRowCount(0); // Clear existing rows
        for (Medicine med : DataStorage.getAllMedicines()) {
            tableModel.addRow(new Object[]{
                    med.getName(),
                    med.getManufacturer(),
                    med.getBatchNo(),
                    med.getExpiryDate().toString(),
                    med.getComposition(),
                    med.getSellingPrice(),
                    med.getQuantity()
            });
        }
    }

    /**
     * Checks for medicines expiring within 30 days and shows an alert.
     */
    private void checkExpiry() {
        LocalDate thirtyDaysFromNow = LocalDate.now().plusDays(30);
        List<Medicine> expiringMeds = DataStorage.getExpiringMedicines(thirtyDaysFromNow);

        if (expiringMeds.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "No medicines are expiring within the next 30 days.",
                    "Expiry Check",
                    JOptionPane.INFORMATION_MESSAGE);
        } else {
            StringBuilder message = new StringBuilder("The following medicines are expiring soon:\n\n");
            for (Medicine med : expiringMeds) {
                message.append(med.getName())
                        .append(" (Batch: ").append(med.getBatchNo())
                        .append(") - Expires: ").append(med.getExpiryDate())
                        .append("\n");
            }
            JOptionPane.showMessageDialog(this,
                    message.toString(),
                    "Expiry Alert!",
                    JOptionPane.WARNING_MESSAGE);
        }
    }
}