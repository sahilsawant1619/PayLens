package com.rosax.paylens; // ****** REPLACE THIS WITH YOUR ACTUAL PACKAGE NAME ******

import androidx.lifecycle.LiveData; // For observing data changes
import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;
import androidx.room.Delete;
import kotlinx.coroutines.flow.Flow;

import java.util.List;


@Dao
public interface TransactionDao {

    @Insert
    void insert(Transaction transaction); // We'll call this from a background thread

    @Update
    void update(Transaction transaction); // For editing later

    @Delete
    void delete(Transaction transaction); // For deleting later

    @Query("DELETE FROM transactions")
    void deleteAllTransactions(); // For clearing all data if needed

    @Query("SELECT * FROM transactions ORDER BY date DESC")


        // Example: order by ID descending (newest first)


        // Using LiveData allows your UI to automatically update when the data changes.
    LiveData<List<Transaction>> getAllTransactions();
    // Using LiveData allows your UI to automatically update when the data changes.

    @Query("SELECT * FROM transactions WHERE id = :id")

    LiveData<Transaction> getTransactionById(long id);

    @Query("SELECT SUM(amount) FROM transactions WHERE isExpense = 1 AND date >= :startDate AND date < :endDate")
    Flow<Double> getSumOfExpensesBetweenDates(long startDate, long endDate);

}