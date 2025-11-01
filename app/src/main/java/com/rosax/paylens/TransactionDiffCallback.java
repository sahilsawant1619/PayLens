// In TransactionDiffCallback.java
package com.rosax.paylens; // Make sure this is your correct package name

import androidx.annotation.Nullable;
import androidx.recyclerview.widget.DiffUtil;
import java.util.List;

public class TransactionDiffCallback extends DiffUtil.Callback {

    private final List<Transaction> oldTransactionList;
    private final List<Transaction> newTransactionList;

    public TransactionDiffCallback(List<Transaction> oldTransactionList, List<Transaction> newTransactionList) {
        this.oldTransactionList = oldTransactionList;
        this.newTransactionList = newTransactionList;
    }

    @Override
    public int getOldListSize() {
        // Return the size of the old list.
        return oldTransactionList.size();
    }

    @Override
    public int getNewListSize() {
        // Return the size of the new list.
        return newTransactionList.size();
    }

    /**
     * Called by DiffUtil to decide whether two objects represent the same item.
     * For example, if your items have unique IDs, this method should check if their IDs are the same.
     *
     * @param oldItemPosition The position of the item in the old list.
     * @param newItemPosition The position of the item in the new list.
     * @return True if the two items represent the same object or false if they are different.
     */
    @Override
    public boolean areItemsTheSame(int oldItemPosition, int newItemPosition) {
        // This assumes your Transaction object has a unique 'id' field (long or int).
        // This 'id' should be the primary key from your Room database.
        // If your Transaction class does not have a unique ID, you might need to
        // compare other fields that uniquely identify a transaction, or add an ID.
        return oldTransactionList.get(oldItemPosition).getId() == newTransactionList.get(newItemPosition).getId();
    }

    /**
     * Called by DiffUtil when it wants to check whether two items have the same data.
     * DiffUtil uses this information to detect if the contents of an item have changed.
     * This method is called only if areItemsTheSame() returns true for these items.
     *
     * @param oldItemPosition The position of the item in the old list.
     * @param newItemPosition The position of the item in the new list.
     * @return True if the contents of the items are the same or false if they are different.
     */
    @Override
    public boolean areContentsTheSame(int oldItemPosition, int newItemPosition) {
        Transaction oldTransaction = oldTransactionList.get(oldItemPosition);
        Transaction newTransaction = newTransactionList.get(newItemPosition);

        // Compare all the fields that are displayed in your RecyclerView item
        // or that would cause a visual change if different.
        // Use .equals() for Strings and other objects, == for primitives.
        // Be careful with double comparison for equality due to precision;
        // sometimes a small epsilon comparison is needed, but for amounts that
        // are usually set precisely, == should be fine.

        return oldTransaction.getDescription().equals(newTransaction.getDescription()) &&
                oldTransaction.getAmount() == newTransaction.getAmount() && // For double, direct comparison is usually okay if values are set precisely
                oldTransaction.getCategory().equals(newTransaction.getCategory()) &&
                oldTransaction.getDate() == newTransaction.getDate() && // Assuming date is a long timestamp
                oldTransaction.getType().equals(newTransaction.getType()) && // Assuming getType() returns String like "Expense" or "Income"
                oldTransaction.isExpense() == newTransaction.isExpense(); // If you have an isExpense() boolean method
        // Add any other fields that affect the UI representation of the item.
    }

    /**
     * Optional: Called when areItemsTheSame() returns true and areContentsTheSame() returns false
     * to get a payload about the change.
     * This allows for more granular updates to the ViewHolder (e.g., updating only one TextView
     * instead of re-binding the entire item). For now, returning null or super is fine,
     * which will result in a full re-bind of the changed item.
     */
    @Nullable
    @Override
    public Object getChangePayload(int oldItemPosition, int newItemPosition) {
        // You can return a Bundle or any object containing the changed fields.
        // If you return non-null, onBindViewHolder(ViewHolder, int, List<Object>) will be called.
        // For simplicity, we'll return null, causing a full rebind of the item if contents changed.
        return super.getChangePayload(oldItemPosition, newItemPosition);
        // return null; // Also valid if you don't implement payloads
    }
}
