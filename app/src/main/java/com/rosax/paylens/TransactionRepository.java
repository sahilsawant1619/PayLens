package com.rosax.paylens; // Your package

// REMOVED: android.app.Application import as constructor will take DAO directly
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData; // ADDED: For fallback and isRefreshing
import android.util.Log; // For logging

import java.util.Collections; // ADDED: For Collections.emptyList()
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import kotlinx.coroutines.flow.Flow; // Keep if you use Flows elsewhere

public class TransactionRepository {
    private final TransactionDao transactionDao; // REMAINS: DAO is the primary dependency
    private LiveData<List<Transaction>> allTransactions; // MODIFIED: Initialization will be more robust
    private final ExecutorService databaseWriteExecutor;

    // --- ADDED: LiveData for refresh state ---
    private final MutableLiveData<Boolean> _isRefreshingLiveData = new MutableLiveData<>(false);
    public final LiveData<Boolean> isRefreshing = _isRefreshingLiveData;
    // --- END ADDITION ---

    private static final String TAG = "TransactionRepository";

    // This Flow-based method is fine if used elsewhere, no changes needed for it now.
    public Flow<Double> getTodaysTotalExpenses(long startDate, long endDate) {
        // --- ADDED: Null check for DAO ---
        if (transactionDao == null) {
            Log.e(TAG, "getTodaysTotalExpenses: transactionDao is null. Returning empty Flow.");
            return kotlinx.coroutines.flow.FlowKt.emptyFlow(); // Return an empty flow
        }
        // --- END ADDITION ---
        return transactionDao.getSumOfExpensesBetweenDates(startDate, endDate);
    }

    // --- MODIFIED: Constructor now takes TransactionDao directly ---
    public TransactionRepository(TransactionDao dao) {
        this.transactionDao = dao; // Assign the passed DAO

        if (this.transactionDao != null) {
            allTransactions = this.transactionDao.getAllTransactions();
            // --- ADDED: Ensure allTransactions from DAO is not null ---
            // Room DAOs returning LiveData should not return null, but this is a safeguard.
            if (allTransactions == null) {
                Log.e(TAG, "CRITICAL: transactionDao.getAllTransactions() returned null! Initializing with empty LiveData. CHECK DAO IMPLEMENTATION.");
                allTransactions = new MutableLiveData<>(Collections.emptyList());
            }
            // --- END ADDITION ---
        } else {
            // This case should ideally not happen if ViewModel ensures DAO is non-null before passing.
            Log.e(TAG, "CRITICAL: TransactionDao provided to repository constructor is null. All DAO operations will fail.");
            // Initialize allTransactions to an empty LiveData to prevent NPEs when accessed.
            allTransactions = new MutableLiveData<>(Collections.emptyList());
        }
        databaseWriteExecutor = Executors.newSingleThreadExecutor();
        Log.d(TAG, "TransactionRepository initialized. DAO is " + (this.transactionDao == null ? "null" : "NOT null"));
    }
    // --- END MODIFICATION ---

    public LiveData<List<Transaction>> getAllTransactions() {
        // --- MODIFIED: Ensure a non-null LiveData is always returned ---
        // The constructor should have already initialized allTransactions to a non-null LiveData.
        // This check is an additional safeguard.
        if (allTransactions == null) {
            Log.e(TAG, "getAllTransactions() called, but allTransactions is unexpectedly null. Returning new empty LiveData. CHECK CONSTRUCTOR LOGIC.");
            return new MutableLiveData<>(Collections.emptyList()); // Fallback
        }
        // --- END MODIFICATION ---
        return allTransactions;
    }

    // --- MODIFIED: getTransactionById to be more robust ---
    public LiveData<Transaction> getTransactionById(long id) {
        if (transactionDao == null) {
            Log.e(TAG, "Cannot get transaction by ID (" + id + "), transactionDao is null. Returning empty LiveData.");
            MutableLiveData<Transaction> emptyResult = new MutableLiveData<>();
            // emptyResult.setValue(null); // ViewModel can handle a LiveData that never emits or emits null
            return emptyResult;
        }
        Log.d(TAG, "Fetching transaction by ID: " + id);
        LiveData<Transaction> transactionLiveData = transactionDao.getTransactionById(id);
        // --- ADDED: Ensure LiveData from DAO is not null ---
        if (transactionLiveData == null) {
            Log.e(TAG, "CRITICAL: transactionDao.getTransactionById(" + id + ") returned null! Returning empty LiveData. CHECK DAO.");
            MutableLiveData<Transaction> emptyResult = new MutableLiveData<>();
            return emptyResult;
        }
        // --- END ADDITION ---
        return transactionLiveData;
    }
    // --- END MODIFICATION ---

    // --- MODIFIED: getIsRefreshing now returns the actual LiveData ---
    public LiveData<Boolean> getIsRefreshing() {
        // This now returns the public final LiveData<Boolean> isRefreshing field
        // which points to _isRefreshingLiveData
        return isRefreshing;
    }
    // --- END MODIFICATION ---

    // --- ADDED: Method to be called by ViewModel to trigger data refresh ---
    // This is a placeholder. Implement your actual data fetching logic here (e.g., from Firestore).
    public void refreshTransactionsFromFirestore() {
        Log.d(TAG, "refreshTransactionsFromFirestore called in repository.");
        _isRefreshingLiveData.postValue(true); // Signal that refresh has started

        // Example: Simulate network call or actual data fetching
        databaseWriteExecutor.execute(() -> {
            try {
                Log.d(TAG, "Simulating data fetch from Firestore...");
                Thread.sleep(2000); // Simulate network delay

                // After fetching data from Firestore (or other source):
                // 1. You would typically update your local Room database.
                //    - If new transactions are fetched, insert them using transactionDao.insert(...).
                //    - If existing transactions are updated, use transactionDao.update(...).
                //    - If transactions are deleted, use transactionDao.delete(...).
                // 2. Room will automatically update any LiveData (like allTransactions)
                //    that are observing the affected tables.

                Log.d(TAG, "Simulated data fetch complete. Local database would be updated here.");

            } catch (InterruptedException e) {
                Log.e(TAG, "Firestore refresh task interrupted", e);
                Thread.currentThread().interrupt();
            } catch (Exception e) {
                Log.e(TAG, "Error during Firestore refresh task", e);
            } finally {
                _isRefreshingLiveData.postValue(false); // Signal that refresh has finished
                Log.d(TAG, "Refresh task finished, isRefreshing set to false.");
            }
        });
    }
// --- END ADDITION ---

    // ... (Previous code from Part 1 of TransactionRepository.java remains the same) ...
// public void refreshTransactionsFromFirestore() { ... } // This was the end of Part 1

    public void insert(Transaction transaction) {
        // --- ADDED: Null check for the transaction object itself ---
        if (transaction == null) {
            Log.e(TAG, "Attempted to insert a null transaction object.");
            return;
        }
        // --- END ADDITION ---

        if (transactionDao == null) {
            Log.e(TAG, "Cannot insert transaction '" + transaction.getDescription() + "', transactionDao is null.");
            // Consider how to report this error back if needed, e.g., via a LiveData event.
            return;
        }
        databaseWriteExecutor.execute(() -> {
            try { // --- ADDED: try-catch block for database operation ---
                Log.d(TAG, "Inserting transaction: " + transaction.getDescription());
                transactionDao.insert(transaction);
                Log.d(TAG, "Transaction '" + transaction.getDescription() + "' inserted successfully.");
            } catch (Exception e) {
                Log.e(TAG, "Error inserting transaction '" + transaction.getDescription() + "'", e);
            }
            // --- END ADDITION ---
        });
    }

    public void update(Transaction transaction) {
        // --- ADDED: Null check for the transaction object itself ---
        if (transaction == null) {
            Log.e(TAG, "Attempted to update a null transaction object.");
            return;
        }
        // --- END ADDITION ---

        if (transactionDao == null) {
            Log.e(TAG, "Cannot update transaction '" + transaction.getDescription() + "', transactionDao is null.");
            return;
        }
        databaseWriteExecutor.execute(() -> {
            try { // --- ADDED: try-catch block for database operation ---
                Log.d(TAG, "Updating transaction: " + transaction.getDescription());
                transactionDao.update(transaction); // Assuming you have an update method in DAO
                Log.d(TAG, "Transaction '" + transaction.getDescription() + "' updated successfully.");
            } catch (Exception e) {
                Log.e(TAG, "Error updating transaction '" + transaction.getDescription() + "'", e);
            }
            // --- END ADDITION ---
        });
    }

    public void delete(Transaction transaction) {
        // --- ADDED: Null check for the transaction object itself ---
        if (transaction == null) {
            Log.e(TAG, "Attempted to delete a null transaction object.");
            return;
        }
        // --- END ADDITION ---

        if (transactionDao == null) {
            Log.e(TAG, "Cannot delete transaction '" + transaction.getDescription() + "', transactionDao is null.");
            return;
        }
        databaseWriteExecutor.execute(() -> {
            try { // --- ADDED: try-catch block for database operation ---
                Log.d(TAG, "Deleting transaction: " + transaction.getDescription());
                transactionDao.delete(transaction); // Assuming you have a delete method in DAO
                Log.d(TAG, "Transaction '" + transaction.getDescription() + "' deleted successfully.");
            } catch (Exception e) {
                Log.e(TAG, "Error deleting transaction '" + transaction.getDescription() + "'", e);
            }
            // --- END ADDITION ---
        });
    }

    // --- ADDED: Method to shutdown the executor when repository is no longer needed ---
    // This is important if the repository has a lifecycle shorter than the application,
    // though for a ViewModel-scoped repository, ViewModel's onCleared() handles its executor.
    // If this repository were a singleton, this would be more critical.
    // For now, it's good practice, but the ViewModel's executor shutdown is the primary one.
    public void shutdownExecutor() {
        Log.d(TAG, "shutdownExecutor called in repository.");
        if (databaseWriteExecutor != null && !databaseWriteExecutor.isShutdown()) {
            databaseWriteExecutor.shutdown();
            try {
                if (!databaseWriteExecutor.awaitTermination(1, java.util.concurrent.TimeUnit.SECONDS)) {
                    databaseWriteExecutor.shutdownNow();
                }
            } catch (InterruptedException e) {
                databaseWriteExecutor.shutdownNow();
                Thread.currentThread().interrupt();
            }
            Log.d(TAG, "Repository databaseWriteExecutor shutdown.");
        }
    }
    // --- END ADDITION ---
}