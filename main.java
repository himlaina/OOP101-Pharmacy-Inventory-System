import java.time.LocalDate;
import java.util.ArrayList;
import java.util.InputMismatchException;
import java.util.Scanner;

public class main {
    private static Scanner scanner = new Scanner(System.in);
    private static InventoryManager manager = new InventoryManager();

    private static final String[] CATEGORIES = {"Tablet", "Capsule", "Syrup", "Ointment"};

    public static void main(String[] args) {
        manager.loadData();
        showAlerts();

        int choice = -1;
        while (choice != 0) {
            displayMenu();
            choice = readInt("Enter choice: ");
            handleUserInput(choice);
        }

        manager.saveData();
        System.out.println("\nData saved. Thank you for using PharmAssist!");
        scanner.close();
    }

    // Main Menu //
    public static void displayMenu() {
        System.out.print("\n        PharmAssist    \n");
        System.out.print("  Pharmacy Management System  \n\n");

        System.out.println("[1] Medicine Management");
        System.out.println("[2] View All Medicine");
        System.out.println("[3] Search Medicine");
        System.out.println("[4] Filter by Category \n");
        System.out.println("[5] Record Stock In");
        System.out.println("[6] Record Sales");
        System.out.println("[7] Record Disposal \n");
        System.out.println("[8] View Batch Record");
        System.out.println("[9] Check Expiration Record");
        System.out.println("[10] View Low-Stock Medicines");
        System.out.println("[11] View Transaction Report");
        System.out.println("[12] Generate Inventory \n");
        System.out.println("[0] Save and Exit");
    }

    public static void handleUserInput(int choice) {
        try {
            switch (choice) {
                case 1:
                    medicineManagement();
                    break;
                case 2:
                    viewAllMedicine();
                    break;
                case 3:
                    searchMedicine();
                    break;
                case 4:
                    filterByCategory();
                    break;
                case 5:
                    recordStockIn();
                    break;
                case 6:
                    recordSales();
                    break;
                case 7:
                    recordDisposal();
                    break;
                case 8:
                    viewBatchRecord();
                    break;
                case 9:
                    checkExpirationRecord();
                    break;
                case 10:
                    viewLowStockMedicines();
                    break;
                case 11:
                    viewTransactionReport();
                    break;
                case 12:
                    generateInventory();
                    break;
                case 0:
                    break;   // the loop in main() will stop
                default:
                    System.out.println("Invalid choice. Please try again.");
            }
        } catch (InventoryException e) {
            System.out.println("Error: " + e.getMessage());
        } catch (InputMismatchException e) {
            System.out.println("Invalid input type. Please enter a valid number.");
        } catch (Exception e) {
            System.out.println("An unexpected error occurred: " + e.getMessage());
        }
    }

    // [1] Medicine Management
    public static void medicineManagement() throws InventoryException {
        System.out.println("\n--- MEDICINE MANAGEMENT ---");
        System.out.println("[1] Add Medicine");
        System.out.println("[2] Update Medicine");
        System.out.println("[3] Delete Medicine");
        System.out.println("[0] Back");
        int choice = readInt("Enter choice: ");

        switch (choice) {
            case 1:
                addMedicine();
                break;
            case 2:
                updateMedicine();
                break;
            case 3:
                deleteMedicine();
                break;
            case 0:
                break;
            default:
                System.out.println("Invalid choice.");
        }
    }

    public static void addMedicine() throws InventoryException {
        String name = readRequiredText("Name: ");
        String category = readCategory();
        int min = readInt("Minimum stock level: ");
        Medicine m = manager.addMedicine(name, category, min);
        manager.saveData();
        printMedicineSummary("MEDICINE ADDED", m);
    }

    public static void updateMedicine() throws InventoryException {
        printMedicines(manager.getMedicineList());
        String id = readText("\nMedicine ID to update: ");
        Medicine m = manager.findMedicine(id);
        if (m == null) {
            throw new InventoryException("Medicine not found.");
        }
        System.out.println("Current: " + m.getDetails());
        String name = readRequiredText("New name: ");
        String category = readCategory();
        int min = readInt("New minimum stock level: ");
        manager.updateMedicine(id, name, category, min);
        manager.saveData();
        printMedicineSummary("MEDICINE UPDATED", m);
    }

    public static void deleteMedicine() throws InventoryException {
        printMedicines(manager.getMedicineList());
        String id = readText("\nMedicine ID to delete: ");
        Medicine m = manager.findMedicine(id);
        if (m == null) {
            throw new InventoryException("Medicine not found.");
        }
        String confirm = readText("Delete " + m.getName() + " and its batches? (yes/no): ");
        if (confirm.equalsIgnoreCase("yes")) {
            manager.deleteMedicine(id);
            manager.saveData();
            System.out.println("Medicine deleted.");
        } else {
            System.out.println("Deletion cancelled.");
        }
    }

    // [2] to [4]
    public static void viewAllMedicine() {
        printMedicines(manager.getMedicineList());
    }

    public static void searchMedicine() {
        String keyword = readText("Enter medicine name or ID: ");
        printMedicines(manager.searchMedicine(keyword));
    }

    public static void filterByCategory() {
        String category = readCategory();
        printMedicines(manager.filterByCategory(category));
    }

    // [5] to [7]
    public static void recordStockIn() throws InventoryException {
        if (manager.getMedicineList().isEmpty()) {
            throw new InventoryException("No medicines registered yet. Add a medicine first.");
        }
        printMedicines(manager.getMedicineList());
        String id = readText("\nMedicine ID: ");
        Medicine m = manager.findMedicine(id);
        if (m == null) {
            throw new InventoryException("Medicine not found.");
        }
        int qty = readPositiveInt("Quantity received: ");
        LocalDate expiry = readDate("Expiration date (yyyy-mm-dd): ");
        String supplier = readRequiredText("Supplier name: ");
        // empty batch ID = the system creates a new batch ID automatically
        String batchID = manager.recordStockIn(m.getMedicineID(), "", qty, expiry, supplier);
        manager.saveData();

        System.out.println("\n--- STOCK-IN RECORDED ---");
        System.out.println("Medicine : " + m.getName() + " [" + m.getMedicineID() + "]");
        System.out.println("Batch ID : " + batchID + "  (new batch)");
        System.out.println("Quantity : " + qty);
        System.out.println("Expires  : " + expiry);
        System.out.println("Supplier : " + supplier);
    }

    public static void recordSales() throws InventoryException {
        String id = pickMedicineWithBatches("sell");
        String batchID = readText("\nBatch ID to sell from: ");
        int qty = readPositiveInt("Quantity sold: ");
        manager.recordSale(id, batchID, qty);
        manager.saveData();
        System.out.println("Sale recorded!");
    }

    public static void recordDisposal() throws InventoryException {
        String id = pickMedicineWithBatches("dispose");
        String batchID = readText("\nBatch ID to dispose from: ");
        int qty = readPositiveInt("Quantity to dispose: ");
        String reason = readRequiredText("Reason (expired/damaged/other): ");
        manager.recordDisposal(id, batchID, qty, reason);
        manager.saveData();
        System.out.println("Disposal recorded!");
    }

    // Shows the inventory, asks for a medicine ID, then shows that medicine's batches.
    // Returns the medicine ID the user chose.
    private static String pickMedicineWithBatches(String action) throws InventoryException {
        if (manager.getMedicineList().isEmpty()) {
            throw new InventoryException("No medicines registered yet.");
        }
        printMedicines(manager.getMedicineList());
        String id = readText("\nMedicine ID: ");
        Medicine m = manager.findMedicine(id);
        if (m == null) {
            throw new InventoryException("Medicine not found.");
        }
        ArrayList<MedicineBatch> batches = manager.getBatchesOf(m.getMedicineID());
        if (batches.isEmpty()) {
            throw new InventoryException(m.getName() + " has no batches to " + action + " from.");
        }
        System.out.println("\nBatches of " + m.getName() + ":");
        printBatches(batches);
        return m.getMedicineID();
    }

    // [8] to [12]
    public static void viewBatchRecord() {
        if (manager.getBatchList().isEmpty()) {
            System.out.println("No batches recorded yet.");
            return;
        }
        System.out.println("\n--- BATCH RECORD ---");
        printBatches(manager.getBatchList());
    }

    // Shows the batches that are Expired or Near Expiry (empty batches are skipped)
    public static void checkExpirationRecord() {
        ArrayList<MedicineBatch> flagged = new ArrayList<>();
        for (MedicineBatch b : manager.getBatchList()) {
            if (b.getQuantity() > 0 && !b.checkExpirationStatus().equals("Safe")) {
                flagged.add(b);
            }
        }
        if (flagged.isEmpty()) {
            System.out.println("No expired or near-expiry batches.");
            return;
        }
        System.out.println("\n                              EXPIRATION RECORD");
        printBatches(flagged);
    }

    public static void viewLowStockMedicines() {
        ArrayList<Medicine> low = manager.getLowStockAlerts();
        if (low.isEmpty()) {
            System.out.println("No low-stock medicines.");
            return;
        }
        System.out.println("\n                              LOW STOCK MEDICINES");
        System.out.println("ID        Name                     Category     MinStock  Usable  Restock");
        System.out.println("---------------------------------------------------------------------------");
        for (Medicine m : low) {
            System.out.printf("%-9s %-24s %-12s %-9d %-7d %d%n", m.getMedicineID(), fit(m.getName(), 24),
                    m.getCategory(), m.getMinStockLevel(), manager.getUsableStock(m.getMedicineID()),
                    manager.getRestockRecommendation(m));
        }
    }

    public static void viewTransactionReport() {
        if (manager.getTransactionHistory().isEmpty()) {
            System.out.println("No transactions yet.");
            return;
        }
        System.out.println("\n                              TRANSACTION REPORT");
        System.out.println("TxnID  Type      MedID     Name                     Batch     Qty     Date         Note");
        System.out.println("---------------------------------------------------------------------------------------------");
        for (Transaction t : manager.getTransactionHistory()) {
            String note = t.getNote().isEmpty() ? "-" : t.getNote();
            System.out.printf("%-6s %-9s %-9s %-24s %-9s %-7d %-12s %s%n", t.getTransactionID(), t.getType(),
                    t.getMedicineID(), fit(manager.getMedicineName(t.getMedicineID()), 24), t.getBatchID(),
                    t.getQuantity(), t.getDate(), note);
        }
    }

    public static void generateInventory() {
        manager.generateSummary();
    }

    // Display alerts for expired, near-expiry, and low-stock medicines
    public static void showAlerts() {
        int expired = manager.countBatches("Expired");
        int near = manager.countBatches("Near Expiry");
        int low = manager.getLowStockAlerts().size();
        if (expired > 0 || near > 0 || low > 0) {
            System.out.println("[ALERT] Expired batches: " + expired + " | Near expiry: " + near
                    + " | Low-stock medicines: " + low);
        }
    }

    public static void printMedicines(ArrayList<Medicine> list) {
        if (list.isEmpty()) {
            System.out.println("No medicines found.");
            return;
        }
        System.out.println("\nID        Name                     Category     MinStock  Usable");
        System.out.println("---------------------------------------------------------------");
        for (Medicine m : list) {
            System.out.printf("%-9s %-24s %-12s %-9d %-6d", m.getMedicineID(), fit(m.getName(), 24),
                    m.getCategory(), m.getMinStockLevel(), manager.getUsableStock(m.getMedicineID()));
            if (manager.isLowStock(m)) {
                System.out.print("  <-- LOW STOCK");
            }
            System.out.println();
        }
    }

    // Same table style for batch record, expiration record, sales and disposal
    public static void printBatches(ArrayList<MedicineBatch> list) {
        System.out.println("Batch ID  MedID     Name                     Qty     Expires      Status");
        System.out.println("---------------------------------------------------------------------------");
        for (MedicineBatch b : list) {
            System.out.printf("%-9s %-9s %-24s %-7d %-12s %s%n", b.getBatchID(), b.getMedicineID(),
                    fit(manager.getMedicineName(b.getMedicineID()), 24), b.getQuantity(),
                    b.getExpirationDate(), b.checkExpirationStatus());
        }
    }

    public static void printMedicineSummary(String title, Medicine m) {
        System.out.println("\n                              " + title);
        System.out.println("Medicine ID       : " + m.getMedicineID());
        System.out.println("Name              : " + m.getName());
        System.out.println("Category          : " + m.getCategory());
        System.out.println("Minimum stock     : " + m.getMinStockLevel());
        System.out.println("Recommended stock : " + m.getRequiredStockLevel());
    }
C1
    // Shows the category list and makes the user pick a number
    public static String readCategory() {
        System.out.println("Category:");
        for (int i = 0; i < CATEGORIES.length; i++) {
            System.out.println("  [" + (i + 1) + "] " + CATEGORIES[i]);
        }
        while (true) {
            int c = readInt("Choose category (1-" + CATEGORIES.length + "): ");
            if (c >= 1 && c <= CATEGORIES.length) {
                return CATEGORIES[c - 1];
            }
            System.out.println("Please choose a number from 1 to " + CATEGORIES.length + ".");
        }
    }

    public static String readText(String prompt) {
        System.out.print(prompt);
        if (!scanner.hasNextLine()) {
            manager.saveData();
            System.exit(0);
        }
        return scanner.nextLine().replace(",", " ").trim().replaceAll("\\s+", " ");
    }

    // Keeps asking until the user types something
    public static String readRequiredText(String prompt) {
        while (true) {
            String text = readText(prompt);
            if (!text.isEmpty()) {
                return text;
            }
            System.out.println("This cannot be empty.");
        }
    }

    // Whole number that is at least 1
    public static int readPositiveInt(String prompt) {
        while (true) {
            int n = readInt(prompt);
            if (n >= 1) {
                return n;
            }
            System.out.println("Quantity must be at least 1.");
        }
    }

    // Cuts text that is too long for its table column
    public static String fit(String text, int width) {
        if (text.length() <= width) {
            return text;
        }
        return text.substring(0, width - 3) + "...";
    }

    public static int readInt(String prompt) {
        while (true) {
            try {
                int n = Integer.parseInt(readText(prompt));
                if (n < 0) {
                    System.out.println("Please enter a non-negative number.");
                } else {
                    return n;
                }
            } catch (NumberFormatException e) {
                System.out.println("Invalid input! Please enter a whole number.");
            }
        }
    }

    public static LocalDate readDate(String prompt) {
        while (true) {
            try {
                return LocalDate.parse(readText(prompt));
            } catch (Exception e) {
                System.out.println("Invalid date! Use the format yyyy-mm-dd (example: 2027-03-31).");
            }
        }
    }
}