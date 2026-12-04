public class SalesTransaction extends Transaction {

    public SalesTransaction(String id, String batchID, String medicineID, int qty, String date) {
        super(id, batchID, medicineID, qty, date, "SALE");
    }

    @Override
    public void processTransaction(MedicineBatch batch) throws InventoryException {
        // Expired medicine must never be sold
        if (batch.isExpired()) {
            throw new InventoryException("Batch " + batch.getBatchID()
                    + " is expired and cannot be sold.");
        }
        batch.deductStock(getQuantity());
    }

    @Override
    public String getNote() {
        return "";
    }
}