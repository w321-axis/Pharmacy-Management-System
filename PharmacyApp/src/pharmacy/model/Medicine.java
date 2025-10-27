package pharmacy.model;

import java.time.LocalDate;

/**
 * Model class for a Medicine.
 * This is a simple POJO (Plain Old Java Object).
 */
public class Medicine {
    private String name;
    private String manufacturer;
    private String batchNo;
    private LocalDate expiryDate;
    private String composition;
    private double purchasePrice;
    private double sellingPrice;
    private int quantity;

    public Medicine(String name, String manufacturer, String batchNo, LocalDate expiryDate,
                    String composition, double purchasePrice, double sellingPrice, int quantity) {
        this.name = name;
        this.manufacturer = manufacturer;
        this.batchNo = batchNo;
        this.expiryDate = expiryDate;
        this.composition = composition;
        this.purchasePrice = purchasePrice;
        this.sellingPrice = sellingPrice;
        this.quantity = quantity;
    }

    // --- Getters ---
    public String getName() { return name; }
    public String getManufacturer() { return manufacturer; }
    public String getBatchNo() { return batchNo; }
    public LocalDate getExpiryDate() { return expiryDate; }
    public String getComposition() { return composition; }
    public double getPurchasePrice() { return purchasePrice; }
    public double getSellingPrice() { return sellingPrice; }
    public int getQuantity() { return quantity; }

    // --- Setters ---
    // Only quantity needs a setter for billing. Other fields are updated by replacing the object.
    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }

    // Setters for updating fields
    public void setName(String name) { this.name = name; }
    public void setManufacturer(String manufacturer) { this.manufacturer = manufacturer; }
    public void setBatchNo(String batchNo) { this.batchNo = batchNo; }
    public void setExpiryDate(LocalDate expiryDate) { this.expiryDate = expiryDate; }
    public void setComposition(String composition) { this.composition = composition; }
    public void setPurchasePrice(double purchasePrice) { this.purchasePrice = purchasePrice; }
    public void setSellingPrice(double sellingPrice) { this.sellingPrice = sellingPrice; }

    /**
     * Used by JComboBox in the BillingPanel.
     */
    @Override
    public String toString() {
        return name + " (" + manufacturer + ")";
    }
}