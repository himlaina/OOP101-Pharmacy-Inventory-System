public abstract class Transaction {

    private String transactionID;
    private String batchID;
    private String medicineID;
    private int quantity;
    private String date;
    private String type;   // "STOCK-IN", "SALE", or "DISPOSAL"

    public Transaction(String transactionID, String batchID, String medicineID, int quantity, String date, String type) {
        this.transactionID = transactionID;
        this.batchID = batchID;
        this.medicineID = medicineID;
        this.quantity = quantity;
        this.date = date;
        this.type = type;
    }

    public String getTransactionID() { return transactionID; }
    public String getBatchID() { return batchID; }
    public String getMedicineID() { return medicineID; }
    public int getQuantity() { return quantity; }
    public String getDate() { return date; }
    public String getType() { return type; }

    // Every child class MUST write its own version of these two methods (polymorphism)
    public abstract void processTransaction(MedicineBatch batch) throws InventoryException;
    public abstract String getNote();

    public String getTransactionDetails() {
        return transactionID + " | " + type + " | " + medicineID + " | " + batchID
                + " | Qty: " + quantity + " | " + date + " | " + getNote();
    }

    public String toFileString() {
        return type + "," + transactionID + "," + batchID + "," + medicineID + ","
                + quantity + "," + date + "," + getNote();
    }

    // Reads one line from the file and creates the correct kind of transaction
    public static Transaction fromFileString(String line) {
        String[] parts = line.split(",", 7);
        String note = "";
        if (parts.length > 6) {
            note = parts[6];
        }
        int qty = Integer.parseInt(parts[4]);

        if (parts[0].equals("STOCK-IN")) {
            return new StockInTransaction(parts[1], parts[2], parts[3], qty, parts[5], note);
        } else if (parts[0].equals("SALE")) {
            return new SalesTransaction(parts[1], parts[2], parts[3], qty, parts[5]);
        } else {
            return new DisposalTransaction(parts[1], parts[2], parts[3], qty, parts[5], note);
        }
    }
}