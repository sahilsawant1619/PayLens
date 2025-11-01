package com.rosax.paylens;

// Keep existing imports
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.os.Bundle;
import android.text.TextUtils; // <<< ADDED: For checking empty/null strings
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider; // Already here, used for TransactionViewModel
import androidx.navigation.NavController;
import androidx.navigation.Navigation;
import androidx.recyclerview.widget.ItemTouchHelper;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

import com.google.android.material.card.MaterialCardView;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.snackbar.Snackbar;
// import com.rosax.paylens.SharedViewModel; // <<< ADDED: Import SharedViewModel (will be uncommented)

import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.List; // <<< ADDED: For holding the original list
import java.util.Locale;
import java.util.stream.Collectors; // <<< ADDED: For stream-based filtering (Java 8+)

public class HomeBaseContentFragment extends Fragment {

    private static final String TAG = "HomeBaseContentFrag";

    private TransactionViewModel transactionViewModel;
    private SharedViewModel sharedViewModel; // <<< ADDED: Declare SharedViewModel instance
    private TransactionAdapter transactionAdapter;
    private RecyclerView recyclerViewTransactions;
    private FloatingActionButton fabAddTransaction;
    private SwipeRefreshLayout swipeRefreshLayout;
    private TextView textViewTodaysSpendAmount;
    private NavController navController;

    // This list will hold the original, unfiltered list of transactions from the TransactionViewModel
    private final List<Transaction> originalTransactionList = new ArrayList<>(); // <<< ADDED: For storing the full list

    // --- Fields for the "Today's Spend" card icon cycling ---
    private MaterialCardView cardTodaySpend;
    private ImageView imageIconCycler;
    private final int[] iconDrawables = {
            R.drawable.ic_wallet, R.drawable.ic_rupee, R.drawable.ic_card,
            R.drawable.ic_bank, R.drawable.ic_coin, R.drawable.ic_graph
    };
    private int currentIconIndex = 0;


    public HomeBaseContentFragment() {
        // Required empty public constructor
    }

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        Log.d(TAG, "onCreate called");

        // Initialize TransactionViewModel (scoped to activity)
        transactionViewModel = new ViewModelProvider(requireActivity()).get(TransactionViewModel.class);

        // --- ADDED: Initialize SharedViewModel (scoped to activity) ---
        // This ensures it's the same instance as in MainActivity
        sharedViewModel = new ViewModelProvider(requireActivity()).get(SharedViewModel.class);
        Log.d(TAG, "SharedViewModel initialized in Fragment.");
        // --- END OF ADDITION ---
    }

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        Log.d(TAG, "onCreateView called");
        return inflater.inflate(R.layout.fragment_home_base_content, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        Log.d(TAG, "onViewCreated called");

        navController = Navigation.findNavController(view);

        recyclerViewTransactions = view.findViewById(R.id.recycler_view_transactions);
        fabAddTransaction = view.findViewById(R.id.fab_add_expense);
        swipeRefreshLayout = view.findViewById(R.id.swipe_refresh_layout);
        textViewTodaysSpendAmount = view.findViewById(R.id.text_todays_spend_amount);
        cardTodaySpend = view.findViewById(R.id.card_today_spend);
        imageIconCycler = view.findViewById(R.id.image_icon_cycler);

        setupRecyclerViewAdapter(); // Adapter needs to be setup before RecyclerView
        setupRecyclerView();
        setupFab();
        setupSwipeRefresh();
        setupItemTouchHelper();
        observeTransactionViewModel(); // <<< RENAMED: For clarity
        observeSharedViewModel();    // <<< ADDED: New method to observe search queries
        setupCyclingIconCard();

        Log.d(TAG, "onViewCreated completed. NavController: " + (navController != null));
    }

    private void setupCyclingIconCard() {
        if (cardTodaySpend != null && imageIconCycler != null) {
            cardTodaySpend.setOnClickListener(v -> {
                currentIconIndex = (currentIconIndex + 1) % iconDrawables.length;
                imageIconCycler.setImageResource(iconDrawables[currentIconIndex]);
                Log.d(TAG, "Today's Spend card clicked. New icon index: " + currentIconIndex);
            });
            Log.d(TAG, "Cycling icon card setup complete.");
        } else {
            if (cardTodaySpend == null) Log.e(TAG, "cardTodaySpend is null.");
            if (imageIconCycler == null) Log.e(TAG, "imageIconCycler is null.");
        }
    }

    private void setupRecyclerViewAdapter() {
        Log.d(TAG, "setupRecyclerViewAdapter called");


        TransactionAdapter.OnTransactionEditListener editListener = transaction -> {
            Log.d(TAG, "Edit clicked for transaction ID: " + transaction.getId());
            Bundle args = new Bundle();
            args.putLong("transactionId", transaction.getId());
            if (navController != null) {
                navController.navigate(R.id.action_homeBaseContentFragment_to_addTransactionFragment, args);
            } else {
                Log.e(TAG, "NavController is null, cannot navigate to edit.");
            }
        };
        // Initialize with an empty list; it will be populated by the ViewModel
        transactionAdapter = new TransactionAdapter(editListener);
        Log.d(TAG, "TransactionAdapter initialized.");
    }

    private void setupRecyclerView() {
        // ... (setupRecyclerView method remains largely the same)
        Log.d(TAG, "setupRecyclerView called");


        if (recyclerViewTransactions == null) {
            Log.e(TAG, "RecyclerView is null in setupRecyclerView. Cannot proceed.");
            return;
        }
        if (transactionAdapter == null) {
            Log.e(TAG, "TransactionAdapter is null in setupRecyclerView. Re-initializing.");
            setupRecyclerViewAdapter(); // Fallback
        }
        recyclerViewTransactions.setLayoutManager(new LinearLayoutManager(getContext()));
        recyclerViewTransactions.setAdapter(transactionAdapter);
        Log.d(TAG, "RecyclerView setup complete with adapter.");
    }

    private void setupFab() {
        // ... (setupFab method remains the same)
        // (Continued from the middle of setupFab() method)
        Log.d(TAG, "setupFab called");
        if (fabAddTransaction == null) {
            Log.e(TAG, "FAB is null in setupFab. Cannot set listener."); // <<< Line where it likely cut off
            return;
        }
        fabAddTransaction.setOnClickListener(v -> {
            Log.d(TAG, "FAB clicked to add new transaction.");
            if (navController != null) {
                Bundle args = new Bundle();
                args.putLong("transactionId", -1L); // Indicate new transaction
                navController.navigate(R.id.action_homeBaseContentFragment_to_addTransactionFragment, args);
            } else {
                Log.e(TAG, "NavController is null, cannot navigate to add transaction.");
            }
        });
        Log.d(TAG, "FAB setup complete.");
    }

    // <<< RENAMED from observeViewModel to observeTransactionViewModel for clarity ---
    private void observeTransactionViewModel() {
        Log.d(TAG, "observeTransactionViewModel called");
        if (transactionViewModel == null) {
            Log.e(TAG, "transactionViewModel is null. Cannot observe LiveData.");
            return;
        }

        transactionViewModel.getAllTransactions().observe(getViewLifecycleOwner(), transactions -> {
            Log.d(TAG, "Transactions LiveData updated. Count: " + (transactions != null ? transactions.size() : "null"));
            if (transactions != null) {
                originalTransactionList.clear(); // <<< ADDED: Clear previous original list
                originalTransactionList.addAll(transactions); // <<< ADDED: Store the full list
                // Initially, display all transactions or apply current filter if any
                String currentQuery = sharedViewModel.getSearchQuery().getValue(); // <<< ADDED: Check if a query is already active
                filterTransactionList(currentQuery); // <<< MODIFIED: Call filter method
            } else {
                Log.w(TAG, "Received null transaction list from ViewModel.");
                originalTransactionList.clear(); // <<< ADDED: Clear original list
                transactionAdapter.submitList(new ArrayList<>()); // Submit empty list
            }
        });

        transactionViewModel.todaysSpend.observe(getViewLifecycleOwner(), spendAmount -> {
            if (textViewTodaysSpendAmount == null) {
                Log.e(TAG, "textViewTodaysSpendAmount is null. Cannot update UI.");
                return;
            }
            double amountToFormat = spendAmount != null ? spendAmount : 0.0;
            Locale indiaLocale = new Locale("en", "IN");
            NumberFormat currencyFormatter = NumberFormat.getCurrencyInstance(indiaLocale);
            String formattedAmount = currencyFormatter.format(amountToFormat);
            textViewTodaysSpendAmount.setText(formattedAmount);
            Log.d(TAG, "Today's spend UI updated with: " + formattedAmount);
        });

        transactionViewModel.isRefreshing.observe(getViewLifecycleOwner(), isRefreshing -> {
            Log.d(TAG, "isRefreshing LiveData updated: " + isRefreshing);
            if (swipeRefreshLayout != null) {
                swipeRefreshLayout.setRefreshing(isRefreshing);
            } else {
                Log.w(TAG, "swipeRefreshLayout is null.");
            }
        });
        Log.d(TAG, "TransactionViewModel observers are set up.");
    }

    // --- ADDED: Method to observe SharedViewModel for search queries ---
    private void observeSharedViewModel() {
        if (sharedViewModel == null) {
            Log.e(TAG, "sharedViewModel is null. Cannot observe search queries.");
            return;
        }
        Log.d(TAG, "Setting up observer for SharedViewModel's searchQuery");
        sharedViewModel.getSearchQuery().observe(getViewLifecycleOwner(), query -> {
            Log.d(TAG, "Search query received from SharedViewModel: " + query);
            filterTransactionList(query); // Call the filter method
        });
    }
    // --- END OF ADDITION ---

    // --- ADDED: Method to filter the transaction list and update the adapter ---
    private void filterTransactionList(String query) {
        if (transactionAdapter == null) {
            Log.e(TAG, "filterTransactionList: transactionAdapter is null. Cannot filter.");
            return;
        }

        if (TextUtils.isEmpty(query)) {
            // If query is null or empty, display the original full list
            transactionAdapter.submitList(new ArrayList<>(originalTransactionList)); // Submit a copy
            Log.d(TAG, "Filter query is empty, showing all " + originalTransactionList.size() + " transactions.");
        } else {
            String lowerCaseQuery = query.toLowerCase().trim();
            // Perform filtering (example: by description or category)
            // This uses Java 8 streams. For older versions, use a loop.
            List<Transaction> filteredList = originalTransactionList.stream()
                    .filter(transaction ->
                            (transaction.getDescription() != null && transaction.getDescription().toLowerCase().contains(lowerCaseQuery)) ||
                                    (transaction.getCategory() != null && transaction.getCategory().toLowerCase().contains(lowerCaseQuery)) ||
                                    (String.valueOf(transaction.getAmount()).contains(lowerCaseQuery)) // Example: search by amount string
                    )
                    .collect(Collectors.toList());
            transactionAdapter.submitList(filteredList);
            Log.d(TAG, "Filtered list submitted to adapter. Query: '" + query + "', Found: " + filteredList.size() + " items.");
        }
    }
    // --- END OF ADDITION ---

    private void setupSwipeRefresh() {
        // ... (setupSwipeRefresh method remains the same)
        Log.d(TAG, "setupSwipeRefresh called");
        if (swipeRefreshLayout == null) {
            Log.w(TAG, "swipeRefreshLayout is null in setupSwipeRefresh. Cannot set listener.");
            return;
        }
        swipeRefreshLayout.setOnRefreshListener(() -> {
            Log.d(TAG, "Swipe to refresh triggered by user.");
            if (transactionViewModel != null) {
                transactionViewModel.refreshTransactions(); // Call ViewModel to refresh data
            } else {
                Log.e(TAG, "transactionViewModel is null. Cannot trigger refresh.");
                swipeRefreshLayout.setRefreshing(false); // Stop the indicator if VM is null
            }
        });
        Log.d(TAG, "SwipeRefreshLayout listener setup complete.");
    }

    // (Continued from Part 1 - after setupSwipeRefresh method)

    private void setupItemTouchHelper() {
        Log.d(TAG, "setupItemTouchHelper called");
        if (recyclerViewTransactions == null || transactionAdapter == null) {
            Log.e(TAG, "Cannot setup ItemTouchHelper: RecyclerView or TransactionAdapter is null.");
            return;
        }

        ItemTouchHelper.SimpleCallback swipeToDeleteCallback = new ItemTouchHelper.SimpleCallback(
                0, // dragDirs: 0
                ItemTouchHelper.RIGHT // swipeDirs: Allow swipe from left to right
        ) {
            private final ColorDrawable background = new ColorDrawable();
            private final int backgroundColor = Color.parseColor("#FF0000"); // Red
            private Drawable deleteIcon;
            private int intrinsicWidth;
            private int intrinsicHeight;
            private boolean iconInitialized = false;

            @Override
            public boolean onMove(@NonNull RecyclerView recyclerView, @NonNull RecyclerView.ViewHolder viewHolder, @NonNull RecyclerView.ViewHolder target) {
                return false; // Not used
            }

            @Override
            public void onSwiped(@NonNull RecyclerView.ViewHolder viewHolder, int direction) {
                int position = viewHolder.getAdapterPosition();
                if (position == RecyclerView.NO_POSITION) {
                    Log.w(TAG, "onSwiped called for NO_POSITION.");
                    return;
                }
                // --- MODIFICATION: Get transaction from the original list if filtering is active ---
                // Or, ensure your adapter's getItemAt(position) correctly reflects the currently displayed (filtered) list.
                // For simplicity with ListAdapter, we usually get it from the adapter's current list.
                // If your adapter doesn't have `getTransactionAt`, you'd need to fetch it based on the
                // adapter's current list. Assuming `transactionAdapter.getTransactionAt(position)`
                // correctly gets the item from the potentially filtered list:
                Transaction transactionToDelete = transactionAdapter.getTransactionAt(position);


                if (transactionToDelete != null) {
                    Log.d(TAG, "Transaction swiped for deletion: ID " + transactionToDelete.getId());
                    transactionViewModel.delete(transactionToDelete); // ViewModel handles DB operation

                    // --- MODIFICATION: Show Snackbar using the main view of the fragment ---
                    Snackbar.make(requireView(), "Transaction deleted", Snackbar.LENGTH_LONG)
                            .setAction("UNDO", v -> {
                                Log.d(TAG, "UNDO action clicked for transaction: " + transactionToDelete.getDescription());
                                transactionViewModel.insert(transactionToDelete);
                                // Note: If filtering is active, UNDO might not immediately show the item
                                // if it doesn't match the current filter. The item is re-inserted into the DB
                                // and will appear if the filter is cleared or matches.
                            })
                            .show();
                } else {
                    Log.w(TAG, "onSwiped: Transaction to delete at position " + position + " was null. Adapter list size: " + transactionAdapter.getItemCount());
                }
            }

            @Override
            public void onChildDraw(@NonNull Canvas c, @NonNull RecyclerView recyclerView,
                                    @NonNull RecyclerView.ViewHolder viewHolder,
                                    float dX, float dY, int actionState, boolean isCurrentlyActive) {
                View itemView = viewHolder.itemView;
                int itemHeight = itemView.getBottom() - itemView.getTop();
                boolean isCancelled = dX == 0f && !isCurrentlyActive;

                if (isCancelled) {
                    super.onChildDraw(c, recyclerView, viewHolder, dX, dY, actionState, isCurrentlyActive);
                    return;
                }

                if (!iconInitialized && itemView.getContext() != null) {
                    deleteIcon = ContextCompat.getDrawable(itemView.getContext(), R.drawable.ic_delete_swipe);
                    if (deleteIcon != null) {
                        intrinsicWidth = deleteIcon.getIntrinsicWidth();
                        intrinsicHeight = deleteIcon.getIntrinsicHeight();
                    }
                    iconInitialized = true;
                }

                background.setColor(backgroundColor);
                if (dX > 0) { // Swiping to the RIGHT
                    background.setBounds(itemView.getLeft(), itemView.getTop(),
                            itemView.getLeft() + (int) dX, itemView.getBottom());
                } else { // Swiping to the LEFT (or no swipe)
                    background.setBounds(0, 0, 0, 0); // Clear background
                }
                background.draw(c);

                if (dX > 0 && deleteIcon != null) { // Only draw icon when swiping right
                    int deleteIconTop = itemView.getTop() + (itemHeight - intrinsicHeight) / 2;
                    int deleteIconMargin = (itemHeight - intrinsicHeight) / 2; // Margin from left
                    int deleteIconLeft = itemView.getLeft() + deleteIconMargin;
                    int deleteIconRight = itemView.getLeft() + deleteIconMargin + intrinsicWidth;
                    int deleteIconBottom = deleteIconTop + intrinsicHeight;

                    // Draw icon only if there's enough space revealed by the swipe
                    if ((itemView.getLeft() + (int) dX) > deleteIconRight) {
                        deleteIcon.setBounds(deleteIconLeft, deleteIconTop, deleteIconRight, deleteIconBottom);
                        deleteIcon.draw(c);
                    }
                }
                super.onChildDraw(c, recyclerView, viewHolder, dX, dY, actionState, isCurrentlyActive);
            }
        };

        new ItemTouchHelper(swipeToDeleteCallback).attachToRecyclerView(recyclerViewTransactions);
        Log.d(TAG, "ItemTouchHelper with custom swipe-to-delete (RIGHT swipe) attached to RecyclerView.");
    }


    @Override
    public void onDestroyView() {
        super.onDestroyView();
        Log.d(TAG, "onDestroyView called");
        // Nullify views to avoid memory leaks
        recyclerViewTransactions = null;
        fabAddTransaction = null;
        swipeRefreshLayout = null;
        textViewTodaysSpendAmount = null;
        cardTodaySpend = null;
        imageIconCycler = null;
        // transactionAdapter = null; // Generally, ListAdapter handles its own lifecycle well with submitList.
        // If you have specific cleanup in adapter, consider it.
        // navController = null; // Managed by Navigation component
        originalTransactionList.clear(); // <<< ADDED: Clear the original list
        Log.d(TAG, "Views nullified and originalTransactionList cleared in onDestroyView.");
    }
}
