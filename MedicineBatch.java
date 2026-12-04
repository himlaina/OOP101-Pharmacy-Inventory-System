import java.time.LocalDate;

public class MedicineBatch {
    private String batchID;
    private String medicineID;
    private int quantity;
    private LocalDate expirationDate;

    public MedicineBatch(String batchID, String medicineID, int quantity, LocalDate expirationDate) {
        this.batchID = batchID;
        this.medicineID = medicineID;
        this.quantity = quantity;
        this.expirationDate = expirationDate;
    }

    public String getBatchID() { return batchID; }
    public String getMedicineID() { return medicineID; }
    public int getQuantity() { return quantity; }
    public LocalDate getExpirationDate() { return expirationDate; }

    public void updateQuantity(int amount) throws InventoryException {
        if (quantity + amount < 0) {
            throw new InventoryException("Batch quantity cannot be negative.");
        }
        quantity += amount;
    }

    public void addStock(int amount) throws InventoryException {
        if (amount <= 0) {
            throw new InventoryException("Quantity must be greater than 0.");
        }
        quantity += amount;
    }

    public void deductStock(int amount) throws InventoryException {
        if (amount <= 0) {
            throw new InventoryException("Quantity must be greater than 0.");
        }
        if (amount > quantity) {
            throw new InventoryException("Not enough stock in batch " + batchID
                    + " (available: " + quantity + ").");
        }
        quantity -= amount;
    }

    public boolean isExpired() {
        return expirationDate.isBefore(LocalDate.now());
    }

    public String checkExpirationStatus() {
        if (isExpired()) {
            return "Expired";
        }
        if (!expirationDate.isAfter(LocalDate.now().plusDays(30))) {
            return "Near Expiry";
        }
        return "Safe";
    }

    public String toFileString() {
        return batchID + "," + medicineID + "," + quantity + "," + expirationDate;
    }

    public static MedicineBatch fromFileString(String line) {
        String[] p = line.split(",");
        return new MedicineBatch(p[0], p[1], Integer.parseInt(p[2]), LocalDate.parse(p[3]));
    }
}
