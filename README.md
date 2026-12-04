# PharmAssist: A Java-Based Pharmacy Batch Inventory and Expiration Tracking System

## Project Description

PharmAssist is a Java-based console application designed to help small-scale pharmacies manage medicine records, monitor stock batches, track expiration dates, and record stock-in and stock-out transactions. It aims to provide a more organized way of monitoring pharmacy inventory and reducing issues caused by manual recordkeeping.

## Problem Being Addressed

Small-scale pharmacies face challenges in managing medicine inventories due to manual recordkeeping and inconsistent monitoring practices. These difficulties can result in inaccurate inventory records, unnoticed medicine expiration dates, stock shortages, and overstocking.

PharmAssist aims to address these problems by providing an organized system for managing medicine records, monitoring stock levels, tracking expiration dates, and recording inventory transactions.

## Project Objectives

The project aims to:

1. Develop a medicine management feature that allows users to add, update, delete, view, and search medicine records by name, ID, or category.
2. Implement batch tracking and expiration monitoring to record medicine quantities and expiration dates and classify batches as Expired, Near Expiry, or Safe.
3. Develop stock monitoring features that identify low-stock medicines and calculate recommended restock quantities.
4. Implement stock-in and stock-out transactions to update medicine quantities and maintain an inventory transaction history.
5. Generate inventory summaries showing available stocks, expired batches, near-expiry batches, and low-stock medicines.
6. Apply input validation and exception handling to prevent duplicate records and invalid entries.
7. Implement basic file handling to save and retrieve medicine, batch, and transaction records.

## Target Users

### Pharmacists
- Manage medicine records.
- Monitor medicine batches.
- Check expiration dates.
- Review low-stock warnings.
- Generate inventory summaries.

### Pharmacy Assistants
- Add incoming medicine stocks.
- Record stock deductions.
- Search for medicine information.
- Update quantities.
- View inventory records.

## Main Features

1. **Add Medicine** – Registers a medicine with an auto-generated ID (`M001`, `M002`, ...), capitalized name, category (`Tablet`, `Capsule`, `Syrup`, `Ointment`), and minimum stock level. Initial stock starts at `0` until a Stock-In transaction is recorded.
2. **Update & Delete Medicine** – Modifies an existing medicine's name, category, or minimum stock level, or deletes a medicine along with all of its associated batches after user confirmation.
3. **View, Search & Filter Medicines** – Displays all registered medicines in a formatted table (ID, Name, Category, MinStock, Usable Stock, and a `<-- LOW STOCK` flag), searches by exact ID or partial name, and filters by category.
4. **Record Stock-In** – Records incoming stock for a registered medicine, automatically generates a new batch ID (`B001`, `B002`, ...), logs the supplier name and expiration date (`yyyy-MM-dd`), and increases batch stock.
5. **Record Sales** – Displays active (non-empty) batches of a selected medicine, deducts sold units from the chosen batch, and blocks sales of expired batches or quantities exceeding available stock.
6. **Record Disposal** – Displays active batches of a selected medicine, deducts damaged or expired units, and logs the disposal reason (`expired`, `damaged`, `other`).
7. **Batch Tracking & Expiry Status** – Tracks multiple batches per medicine sorted alphabetically by medicine name and earliest expiration date first. Non-empty batches are classified relative to `LocalDate.now()` as:
   - **Expired:** Expiration date is before today.
   - **Near Expiry:** Expiration date is within the next 30 days.
   - **Safe:** Expiration date is more than 30 days away.
8. **Usable-Stock & Low-Stock Alerts** – Sums quantities across all non-expired batches per medicine (`getUsableStock()`), flags medicines whose usable stock falls below `minStockLevel`, and recommends restocking up to `minStockLevel * 2` (`getRequiredStockLevel()`).
9. **Duplicate & Expiry Validation** – Prevents registering duplicate medicines with the same name and category, and blocks recording Stock-In for batches whose expiration date is already in the past.
10. **Transaction History & Inventory Summary** – Logs every `STOCK-IN`, `SALE`, and `DISPOSAL` with an auto-generated transaction ID (`T1`, `T2`, ...) and generates an overall inventory summary (registered medicines, total batches, usable units, expired/near-expiry counts, low-stock count, and total transactions).
11. **Input Validation** – Prevents invalid entries such as negative quantities, empty medicine names, invalid date formats, and stock deductions exceeding available quantities.
12. **File Saving and Loading** – Automatically loads and saves records using CSV-formatted text files (`Medicines.txt`, `Batches.txt`, and `Transactions.txt`).

## Technologies Used

- **Java (JDK)** – Core programming language used to develop the application.
- **Java Console (`Scanner`)** – Command-line interface for user menus, prompts, and formatted table outputs.
- **Java Collections (`ArrayList`) & `java.time.LocalDate`** – Used to store and manage medicines, batches, and transactions in memory and compute expiration timelines.
- **File I/O (`java.io`)** – Persists records locally in CSV-formatted `.txt` files (`Medicines.txt`, `Batches.txt`, `Transactions.txt`).
- **Exception Handling** – Uses custom checked exceptions (`InventoryException`) alongside `try-catch` blocks for input parsing and file I/O errors.

## Team Members and Roles

| Team Member | Assigned Role |
|---|---|
| Corona, John Clarinez O. | Documentation |
| Morales, Cristine Jhoy D. | Lead Programmer |
| Polintang, Yanna Erika C. | System/Design Lead |
| Umahon, Meara Cerise M. | Project Leader |

## OOP Concepts Demonstrated

### Classes and Objects
System entities are modeled as dedicated classes (Medicine, MedicineBatch, Transaction, StockInTransaction, SalesTransaction, DisposalTransaction, InventoryManager, InventoryException, and main). 

### Methods
Modular methods handle specific responsibilities across classes—such as business logic in InventoryManager (addMedicine(), recordStockIn(), recordSale(), recordDisposal(), getUsableStock(), generateSummary()), batch stock and expiration checks in MedicineBatch (addStock(), deductStock(), isExpired(), checkExpirationStatus()), and input sanitization/UI formatting in main (readInt(), readDate(), printMedicines(), printBatches()).

### Encapsulation
System entities are modeled as dedicated classes (Medicine, MedicineBatch, Transaction, StockInTransaction, SalesTransaction, DisposalTransaction, InventoryManager, InventoryException, and main). 

### Inheritance
Transaction is declared abstract, defining shared attributes (transactionID, batchID, medicineID, quantity, date, type) and enforcing subclass contracts via abstract methods, processTransaction(MedicineBatch) and getNote(). 

### Polymorphism
StockInTransaction, SalesTransaction, and DisposalTransaction extend Transaction, inheriting common fields, getters, and file serialization (toFileString()).

### Abstraction
InventoryManager processes all transactions through the parent Transaction reference (t.processTransaction(batch)), dynamically executing subclass-specific behavior (adding stock, blocking expired sales, or deducting disposed units) and formatting subclass-specific notes (supplierName, empty note, or reason). 

### Exception Handling
A custom checked exception (InventoryException) handles business-rule violations (missing records, duplicate medicines, expired batch sales, past stock-in dates, insufficient stock), while try-catch blocks handle invalid numeric/date parsing and file I/O errors. 

### File Handling
Basic file reading and writing will be implemented to save and retrieve medicine records, batch information, and transaction history.

## Instructions for Running the Program

1. Make sure Java Development Kit (JDK) is installed on your computer.
2. Download or clone the PharmAssist project repository.
3. Open the project folder using a Java IDE.
4. Locate and open the main Java application file.
5. Run the main class using your Java IDE.
6. Follow the console menu and select the feature you want to use.
7. Enter the required information to process your selected operation.
8. View the results displayed by the application.

*Note: Confirm the exact main class name and running procedure with the Lead Programmer before finalizing this section.*

## Sample Screenshots

The following screenshots will be added once the application is completed and tested.

### Main Menu
<img width="1732" height="452" alt="Screenshot (342)" src="https://github.com/user-attachments/assets/cca44bfb-53e2-4f3d-a620-03a2ed9b0c90" />

### Medicine Management
<img width="1920" height="671" alt="Screenshot (354)" src="https://github.com/user-attachments/assets/86413d8c-c1b0-4b34-997d-87b365b47c24" />

### Stock-In and Stock-Out
<img width="1920" height="555" alt="Screenshot (355)" src="https://github.com/user-attachments/assets/3ff6aaa7-67ef-4191-ab58-69b287316ddb" />
<img width="1920" height="524" alt="Screenshot (356)" src="https://github.com/user-attachments/assets/b103d354-c08c-4509-b1b8-421d548aca55" />

### Expiration Monitoring
<img width="1920" height="492" alt="Screenshot (357)" src="https://github.com/user-attachments/assets/d44de0e0-7e30-4828-95d4-f36b365e91ca" />

### Inventory Summary
<img width="1920" height="654" alt="Screenshot (358)" src="https://github.com/user-attachments/assets/e897b5a0-41c9-4e53-a5ae-d79f7996721e" />

## Known Limitations

1. The application is console-based and does not include a graphical user interface.
2. The application does not support online ordering or automatic supplier integration.
3. The application does not use cloud-based storage or online synchronization.
4. Data persistence is limited to local runtime memory (or basic local file storage/CSV if required later).
5. The system does not process financial payment transactions or POS printer receipts.

## Future Improvements

The following are possible improvements that may be considered in future versions:

- Develop a graphical user interface (GUI).
- Add cloud-based storage and online synchronization.
- Integrate supplier information and ordering features.
- Improve data storage and persistence.
- Add payment processing and POS receipt functionality.

## Project Contributors

The project was developed by Team T.E.A.M, Team 10, IT-2113, for OOP101 – Object-Oriented Programming.

| Contributor | GitHub Username |
|---|---|
| Corona, John Clarinez O. | `cocoycrown` |
| Morales, Cristine Jhoy D. | `himlaina` |
| Polintang, Yanna Erika C. | `banana-105` |
| Umahon, Meara Cerise M. | `meowra14` |

## Repository Information

**Repository Name:** OOP101-Pharmacy-Inventory-System

**GitHub Repository Link:** https://github.com/himlaina/OOP101-Pharmacy-Inventory-System
