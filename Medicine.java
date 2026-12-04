public class Medicine {
    private String medicineID;
    private String name;
    private String category;
    private int minStockLevel;

    public Medicine(String medicineID, String name, String category, int minStockLevel) {
        this.medicineID = medicineID;
        this.name = name;
        this.category = category;
        this.minStockLevel = minStockLevel;
    }

    // Getters for retrieving medicine details //
    public String getMedicineID() {return medicineID;}
    public String getName() {return name;}
    public String getCategory() {return category;}
    public int getMinStockLevel() {return minStockLevel;}

    // Recommendation for required stock medicine level, double the minimum //
    public int getRequiredStockLevel() { return minStockLevel * 2; }

    // Setters for updating medicine details //
    public void setMedicineID(String medicineID) {this.medicineID = medicineID;}
    public void setName(String name) {this.name = name;}
    public void setCategory(String category) {this.category = category;}
    public void setMinStockLevel(int minStockLevel) {this.minStockLevel = minStockLevel;}

    public void updateDetails(String name, String category, int minStockLevel) {
        this.name = name;
        this.category = category;
        this.minStockLevel = minStockLevel;
    }

    public String getDetails() {
        return "Medicine ID: " + medicineID + ", Name: " + name + ", Category: " + category + ", Minimum Stock Level: " + minStockLevel;
    }

    // To save file //
    public String toFileString() {
        return medicineID + "," + name + "," + category + "," + minStockLevel;
    }

    public static Medicine fromFileString(String line) {
        String[] p = line.split(",");
        return new Medicine(p[0], p[1], p[2], Integer.parseInt(p[3]));
    }
}