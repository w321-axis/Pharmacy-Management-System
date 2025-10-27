package pharmacy.ui;

import pharmacy.model.DataStorage;
import pharmacy.model.Medicine;

import javax.swing.*;
import javax.swing.event.ListSelectionEvent;
import javax.swing.event.ListSelectionListener;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.Vector;

/**
 * Panel for Medicine Management (Add, Update, Delete, Search).
 */
public class ManageMedicinesPanel extends JPanel {

    private JTable medicineTable;
    private DefaultTableModel tableModel;
    private TableRowSorter<DefaultTableModel> sorter;

    private JTextField searchField;
    private JTextField nameField, mfgField, batchField, expiryField, compField, purchasePriceField, sellPriceField, qtyField;
    private JButton addButton, updateButton, deleteButton, clearButton;

    public ManageMedicinesPanel() {
        setLayout(new BorderLayout(10, 10));

        // --- Top Panel: Search ---
        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        searchPanel.add(new JLabel("Search Medicine:"));
        searchField = new JTextField(30);
        searchPanel.add(searchField);
        add(searchPanel, BorderLayout.NORTH);

        // --- Center Panel: Table ---
        String[] columnNames = {"Name", "Manufacturer", "Batch No", "Expiry Date", "Composition", "Sell Price", "Qty"};
        tableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false; // Make table non-editable
            }
        };
        medicineTable = new JTable(tableModel);
        sorter = new TableRowSorter<>(tableModel);
        medicineTable.setRowSorter(sorter);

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

        add(new JScrollPane(medicineTable), BorderLayout.CENTER);

        // --- Bottom Panel: Form for Add/Update ---
        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBorder(BorderFactory.createTitledBorder("Medicine Details"));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // Row 1
        gbc.gridx = 0; gbc.gridy = 0;
        formPanel.add(new JLabel("Name:"), gbc);
        gbc.gridx = 1; gbc.gridy = 0; gbc.gridwidth = 3;
        nameField = new JTextField(30);
        formPanel.add(nameField, gbc);

        // Row 2
        gbc.gridx = 0; gbc.gridy = 1; gbc.gridwidth = 1;
        formPanel.add(new JLabel("Manufacturer:"), gbc);
        gbc.gridx = 1; gbc.gridy = 1;
        mfgField = new JTextField(15);
        formPanel.add(mfgField, gbc);

        gbc.gridx = 2; gbc.gridy = 1;
        formPanel.add(new JLabel("Batch No:"), gbc);
        gbc.gridx = 3; gbc.gridy = 1;
        batchField = new JTextField(10);
        formPanel.add(batchField, gbc);

        // Row 3
        gbc.gridx = 0; gbc.gridy = 2;
        formPanel.add(new JLabel("Expiry (YYYY-MM-DD):"), gbc);
        gbc.gridx = 1; gbc.gridy = 2;
        expiryField = new JTextField(15);
        formPanel.add(expiryField, gbc);

        gbc.gridx = 2; gbc.gridy = 2;
        formPanel.add(new JLabel("Quantity:"), gbc);
        gbc.gridx = 3; gbc.gridy = 2;
        qtyField = new JTextField(10);
        formPanel.add(qtyField, gbc);

        // Row 4
        gbc.gridx = 0; gbc.gridy = 3;
        formPanel.add(new JLabel("Purchase Price:"), gbc);
        gbc.gridx = 1; gbc.gridy = 3;
        purchasePriceField = new JTextField(15);
        formPanel.add(purchasePriceField, gbc);

        gbc.gridx = 2; gbc.gridy = 3;
        formPanel.add(new JLabel("Selling Price:"), gbc);
        gbc.gridx = 3; gbc.gridy = 3;
        sellPriceField = new JTextField(10);
        formPanel.add(sellPriceField, gbc);

        // Row 5
        gbc.gridx = 0; gbc.gridy = 4;
        formPanel.add(new JLabel("Composition:"), gbc);
        gbc.gridx = 1; gbc.gridy = 4; gbc.gridwidth = 3;
        compField = new JTextField(30);
        formPanel.add(compField, gbc);

        // Row 6: Buttons
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        addButton = new JButton("Add New");
        updateButton = new JButton("Update Selected");
        deleteButton = new JButton("Delete Selected");
        clearButton = new JButton("Clear Fields");
        buttonPanel.add(addButton);
        buttonPanel.add(updateButton);
        buttonPanel.add(deleteButton);
        buttonPanel.add(clearButton);

        gbc.gridx = 0; gbc.gridy = 5; gbc.gridwidth = 4;
        formPanel.add(buttonPanel, gbc);

        add(formPanel, BorderLayout.SOUTH);

        // --- Load Initial Data ---
        refreshMedicineTable();

        // --- Add Listeners ---

        // Table selection listener
        medicineTable.getSelectionModel().addListSelectionListener(new ListSelectionListener() {
            @Override
            public void valueChanged(ListSelectionEvent e) {
                if (!e.getValueIsAdjusting() && medicineTable.getSelectedRow() != -1) {
                    populateFormFromTable();
                }
            }
        });

        // Button Listeners
        clearButton.addActionListener(e -> clearForm());
        addButton.addActionListener(e -> addMedicine());
        updateButton.addActionListener(e -> updateMedicine());
        deleteButton.addActionListener(e -> deleteMedicine());
    }

    /**
     * Refreshes the JTable with data from DataStorage.
     */
    public void refreshMedicineTable() {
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
     * Fills the form fields when a table row is selected.
     */
    private void populateFormFromTable() {
        int selectedRow = medicineTable.getSelectedRow();
        if (selectedRow == -1) return;

        // Convert view index to model index in case of sorting
        int modelRow = medicineTable.convertRowIndexToModel(selectedRow);
        String medicineName = (String) tableModel.getValueAt(modelRow, 0);

        // Find the full Medicine object from DataStorage
        Medicine med = DataStorage.findMedicineByName(medicineName);
        if (med == null) return; // Should not happen

        nameField.setText(med.getName());
        mfgField.setText(med.getManufacturer());
        batchField.setText(med.getBatchNo());
        expiryField.setText(med.getExpiryDate().toString());
        compField.setText(med.getComposition());
        purchasePriceField.setText(String.valueOf(med.getPurchasePrice()));
        sellPriceField.setText(String.valueOf(med.getSellingPrice()));
        qtyField.setText(String.valueOf(med.getQuantity()));
    }

    /**
     * Clears all text fields in the form.
     */
    private void clearForm() {
        nameField.setText("");
        mfgField.setText("");
        batchField.setText("");
        expiryField.setText("");
        compField.setText("");
        purchasePriceField.setText("");
        sellPriceField.setText("");
        qtyField.setText("");
        medicineTable.clearSelection();
    }

    /**
     * Validates form data and adds a new medicine.
     */
    private void addMedicine() {
        try {
            String name = nameField.getText();
            String mfg = mfgField.getText();
            String batch = batchField.getText();
            LocalDate expiry = LocalDate.parse(expiryField.getText());
            String comp = compField.getText();
            double pPrice = Double.parseDouble(purchasePriceField.getText());
            double sPrice = Double.parseDouble(sellPriceField.getText());
            int qty = Integer.parseInt(qtyField.getText());

            if (name.isEmpty() || mfg.isEmpty() || batch.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Please fill all fields.", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            // Check if medicine already exists
            if (DataStorage.findMedicineByName(name) != null) {
                JOptionPane.showMessageDialog(this, "Medicine with this name already exists.", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            Medicine newMed = new Medicine(name, mfg, batch, expiry, comp, pPrice, sPrice, qty);
            DataStorage.addMedicine(newMed);
            refreshMedicineTable();
            clearForm();
            JOptionPane.showMessageDialog(this, "Medicine added successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);

        } catch (DateTimeParseException ex) {
            JOptionPane.showMessageDialog(this, "Invalid Date Format. Please use YYYY-MM-DD.", "Error", JOptionPane.ERROR_MESSAGE);
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Invalid Number. Please check prices and quantity.", "Error", JOptionPane.ERROR_MESSAGE);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "An error occurred: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    /**
     * Validates form data and updates an existing medicine.
     */
    private void updateMedicine() {
        int selectedRow = medicineTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Please select a medicine from the table to update.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        // Get the original name from the table
        int modelRow = medicineTable.convertRowIndexToModel(selectedRow);
        String originalName = (String) tableModel.getValueAt(modelRow, 0);
        Medicine medToUpdate = DataStorage.findMedicineByName(originalName);

        if (medToUpdate == null) {
            JOptionPane.showMessageDialog(this, "Could not find the selected medicine to update.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        try {
            // Update the medicine object with new values from the form
            medToUpdate.setName(nameField.getText());
            medToUpdate.setManufacturer(mfgField.getText());
            medToUpdate.setBatchNo(batchField.getText());
            medToUpdate.setExpiryDate(LocalDate.parse(expiryField.getText()));
            medToUpdate.setComposition(compField.getText());
            medToUpdate.setPurchasePrice(Double.parseDouble(purchasePriceField.getText()));
            medToUpdate.setSellingPrice(Double.parseDouble(sellPriceField.getText()));
            medToUpdate.setQuantity(Integer.parseInt(qtyField.getText()));

            refreshMedicineTable();
            clearForm();
            JOptionPane.showMessageDialog(this, "Medicine updated successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);

        } catch (DateTimeParseException ex) {
            JOptionPane.showMessageDialog(this, "Invalid Date Format. Please use YYYY-MM-DD.", "Error", JOptionPane.ERROR_MESSAGE);
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Invalid Number. Please check prices and quantity.", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    /**
     * Deletes the selected medicine.
     */
    private void deleteMedicine() {
        int selectedRow = medicineTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Please select a medicine from the table to delete.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        int modelRow = medicineTable.convertRowIndexToModel(selectedRow);
        String medicineName = (String) tableModel.getValueAt(modelRow, 0);

        int confirm = JOptionPane.showConfirmDialog(this,
                "Are you sure you want to delete '" + medicineName + "'?",
                "Confirm Deletion",
                JOptionPane.YES_NO_OPTION);

        if (confirm == JOptionPane.YES_OPTION) {
            Medicine medToDelete = DataStorage.findMedicineByName(medicineName);
            if (medToDelete != null) {
                DataStorage.deleteMedicine(medToDelete);
                refreshMedicineTable();
                clearForm();
                JOptionPane.showMessageDialog(this, "Medicine deleted.", "Success", JOptionPane.INFORMATION_MESSAGE);
            }
        }
    }
}