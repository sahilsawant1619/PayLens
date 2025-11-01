package com.rosax.paylens; // Your package

import static java.util.Collections.emptyList; // ADDED: Static import for emptyList

import android.app.Application;
import android.util.Log;
import androidx.annotation.NonNull;
import androidx.core.util.Pair;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MediatorLiveData; // Ensure this is imported
import androidx.lifecycle.MutableLiveData;

import java.util.Calendar;
import java.util.List; // Ensure this is imported
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

// It's good practice to have these uncommented if they are used.
// import com.rosax.paylens.Transaction;
// import com.rosax.paylens.TransactionRepository;

public class TransactionViewModel extends AndroidViewModel {
    private final TransactionRepository repository;
    private LiveData<List<Transaction>> allTransactions;
    private final ExecutorService executorService;

    // MODIFIED: Make _isRefreshing private and expose an immutable LiveData
    private final MutableLiveData<Boolean> _isRefreshingLiveData = new MutableLiveData<>(false); // RENAMED for clarity
    public final LiveData<Boolean> isRefreshing = _isRefreshingLiveData; // Public immutable LiveData

    private static final String TAG = "TransactionViewModel";

    private final MediatorLiveData<Double> _todaysSpend = new MediatorLiveData<>();
    public final LiveData<Double> todaysSpend = _todaysSpend;

    public TransactionViewModel(@NonNull Application application) {
        super(application);

        AppDatabase database = AppDatabase.getDatabase(application);
        TransactionDao transactionDao = database.transactionDao();

        // --- MODIFIED: Corrected TransactionRepository instantiation ---
        // Assuming TransactionRepository constructor takes TransactionDao
        repository = new TransactionRepository(transactionDao); // CORRECTED
        // --- END MODIFICATION ---

        allTransactions = repository.getAllTransactions();
        // --- ADDED: Robust null check for allTransactions ---
        if (allTransactions == null) {
            Log.e(TAG, "CRITICAL: repository.getAllTransactions() returned null! Initializing fallback. FIX REPOSITORY/DAO.");
            allTransactions = new MutableLiveData<>(emptyList());
        }
        // --- END ADDITION ---

        executorService = Executors.newSingleThreadExecutor();

        // --- REVIEWED: Handling of isRefreshing from repository ---
        // The ViewModel now has its own _isRefreshingLiveData.
        // If the repository also has a LiveData for refreshing state that the ViewModel should observe,
        // you would use a MediatorLiveData to combine them or react to the repository's state.
        // For now, the ViewModel's isRefreshing is controlled by its refreshTransactions() method.
        // The previous 'isRefreshing = repository.getIsRefreshing();' line is removed
        // as we are using the ViewModel's own _isRefreshingLiveData.
        // Ensure repository.getIsRefreshing() is handled correctly if it's meant to drive this.
        // --- END REVIEW ---


        // --- ADDED: Ensure allTransactions is non-null before adding as source ---
        _todaysSpend.addSource(allTransactions, transactions -> {
            _todaysSpend.setValue(calculateTodaysSpendInternal(transactions));
        });
        _todaysSpend.setValue(0.0); // Initial value
        // --- END ADDITION ---
    }

    private Double calculateTodaysSpendInternal(List<Transaction> transactions) {
        if (transactions == null) {
            Log.d(TAG, "calculateTodaysSpendInternal: transactions list is null, returning 0.0");
            return 0.0;
        }

        double totalSpendToday = 0;
        Calendar todayCal = Calendar.getInstance();

        for (Transaction transaction : transactions) {
            if (transaction == null) {
                Log.w(TAG, "calculateTodaysSpendInternal: Encountered a null transaction in the list.");
                continue;
            }
            // --- ADDED: Check if transaction.isExpense() method exists or if it's a field ---
            // Assuming Transaction class has a method like 'public boolean isExpense()'
            if (transaction.isExpense() && // Make sure Transaction.isExpense() is valid
                    transaction.getDate() > 0) { // Basic check for valid date
                Calendar transactionCal = Calendar.getInstance();
                transactionCal.setTimeInMillis(transaction.getDate());

                if (todayCal.get(Calendar.YEAR) == transactionCal.get(Calendar.YEAR) &&
                        todayCal.get(Calendar.DAY_OF_YEAR) == transactionCal.get(Calendar.DAY_OF_YEAR)) {
                    totalSpendToday += transaction.getAmount();
                }
            }
            // --- END ADDITION ---
        }
        Log.d(TAG, "calculateTodaysSpendInternal: Calculated total for today: " + totalSpendToday);
        return totalSpendToday;
    }

    public LiveData<List<Transaction>> getAllTransactions() {
        if (allTransactions == null) {
            Log.e(TAG, "getAllTransactions() is returning a null LiveData object from getter! THIS IS UNEXPECTED.");
            return new MutableLiveData<>(emptyList()); // Fallback
        }
        return allTransactions;
    }

    // The public LiveData<Boolean> isRefreshing is now a direct field, so this getter is redundant.
    // public LiveData<Boolean> getIsRefreshing() { ... } // CAN BE REMOVED

    public LiveData<Transaction> getTransactionById(long transactionId) {
        Log.d(TAG, "getTransactionById called for ID: " + transactionId);
        if (repository != null) {
            // --- MODIFIED: Ensure repository.getTransactionById returns LiveData ---
            // And handle if it could be null (though ideally it shouldn't be for LiveData)
            LiveData<Transaction> transactionLiveData = repository.getTransactionById(transactionId);
            if (transactionLiveData == null) {
                Log.e(TAG, "repository.getTransactionById(" + transactionId + ") returned null! Returning empty LiveData.");
                MutableLiveData<Transaction> emptyTransaction = new MutableLiveData<>();
                // emptyTransaction.setValue(null); // No need to set value if it's just a placeholder for non-existence
                return emptyTransaction;
            }
            return transactionLiveData;
            // --- END MODIFICATION ---
        } else {
            Log.e(TAG, "getTransactionById: Repository is null! Returning empty LiveData.");
            MutableLiveData<Transaction> emptyTransaction = new MutableLiveData<>();
            // emptyTransaction.setValue(null);
            return emptyTransaction;
        }
    }

    public void refreshTransactions() {
        Log.d(TAG, "refreshTransactions called by UI.");
        _isRefreshingLiveData.postValue(true); // MODIFIED: Use renamed _isRefreshingLiveData

        executorService.execute(() -> {
            Log.d(TAG, "Background task for refreshTransactions started.");
            try {
                // --- MODIFIED: Call repository's refresh method ---
                // Assuming your repository has a method to perform the actual data refresh,
                // e.g., fetching from Firestore or another source.
                // This method in the repository should ideally handle its own background work
                // or return some indication of completion/failure.
                if (repository != null) {
                    repository.refreshTransactionsFromFirestore(); // EXAMPLE: Replace with your actual repo method
                    Log.d(TAG, "Repository refresh method called.");
                } else {
                    Log.e(TAG, "Cannot refresh, repository is null.");
                    Thread.sleep(500); // Simulate some work if repo is null, for consistent finally block
                }
                // The Thread.sleep(2000) can be removed if the repository method is synchronous
                // or if you observe the repository's own refreshing LiveData.
                // For now, keeping a small delay to simulate work if repo.refresh is quick.
                // Thread.sleep(2000); // Placeholder for actual refresh logic
                // --- END MODIFICATION ---
                Log.d(TAG, "Data refresh process in repository finished (simulated or actual).");
            } catch (InterruptedException e) {
                Log.e(TAG, "Refresh task interrupted", e);
                Thread.currentThread().interrupt();
            } catch (Exception e) {
                Log.e(TAG, "Error during refreshTransactions background task", e);
            } finally {
                _isRefreshingLiveData.postValue(false); // MODIFIED: Use renamed _isRefreshingLiveData
                Log.d(TAG, "Background task for refreshTransactions ended, isRefreshing set to false.");
            }
        });
    }

    public void insert(Transaction transaction) {
        executorService.execute(() -> {
            // --- ADDED: Null check for transaction object ---
            if (transaction == null) {
                Log.e(TAG, "Attempted to insert a null transaction.");
                return;
            }
            // --- END ADDITION ---
            try {
                // --- ADDED: Null check for repository ---
                if (repository != null) {
                    repository.insert(transaction);
                    Log.d(TAG, "Transaction insert requested for: " + transaction.getDescription());
                } else {
                    Log.e(TAG, "Cannot insert transaction, repository is null.");
                }
                // --- END ADDITION ---
            } catch (Exception e) {
                Log.e(TAG, "Error inserting transaction on background thread", e);
            }
        });
    }

    public void update(Transaction transaction) {
        executorService.execute(() -> {
            // --- ADDED: Null check for transaction object ---
            if (transaction == null) {
                Log.e(TAG, "Attempted to update a null transaction.");
                return;
            }
            // --- END ADDITION ---
            try {
                // --- ADDED: Null check for repository ---
                if (repository != null) {
                    repository.update(transaction);
                    Log.d(TAG, "Transaction update requested for: " + transaction.getDescription());
                } else {
                    Log.e(TAG, "Cannot update transaction, repository is null.");
                }
                // --- END ADDITION ---
            } catch (Exception e) {
                Log.e(TAG, "Error updating transaction on background thread", e);
            }
        });
    }

    public void delete(Transaction transaction) {
        executorService.execute(() -> {
            // --- ADDED: Null check for transaction object ---
            if (transaction == null) {
                Log.e(TAG, "Attempted to delete a null transaction.");
                return;
            }
            // --- END ADDITION ---
            try {
                // --- ADDED: Null check for repository ---
                if (repository != null) {
                    repository.delete(transaction);
                    Log.d(TAG, "Transaction delete requested for: " + transaction.getDescription());
                } else {
                    Log.e(TAG, "Cannot delete transaction, repository is null.");
                }
                // --- END ADDITION ---
            } catch (Exception e) {
                Log.e(TAG, "Error deleting transaction on background thread", e);
            }
        });
    }

    @Override
    protected void onCleared() {
        super.onCleared();
        Log.d(TAG, "onCleared called. Shutting down ExecutorService.");
        if (executorService != null && !executorService.isShutdown()) {
            executorService.shutdown();
            try {
                if (!executorService.awaitTermination(2, TimeUnit.SECONDS)) {
                    executorService.shutdownNow();
                    if (!executorService.awaitTermination(2, TimeUnit.SECONDS)) {
                        Log.e(TAG, "ExecutorService did not terminate cleanly after shutdownNow().");
                    }
                }
            } catch (InterruptedException ie) {
                executorService.shutdownNow();
                Thread.currentThread().interrupt();
                Log.e(TAG, "ExecutorService shutdown interrupted.", ie);
            }
            Log.d(TAG, "ExecutorService shutdown process complete.");
        }
    }

    // --- MODIFIED: getTodayDateRange - No changes needed, looks good ---
    // This utility method is fine as it was.
    private Pair<Long, Long> getTodayDateRange() {
        Calendar calendar = Calendar.getInstance();
        // Start of today
        calendar.set(Calendar.HOUR_OF_DAY, 0);
        calendar.set(Calendar.MINUTE, 0);
        calendar.set(Calendar.SECOND, 0);
        calendar.set(Calendar.MILLISECOND, 0);
        long startTime = calendar.getTimeInMillis();

        // End of today
        calendar.set(Calendar.HOUR_OF_DAY, 23);
        calendar.set(Calendar.MINUTE, 59);
        calendar.set(Calendar.SECOND, 59);
        calendar.set(Calendar.MILLISECOND, 999);
        long endTime = calendar.getTimeInMillis();

        return new Pair<>(startTime, endTime);
    }
}

