public class MedicineBatch {
    private String batchID;
    private String medicineID;
    private int quantity;
    private String expiryDate; // Format: YYYY-MM-DD
    private String dateReceived; // Format: YYYY-MM-DD

    public MedicineBatch(String batchID, String medicineID, int quantity, String expiryDate, String dateReceived) {
        this.batchID = batchID;
        this.medicineID = medicineID;
        this.quantity = quantity;
        this.expiryDate = expiryDate;
        this.dateReceived = dateReceived;
    }

    // Getters for retrieving batch details //
    public String getBatchID() { return batchID; }
    public String getMedicineID() { return medicineID; }
    public int getQuantity() { return quantity; }
    public String getExpiryDate() { return expiryDate; }
    public String getDateReceived() { return dateReceived; }

    // Helper method to check if the batch is out of stock //
    public boolean isDepleted() {
        return quantity <= 0;
    }

    // Setters for updating batch details //
    public void setBatchID(String batchID) { this.batchID = batchID; }
    public void setMedicineID(String medicineID) { this.medicineID = medicineID; }
    public void setQuantity(int quantity) { this.quantity = quantity; }
    public void setExpiryDate(String expiryDate) { this.expiryDate = expiryDate; }
    public void setDateReceived(String dateReceived) { this.dateReceived = dateReceived; }

    public void updateBatch(int quantity, String expiryDate, String dateReceived) {
        this.quantity = quantity;
        this.expiryDate = expiryDate;
        this.dateReceived = dateReceived;
    }

    // Adjust stock when dispensing or restocking //
    public void deductStock(int amount) {
        if (amount > 0 && amount <= quantity) {
            this.quantity -= amount;
        }
    }

    public String getDetails() {
        return "Batch ID: " + batchID + ", Medicine ID: " + medicineID + ", Quantity: " + quantity + 
               ", Expiry Date: " + expiryDate + ", Date Received: " + dateReceived;
    }

    // To save file //
    public String toFileString() {
        return batchID + "," + medicineID + "," + quantity + "," + expiryDate + "," + dateReceived;
    }
}
