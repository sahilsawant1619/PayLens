package com.rosax.paylens; // ****** REPLACE THIS WITH YOUR ACTUAL PACKAGE NAME ******

import androidx.room.Entity;
import androidx.room.Ignore;
import androidx.room.PrimaryKey;
import java.util.Objects;

import java.util.Date;

@Entity(tableName = "transactions") // Defines the table name
public class Transaction {


    @PrimaryKey(autoGenerate = true) // Makes 'id' the primary key and auto-generates it

    private int id;

    private String description;

    private String category;

    private double amount;
    private boolean isExpense; // true for expense, false for income
    private long date;
    private String type;




    // Constructor without ID (Room will generate it)
    public Transaction(String category, String description, double amount, boolean isExpense, long date) {
        this.category = category;       // 'category' parameter maps to 'this.category' field
        this.description = description; // 'description' parameter maps to 'this.description' field
        this.amount = amount;
        this.isExpense = isExpense;
        this.date = date;
    }

    @Ignore
    public Transaction(String title, double amount) {

        this.amount = amount;
        this.date = System.currentTimeMillis();
        this.type = "expense";
        this.category = "Default";
    }

    public Transaction() {

    }

    public String getType() { // The getter MUST be named getType() for your current DiffCallback
        return type;
    }

    // --- Getters ---
    public int getId() {
        return id;
    }

    public String getDescription() {
        return description;
    }

    public String getCategory(){
        return category;
    }

    public double getAmount() {
        return amount;
    }

    public boolean isExpense() { // Keep this as isExpense() for boolean getter convention
        return isExpense;
    }
    public long getDate() { return date; }

    // --- Setters ---
    // Setter for ID is needed by Room, even if you don't call it directly
    public void setId(int id) {
        this.id = id;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public void setAmount(double amount) {
        this.amount = amount;
    }

    public void setExpense(boolean expense) { // Parameter name 'expense' is fine
        isExpense = expense;
    }

    public void setDate(long date) { this.date = date; }

    public void setType(String transactionTypeString) {
        this.type = transactionTypeString;

    }

    // (Continued from Part 1)

    // --- ADDED: equals() and hashCode() methods ---
    @Override
    public boolean equals(Object o) {
        if (this == o) return true; // Check if the references are to the same object
        if (o == null || getClass() != o.getClass()) return false; // Check for null and class type mismatch

        Transaction that = (Transaction) o; // Cast the object to Transaction type

        // Compare fields for equality.
        // For primitive types (int, double, boolean, long), use '=='
        // For object types (String), use 'Objects.equals()' to handle nulls correctly
        // For 'double' comparison, 'Double.compare()' is preferred over '==' due to precision issues.
        if (id != that.id) return false;
        if (Double.compare(that.amount, amount) != 0) return false;
        if (isExpense != that.isExpense) return false;
        if (date != that.date) return false;
        if (!java.util.Objects.equals(description, that.description)) return false; // Use standard Java Objects
        if (!java.util.Objects.equals(category, that.category)) return false;    // Use standard Java Objects
        return java.util.Objects.equals(type, that.type);
    }

    @Override
    public int hashCode() {
        // Generate a hash code based on the same fields used in the equals() method.
        // 'Objects.hash()' is a convenient utility for this.
        return java.util.Objects.hash(id, description, category, amount, isExpense, date, type);
    }
    // --- END OF ADDED: equals() and hashCode() methods ---

    // (Optional: toString() method for easier debugging, if you don't have one)
    @Override
    public String toString() {
        return "Transaction{" +
                "id=" + id +
                ", description='" + description + '\'' +
                ", category='" + category + '\'' +
                ", amount=" + amount +
                ", isExpense=" + isExpense +
                ", date=" + date +
                ", type='" + type + '\'' +
                '}';
    }
}


