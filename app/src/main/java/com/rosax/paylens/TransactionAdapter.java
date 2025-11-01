package com.rosax.paylens; // ****** ENSURE THIS IS YOUR ACTUAL PACKAGE NAME ******

// import android.content.Context; // No longer directly used in this snippet
// import android.graphics.Color; // Keep if you plan to use it for amount colors later
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.DiffUtil; // <<< ADDED: For ListAdapter
import androidx.recyclerview.widget.ListAdapter; // <<< ADDED: For ListAdapter
import androidx.recyclerview.widget.RecyclerView;
// import androidx.core.content.ContextCompat; // Keep if you use it for colors

import java.text.NumberFormat;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
// import java.util.List; // No longer need to manage the list directly here
// import java.util.ArrayList; // No longer need to manage the list directly here


// --- MODIFIED: Extend ListAdapter instead of RecyclerView.Adapter ---



public class TransactionAdapter extends ListAdapter<Transaction, TransactionAdapter.TransactionViewHolder> {

    // private List<Transaction> transactionList; // <<< REMOVED: ListAdapter manages the list

    private final OnTransactionEditListener editListener;
    private static final String TAG = "TransactionAdapter";

    // --- REMOVED: submitList() method. ListAdapter provides its own submitList(). ---
    // public void submitList(List<Transaction> newTransactions) { ... }

    // --- REMOVED: setTransactions() method. Use ListAdapter's submitList(). ---
    // public void setTransactions(List<Transaction> newTransactions) { ... }


    /**
     * Interface definition for a callback to be invoked when an edit icon is clicked.
     */
    public interface OnTransactionEditListener {
        void onEditClicked(Transaction transaction); // Simplified to use Transaction directly
    }

    public TransactionAdapter(OnTransactionEditListener listener) {
        super(DIFF_CALLBACK); // Pass DiffUtil.ItemCallback to super constructor
        this.editListener = listener;
    }

    /**
     * Constructor for TransactionAdapter.
     * @param listener Listener for edit click events.
     */
    // --- MODIFIED CONSTRUCTOR: No longer takes initialTransactionList ---

    // --- END OF MODIFIED CONSTRUCTOR ---


    // --- ADDED: DiffUtil.ItemCallback for ListAdapter ---
    // This helps ListAdapter efficiently update the list by calculating differences.
    private static final DiffUtil.ItemCallback<Transaction> DIFF_CALLBACK =
            new DiffUtil.ItemCallback<Transaction>() {
                @Override
                public boolean areItemsTheSame(@NonNull Transaction oldItem, @NonNull Transaction newItem) {
                    // Check if items represent the same object (e.g., by unique ID)
                    return oldItem.getId() == newItem.getId();
                }

                @Override
                public boolean areContentsTheSame(@NonNull Transaction oldItem, @NonNull Transaction newItem) {
                    // Check if the data within the items has changed.
                    // This depends on what makes a transaction "the same" in terms of content.
                    // For simplicity, we can compare all relevant fields.
                    // Make sure your Transaction class has proper equals() and hashCode()
                    // or compare fields manually.
                    return oldItem.equals(newItem); // Assumes Transaction has a proper equals() method
                    // If not, compare fields:
                    // oldItem.getDescription().equals(newItem.getDescription()) &&
                    // oldItem.getAmount() == newItem.getAmount() &&
                    // oldItem.getCategory().equals(newItem.getCategory()) &&
                    // oldItem.getDate() == newItem.getDate() &&
                    // oldItem.isExpense() == newItem.isExpense();
                }
            };
    // --- END OF ADDED DiffUtil.ItemCallback ---


    @NonNull
    @Override
    public TransactionViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View itemView = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_transaction_home, parent, false);
        return new TransactionViewHolder(itemView, editListener);
    }

    @Override
    public void onBindViewHolder(@NonNull TransactionViewHolder holder, int position) {
        // --- MODIFIED: Get item using getItem(position) from ListAdapter ---
        Transaction transaction = getItem(position);
        if (transaction != null) { // ListAdapter can sometimes pass null during animations
            holder.bind(transaction);
        } else {
            // Optionally handle the null case, e.g., clear views or log
            Log.w(TAG, "Transaction at position " + position + " is null in onBindViewHolder. This can happen during animations.");
            // holder.clear(); // You might want a method in ViewHolder to clear views
        }
    }

    // --- REMOVED: getItemCount(). ListAdapter handles this automatically. ---
    // @Override
    // public int getItemCount() { ... }


    // --- MODIFIED: getTransactionAt method to use ListAdapter's getItem ---
    public Transaction getTransactionAt(int position) {
        if (position >= 0 && position < getCurrentList().size()) { // Check against current list size
            return getItem(position);
        }
        return null;
    }
    // --- END OF MODIFICATION ---

    // ViewHolder class remains largely the same, but ensure it handles null transaction in bind if necessary
    static class TransactionViewHolder extends RecyclerView.ViewHolder {
        ImageView imageTransactionType;
        TextView textTransactionDescription;
        TextView textTransactionCategory;
        TextView textTransactionAmount;
        TextView textViewDate;
        ImageView imageEditTransaction;

        private final OnTransactionEditListener editListener;

        public TransactionViewHolder(@NonNull View itemView, OnTransactionEditListener listener) {
            super(itemView);
            // ... (findViewById calls remain the same)
            imageTransactionType = itemView.findViewById(R.id.image_transaction_type);
            textTransactionDescription = itemView.findViewById(R.id.text_transaction_description);
            textTransactionCategory = itemView.findViewById(R.id.text_transaction_category);
            textTransactionAmount = itemView.findViewById(R.id.text_transaction_amount);
            textViewDate = itemView.findViewById(R.id.text_transaction_date);
            imageEditTransaction = itemView.findViewById(R.id.image_edit_transaction);
            this.editListener = listener;
        }

        // (Continued from Part 1 - inside TransactionViewHolder class)

        /**
         * Binds transaction data to the views and sets up click listeners.
         * @param transaction The transaction data to display.
         */
        public void bind(final Transaction transaction) {
            // The null check for transaction is now primarily handled in onBindViewHolder
            // before calling bind. However, an extra check here doesn't hurt.
            if (transaction == null) {
                Log.w(TAG, "ViewHolder bind: Attempted to bind a null transaction. Clearing views.");
                // Clear views or set to a default state if necessary
                textTransactionDescription.setText("");
                textTransactionCategory.setText("");
                textTransactionAmount.setText("");
                textViewDate.setText("");
                imageTransactionType.setImageDrawable(null); // Or a placeholder
                imageEditTransaction.setOnClickListener(null); // Remove listener
                return;
            }

            Log.d(TAG, "Binding transaction: " + transaction.getDescription() + " Amount: " + transaction.getAmount());

            textTransactionDescription.setText(transaction.getDescription());
            textTransactionCategory.setText(transaction.getCategory());

            // --- Use a specific Locale for currency formatting for consistency ---
            // Using Locale.getDefault() can lead to different currency symbols/formats
            // depending on the user's device settings. If you want a specific format (e.g., INR),
            // use that. For this example, we'll stick to Locale.getDefault() as in your original,
            // but be mindful of this for production apps.
            NumberFormat currencyFormat = NumberFormat.getCurrencyInstance(Locale.getDefault());
            // To force a specific currency like INR (Indian Rupees):
            // NumberFormat currencyFormat = NumberFormat.getCurrencyInstance(new Locale("en", "IN"));
            String formattedAmount = currencyFormat.format(transaction.getAmount());
            textTransactionAmount.setText(formattedAmount);

            // Set icon based on transaction type (isExpense)
            if (transaction.isExpense()) {
                imageTransactionType.setImageResource(R.drawable.ic_arrow_downward);
                // Example for setting text color (ensure colors are defined in your colors.xml)
                // textTransactionAmount.setTextColor(ContextCompat.getColor(itemView.getContext(), R.color.expense_color));
            } else { // Income
                imageTransactionType.setImageResource(R.drawable.ic_arrow_upward);
                // textTransactionAmount.setTextColor(ContextCompat.getColor(itemView.getContext(), R.color.income_color));
            }

            // Format and display date
            if (transaction.getDate() > 0) {
                SimpleDateFormat dateFormat = new SimpleDateFormat("MMM dd, yyyy", Locale.getDefault());
                String dateString = dateFormat.format(new Date(transaction.getDate()));
                textViewDate.setText(dateString);
                textViewDate.setVisibility(View.VISIBLE);
            } else {
                textViewDate.setVisibility(View.GONE); // Hide if date is not valid
            }

            // Setup click listener for the edit icon
            if (imageEditTransaction != null) {
                imageEditTransaction.setOnClickListener(v -> {
                    if (editListener != null) {
                        Log.d(TAG, "Edit icon clicked for transaction: " + transaction.getDescription());
                        editListener.onEditClicked(transaction);
                    } else {
                        Log.w(TAG, "Edit icon clicked but no listener set for transaction: " + transaction.getDescription());
                    }
                });
            } else {
                Log.w(TAG, "imageEditTransaction is null. Check ID in item_transaction_home.xml.");
            }
        }
    }

} // --- End of TransactionAdapter class ---


