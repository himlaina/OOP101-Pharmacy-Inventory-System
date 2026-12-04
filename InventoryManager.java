import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.time.LocalDate;
import java.util.ArrayList;

public class InventoryManager {

    private ArrayList<Medicine> medicineList = new ArrayList<>();
    private ArrayList<MedicineBatch> batchList = new ArrayList<>();
    private ArrayList<Transaction> transactionHistory = new ArrayList<>();

    private static final String MED_FILE = "Medicines.txt";
    private static final String BATCH_FILE = "Batches.txt";
    private static final String TRANS_FILE = "Transactions.txt";

    // Sorting: Medicines A-Z by name
    private void sortMedicines() {
        medicineList.sort((a, b) -> a.getName().compareToIgnoreCase(b.getName()));
    }

    // Batches: medicine name A-Z, then earliest expiry first
    private void sortBatches() {
        batchList.sort((a, b) -> {
            int result = getMedicineName(a.getMedicineID()).compareToIgnoreCase(getMedicineName(b.getMedicineID()));
            if (result == 0) {
                result = a.getExpirationDate().compareTo(b.getExpirationDate());
            }
            return result;
        });
    }

    public String getMedicineName(String medicineID) {
        Medicine m = findMedicine(medicineID);
        return (m == null) ? "(deleted)" : m.getName();
    }

    // Capitalizes the first letter of every word
    private String capitalize(String text) {
        StringBuilder result = new StringBuilder();
        boolean newWord = true;
        for (char c : text.toCharArray()) {
            if (Character.isWhitespace(c)) {
                newWord = true;
                result.append(c);
            } else if (newWord) {
                result.append(Character.toUpperCase(c));
                newWord = false;
            } else {
                result.append(c);
            }
        }
        return result.toString();
    }

    // Medicine Management [1]
    public Medicine findMedicine(String id) {
        for (Medicine m : medicineList) {
            if (m.getMedicineID().equalsIgnoreCase(id)) {
                return m;
            }
        }
        return null;
    }

    // Makes the next medicine ID
    public String generateMedicineID() {
        int highest = 0;
        for (Medicine m : medicineList) {
            highest = Math.max(highest, getNumberPart(m.getMedicineID(), 'M'));
        }
        for (Transaction t : transactionHistory) {
            highest = Math.max(highest, getNumberPart(t.getMedicineID(), 'M'));
        }
        return String.format("M%03d", highest + 1);
    }

    // Makes the next batch ID
    public String generateBatchID() {
        int highest = 0;
        for (MedicineBatch b : batchList) {
            highest = Math.max(highest, getNumberPart(b.getBatchID(), 'B'));
        }
        for (Transaction t : transactionHistory) {
            highest = Math.max(highest, getNumberPart(t.getBatchID(), 'B'));
        }
        return String.format("B%03d", highest + 1);
    }

    private int getNumberPart(String id, char prefix) {
        try {
            if (id.length() > 1 && Character.toUpperCase(id.charAt(0)) == prefix) {
                return Integer.parseInt(id.substring(1));
            }
        } catch (NumberFormatException e) {}
        return 0;
    }

    // Adds a medicine with an automatic ID and returns it
    public Medicine addMedicine(String name, String category, int minStock) throws InventoryException {
        if (name.isBlank() || category.isBlank()) {
            throw new InventoryException("Name and category cannot be empty.");
        }
        // FIX 2: Prevent duplicate medicine names in the same category
        for (Medicine existing : medicineList) {
            if (existing.getName().equalsIgnoreCase(name.trim())
                    && existing.getCategory().equalsIgnoreCase(category)) {
                throw new InventoryException("Medicine already exists with ID " + existing.getMedicineID() + ".");
            }
        }
        Medicine m = new Medicine(generateMedicineID(), capitalize(name), category, minStock);
        medicineList.add(m);
        sortMedicines();
        return m;
    }

    public void updateMedicine(String id, String name, String category, int minStock) throws InventoryException {
        Medicine m = findMedicine(id);
        if (m == null) {
            throw new InventoryException("Medicine not found.");
        }
        if (name.isBlank() || category.isBlank()) {
            throw new InventoryException("Name and category cannot be empty.");
        }
        m.updateDetails(capitalize(name), category, minStock);
        sortMedicines();
    }

    // Deletes a medicine and all of its batches
    public void deleteMedicine(String id) throws InventoryException {
        Medicine m = findMedicine(id);
        if (m == null) {
            throw new InventoryException("Medicine not found.");
        }
        medicineList.remove(m);
        for (int i = batchList.size() - 1; i >= 0; i--) {
            if (batchList.get(i).getMedicineID().equalsIgnoreCase(id)) {
                batchList.remove(i);
            }
        }
    }

    public ArrayList<Medicine> getMedicineList() {
        return medicineList;
    }

    public ArrayList<Medicine> searchMedicine(String keyword) {
        ArrayList<Medicine> results = new ArrayList<>();
        for (Medicine m : medicineList) {
            if (m.getMedicineID().equalsIgnoreCase(keyword)
                    || m.getName().toLowerCase().contains(keyword.toLowerCase())) {
                results.add(m);
            }
        }
        return results;
    }

    public ArrayList<Medicine> filterByCategory(String category) {
        ArrayList<Medicine> results = new ArrayList<>();
        for (Medicine m : medicineList) {
            if (m.getCategory().equalsIgnoreCase(category)) {
                results.add(m);
            }
        }
        return results;
    }

    // Batches and Stock
    public MedicineBatch findBatch(String batchID) {
        for (MedicineBatch b : batchList) {
            if (b.getBatchID().equalsIgnoreCase(batchID)) {
                return b;
            }
        }
        return null;
    }

    public ArrayList<MedicineBatch> getBatchList() {
        sortBatches();
        return batchList;
    }

    public ArrayList<MedicineBatch> getBatchesOf(String medicineID) {
        sortBatches();
        ArrayList<MedicineBatch> results = new ArrayList<>();
        for (MedicineBatch b : batchList) {
            if (b.getMedicineID().equalsIgnoreCase(medicineID)) {
                results.add(b);
            }
        }
        return results;
    }

    // How many batches have the given status ("Expired", "Near Expiry", "Safe")
    public int countBatches(String status) {
        int count = 0;
        for (MedicineBatch b : batchList) {
            if (b.getQuantity() > 0 && b.checkExpirationStatus().equals(status)) {
                count++;
            }
        }
        return count;
    }

    // Total quantity in batches that are not expired
    public int getUsableStock(String medicineID) {
        int total = 0;
        for (MedicineBatch b : batchList) {
            if (b.getMedicineID().equalsIgnoreCase(medicineID) && !b.isExpired()) {
                total += b.getQuantity();
            }
        }
        return total;
    }

    public boolean isLowStock(Medicine m) {
        return getUsableStock(m.getMedicineID()) < m.getMinStockLevel();
    }

    public ArrayList<Medicine> getLowStockAlerts() {
        ArrayList<Medicine> results = new ArrayList<>();
        for (Medicine m : medicineList) {
            if (isLowStock(m)) {
                results.add(m);
            }
        }
        return results;
    }

    // Units needed to reach the required (recommended) level
    public int getRestockRecommendation(Medicine m) {
        int needed = m.getRequiredStockLevel() - getUsableStock(m.getMedicineID());
        return Math.max(needed, 0);
    }

    // Transactions
    private String nextTransactionID() {
        int highest = 0;
        for (Transaction t : transactionHistory) {
            String id = t.getTransactionID();
            try {
                if (id.startsWith("T")) {
                    highest = Math.max(highest, Integer.parseInt(id.substring(1)));
                }
            } catch (NumberFormatException e) {
                // ignore custom IDs
            }
        }
        return "T" + (highest + 1);
    }

    // Records new stock. 
    public String recordStockIn(String medicineID, String batchID, int qty, LocalDate expiry, String supplier) throws InventoryException {
        Medicine medicine = findMedicine(medicineID);
        if (medicine == null) {
            throw new InventoryException("Medicine not found. Add it first.");
        }
        if (qty <= 0) {
            throw new InventoryException("Quantity must be greater than 0.");
        }
        // FIX 1: Prevent stocking in already expired batches
        if (expiry.isBefore(LocalDate.now())) {
            throw new InventoryException("Cannot record stock-in for an already expired batch.");
        }
        if (batchID.isBlank()) {
            batchID = generateBatchID();
        }

        MedicineBatch batch = findBatch(batchID);
        boolean isNew = false;
        if (batch == null) {
            batch = new MedicineBatch(batchID, medicine.getMedicineID(), 0, expiry);
            isNew = true;
        } else if (!batch.getMedicineID().equalsIgnoreCase(medicine.getMedicineID())) {
            throw new InventoryException("That batch ID belongs to a different medicine.");
        } else if (!batch.getExpirationDate().equals(expiry)) {
            throw new InventoryException("Batch " + batchID + " already exists with expiry " + batch.getExpirationDate() + ".");
        }

        Transaction t = new StockInTransaction(nextTransactionID(), batch.getBatchID(), medicine.getMedicineID(), qty, LocalDate.now().toString(), supplier);
        t.processTransaction(batch);
        if (isNew) {
            batchList.add(batch);
        }
        transactionHistory.add(t);
        return batch.getBatchID();
    }

    public void recordSale(String medicineID, String batchID, int qty) throws InventoryException { 
        MedicineBatch batch = getBatchFor(medicineID, batchID);
        Transaction t = new SalesTransaction(nextTransactionID(), batch.getBatchID(),
                batch.getMedicineID(), qty, LocalDate.now().toString());
        t.processTransaction(batch);
        transactionHistory.add(t);
    }

    public void recordDisposal(String medicineID, String batchID, int qty, String reason) throws InventoryException {
        MedicineBatch batch = getBatchFor(medicineID, batchID);
        Transaction t = new DisposalTransaction(nextTransactionID(), batch.getBatchID(),
                batch.getMedicineID(), qty, LocalDate.now().toString(), reason);
        t.processTransaction(batch);
        transactionHistory.add(t);
    }

    private MedicineBatch getBatchFor(String medicineID, String batchID) throws InventoryException {
        if (findMedicine(medicineID) == null) {
            throw new InventoryException("Medicine not found.");
        }
        MedicineBatch batch = findBatch(batchID);
        if (batch == null) {
            throw new InventoryException("Batch not found.");
        }
        if (!batch.getMedicineID().equalsIgnoreCase(medicineID)) {
            throw new InventoryException("That batch belongs to a different medicine.");
        }
        return batch;
    }

    public ArrayList<Transaction> getTransactionHistory() {
        return transactionHistory;
    }

    public void generateSummary() {
        int usableUnits = 0;
        for (MedicineBatch b : batchList) {
            if (!b.isExpired()) {
                usableUnits += b.getQuantity();
            }
        }
        System.out.println("\n      INVENTORY SUMMARY");
        System.out.println("Registered medicines : " + medicineList.size());
        System.out.println("Total batches        : " + batchList.size());
        System.out.println("Usable units         : " + usableUnits);
        System.out.println("Expired batches      : " + countBatches("Expired"));
        System.out.println("Near-expiry batches  : " + countBatches("Near Expiry"));
        System.out.println("Low-stock medicines  : " + getLowStockAlerts().size());
        System.out.println("Transactions         : " + transactionHistory.size());
    }

    // File Saving and Loading

    public void saveData() {
        try {
            writeFile(MED_FILE, medicineList.stream().map(Medicine::toFileString).toList());
            writeFile(BATCH_FILE, batchList.stream().map(MedicineBatch::toFileString).toList());
            writeFile(TRANS_FILE, transactionHistory.stream().map(Transaction::toFileString).toList());
        } catch (IOException e) {
            System.out.println("Could not save data: " + e.getMessage());
        }
    }

    private void writeFile(String name, java.util.List<String> lines) throws IOException {
        try (PrintWriter w = new PrintWriter(new FileWriter(name))) {
            for (String line : lines) {
                w.println(line);
            }
        }
    }

    public void loadData() {
        for (String line : readLines(MED_FILE)) {
            try {
                medicineList.add(Medicine.fromFileString(line));
            } catch (Exception e) {
                System.out.println("Skipped a bad medicine record: " + line);
            }
        }
        for (String line : readLines(BATCH_FILE)) {
            try {
                batchList.add(MedicineBatch.fromFileString(line));
            } catch (Exception e) {
                System.out.println("Skipped a bad batch record: " + line);
            }
        }
        for (String line : readLines(TRANS_FILE)) {
            try {
                transactionHistory.add(Transaction.fromFileString(line));
            } catch (Exception e) {
                System.out.println("Skipped a bad transaction record: " + line);
            }
        }
        sortMedicines();
    }

    private ArrayList<String> readLines(String fileName) {
        ArrayList<String> lines = new ArrayList<>();
        File file = new File(fileName);
        if (!file.exists()) {
            return lines;
        }
        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = reader.readLine()) != null) {
                if (!line.isBlank()) {
                    lines.add(line);
                }
            }
        } catch (IOException e) {
            System.out.println("Could not read " + fileName);
        }
        return lines;
    }
}