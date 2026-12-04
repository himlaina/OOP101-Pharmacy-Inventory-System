public class DisposalTransaction extends Transaction {

    private String reason;

    public DisposalTransaction(String id, String batchID, String medicineID, int qty, String date, String reason) {
        super(id, batchID, medicineID, qty, date, "DISPOSAL");
        this.reason = reason;
    }

    @Override
    public void processTransaction(MedicineBatch batch) throws InventoryException {
        batch.deductStock(getQuantity());   
    }

    @Override
    public String getNote() {
        return reason;
    }
}