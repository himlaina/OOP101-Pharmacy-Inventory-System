public class StockInTransaction extends Transaction {

    private String supplierName;

    public StockInTransaction(String id, String batchID, String medicineID, int qty, String date, String supplierName) {
        super(id, batchID, medicineID, qty, date, "Stock-In");
        this.supplierName = supplierName;
    }

    @Override
    public void processTransaction(MedicineBatch batch) throws InventoryException {
        batch.addStock(getQuantity());
    }

    @Override
    public String getNote() {
        return supplierName;
    }
}