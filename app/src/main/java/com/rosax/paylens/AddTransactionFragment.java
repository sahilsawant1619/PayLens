package com.rosax.paylens; // ****** ENSURE THIS IS YOUR ACTUAL PACKAGE NAME ******

import android.os.Bundle;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.ActionBar;
import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.LiveData; // <<< ADDED for observing single transaction
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.NavController;
import androidx.navigation.Navigation;
// Navigation component arguments (if using Safe Args, you'd import the generated Args class)
// import androidx.navigation.NavArgs; (Example, not used directly here without Safe Args)

import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.RadioGroup;
import android.widget.Toast;
import com.airbnb.lottie.LottieAnimationView;

import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

import java.util.Locale; // <<< ADDED for formatting amount

public class AddTransactionFragment extends Fragment {

    private static final String ADD_FRAG_TAG = "AddTransactionFragment";
    


    private TextInputLayout textInputLayoutDescription;
    private TextInputEditText editTextDescription;
    private TextInputLayout textInputLayoutAmount;
    private TextInputEditText editTextAmount;
    private TextInputLayout textInputLayoutCategory;
    private TextInputEditText editTextCategory;
    private RadioGroup radioGroupTransactionType;
    private Button buttonSaveTransaction;

    private TransactionViewModel transactionViewModel;
    private CharSequence originalToolbarTitle;

    private NavController navController;

    private LottieAnimationView lottieAnimationViewFragment;

    // --- START OF CHANGES ---
    private boolean isEditMode = false; // Flag to determine if we are adding or editing
    private long currentTransactionId = -1L; // To store the ID of the transaction being edited, -1L for new
    private Transaction transactionToEdit; // To store the full transaction object being edited
    // --- END OF CHANGES ---

    public AddTransactionFragment() {
        // Required empty public constructor
        Log.d(ADD_FRAG_TAG, "Constructor called");
    }

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        Log.d(ADD_FRAG_TAG, "onCreate called");

        transactionViewModel = new ViewModelProvider(requireActivity()).get(TransactionViewModel.class);
        Log.d(ADD_FRAG_TAG, "TransactionViewModel initialized");

        // --- START OF CHANGES: Retrieve transactionId from arguments ---
        if (getArguments() != null) {
            // The key "transactionId" must match the argument name defined in your nav_graph.xml
            // The defaultValue -1L (or any sentinel value) indicates "add new" mode.
            currentTransactionId = getArguments().getLong("transactionId", -1L);
            if (currentTransactionId != -1L) {
                isEditMode = true;
                Log.d(ADD_FRAG_TAG, "Edit mode. Transaction ID: " + currentTransactionId);
            } else {
                Log.d(ADD_FRAG_TAG, "Add mode (new transaction).");
            }
        } else {
            Log.d(ADD_FRAG_TAG, "No arguments found, defaulting to Add mode.");
        }
        // --- END OF CHANGES ---
    }

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @NonNull ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        Log.d(ADD_FRAG_TAG, "onCreateView called");
        View view = inflater.inflate(R.layout.fragment_add_transaction, container, false);
        Log.d(ADD_FRAG_TAG, "R.layout.fragment_add_transaction inflated successfully.");
        return view;
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        Log.d(ADD_FRAG_TAG, "onViewCreated called.");

        navController = Navigation.findNavController(view);
        Log.d(ADD_FRAG_TAG, "NavController initialized.");

        // Initialize views
        textInputLayoutDescription = view.findViewById(R.id.text_input_layout_description);
        editTextDescription = view.findViewById(R.id.edit_text_description);
        textInputLayoutAmount = view.findViewById(R.id.text_input_layout_amount);
        editTextAmount = view.findViewById(R.id.edit_text_amount);
        textInputLayoutCategory = view.findViewById(R.id.text_input_layout_category);
        editTextCategory = view.findViewById(R.id.edit_text_category);
        radioGroupTransactionType = view.findViewById(R.id.radio_group_transaction_type);
        buttonSaveTransaction = view.findViewById(R.id.button_save_transaction);

        lottieAnimationViewFragment = view.findViewById(R.id.lottie_animation_view_fragment);

        buttonSaveTransaction.setOnClickListener(v -> {
            if (saveTransaction()) { // saveTransaction now returns a boolean
                // Hide animation BEFORE navigating or popping back stack
                if (lottieAnimationViewFragment != null) {
                    lottieAnimationViewFragment.setVisibility(View.GONE);
                    lottieAnimationViewFragment.pauseAnimation(); // Good practice to pause/cancel
                }
                // Navigate back or pop stack
                if (navController != null) { // Good practice to check for null
                    navController.popBackStack();
                } else {
                    String TAG = "null";
                    Log.e(TAG, "NavController is null, cannot popBackStack.");
                }
            }
            
        });



        if (buttonSaveTransaction != null) {
            buttonSaveTransaction.setOnClickListener(v -> processSaveOrUpdate()); // Renamed method
            Log.d(ADD_FRAG_TAG, "Save/Update button listener set.");
        } else {
            Log.e(ADD_FRAG_TAG, "buttonSaveTransaction is NULL! Check ID R.id.button_save_transaction in XML.");
        }

        // ... (code from onViewCreated up to the isEditMode check)
        // --- START OF CHANGES: Handle Edit Mode ---
        if (isEditMode) {
            if (buttonSaveTransaction != null) {
                // Ensure you have a string resource for "Update", e.g., <string name="button_update_transaction">Update</string>
                buttonSaveTransaction.setText(getString(R.string.button_update_transaction));
            }
            // Fetch the transaction details and populate the form
            // Ensure your ViewModel has a method like getTransactionById(long id) that returns LiveData<Transaction>
            LiveData<Transaction> transactionLiveData = transactionViewModel.getTransactionById(currentTransactionId);
            if (transactionLiveData != null) {
                transactionLiveData.observe(getViewLifecycleOwner(), transaction -> {
                    // This observer will be called when the data is fetched or updated.
                    if (transaction != null) {
                        transactionToEdit = transaction; // Store for update operation
                        populateForm(transaction);
                        Log.d(ADD_FRAG_TAG, "Form populated with transaction data for ID: " + currentTransactionId);
                        // Optional: Remove observer if you only want to load data once.
                        // However, keeping it might be fine if the underlying data doesn't change
                        // while this screen is open, or if you want to reflect such changes (less common for edit forms).
                        // transactionLiveData.removeObservers(getViewLifecycleOwner());
                    } else {
                        // This case might occur if the transaction was deleted after navigation started
                        // or if the ID is somehow invalid post-check.
                        Log.e(ADD_FRAG_TAG, "Transaction with ID " + currentTransactionId + " not found in database after observing.");
                        if (isAdded() && getContext() != null) {
                            Toast.makeText(getContext(), getString(R.string.error_transaction_not_found), Toast.LENGTH_LONG).show(); // Use string resource
                        }
                        // Navigate back as the transaction to edit doesn't exist.
                        if (getParentFragmentManager() != null) {
                            getParentFragmentManager().popBackStack();
                        }
                    }
                });
            } else {
                Log.e(ADD_FRAG_TAG, "ViewModel.getTransactionById() returned null LiveData for ID: " + currentTransactionId);
                if (isAdded() && getContext() != null) {
                    Toast.makeText(getContext(), getString(R.string.error_loading_transaction), Toast.LENGTH_LONG).show(); // Use string resource
                }
                // Navigate back as we can't load the transaction.
                if (getParentFragmentManager() != null) {
                    getParentFragmentManager().popBackStack();
                }
            }
        } else {
            // Add mode: ensure button text is "Save Transaction" (it should be by default from XML)
            // and clear the form (though it should be empty on new instance, this is for robustness)
            if (buttonSaveTransaction != null) {
                // Ensure you have a string resource, e.g., <string name="button_save_transaction">Save Transaction</string>
                buttonSaveTransaction.setText(getString(R.string.button_save_transaction));
            }
            clearForm(); // Ensure form is clear for new entry
            Log.d(ADD_FRAG_TAG, "Add mode: UI set for new transaction.");
        }
        // --- END OF CHANGES ---
    }

    private boolean saveTransaction() {


        return false;
    }

    // --- START OF CHANGES: New method to populate form for editing ---
    private void populateForm(Transaction transaction) {
        if (transaction == null) {
            Log.e(ADD_FRAG_TAG, "populateForm: Transaction data is null. Cannot populate.");
            return;
        }
        Log.d(ADD_FRAG_TAG, "Populating form with: " + transaction.getDescription());

        if (editTextDescription != null) editTextDescription.setText(transaction.getDescription());
        if (editTextAmount != null) {
            // Format the double amount back to a string for the EditText
            // Using Locale.US to ensure dot as decimal separator for Double.toString,
            // or use String.format with a specific locale if needed for display consistency.
            editTextAmount.setText(String.format(Locale.US, "%.2f", transaction.getAmount()));
        }
        if (editTextCategory != null) editTextCategory.setText(transaction.getCategory());

        if (radioGroupTransactionType != null) {
            if (transaction.isExpense()) {
                radioGroupTransactionType.check(R.id.radio_button_expense);
            } else {
                radioGroupTransactionType.check(R.id.radio_button_income);
            }
        }
        // Note: The date is not directly editable in your current form.
        // If you add a date picker, you would populate it here:
        // e.g., updateDatePicker(transaction.getDate());
    }
    // --- END OF CHANGES ---

    @Override
    public void onResume() {
        super.onResume();
        Log.d(ADD_FRAG_TAG, "onResume called.");
        updateToolbarTitle(); // Call method to set title based on mode
    }

    // --- START OF CHANGES: Method to update toolbar title ---
    private void updateToolbarTitle() {
        if (getActivity() instanceof AppCompatActivity) {
            ActionBar actionBar = ((AppCompatActivity) getActivity()).getSupportActionBar();
            if (actionBar != null) {
                if (originalToolbarTitle == null) { // Store original title only once
                    originalToolbarTitle = actionBar.getTitle();
                }
                if (isEditMode) {
                    // Ensure you have a string resource, e.g., <string name="title_edit_transaction">Edit Transaction</string>
                    actionBar.setTitle(getString(R.string.title_edit_transaction));
                } else {
                    // Ensure you have a string resource, e.g., <string name="title_add_transaction">Add Transaction</string>
                    actionBar.setTitle(getString(R.string.title_add_transaction));
                }
            }
        }
    }

    @Override
    public void onPause() {
        super.onPause();
        Log.d(ADD_FRAG_TAG, "onPause called.");
        // Restore original toolbar title if it was changed
        if (getActivity() instanceof AppCompatActivity) {
            ActionBar actionBar = ((AppCompatActivity) getActivity()).getSupportActionBar();
            if (actionBar != null && originalToolbarTitle != null) {
                // Only restore if it was actually changed by this fragment
                // This check might be more complex if other fragments also change the title.
                // For simplicity, we assume this fragment is the primary modifier during its lifecycle.
                actionBar.setTitle(originalToolbarTitle);
                
            }
        }

        if (lottieAnimationViewFragment != null && lottieAnimationViewFragment.getVisibility() == View.VISIBLE) {
            String TAG = null;
            Log.d(TAG, "onPause: Hiding Lottie animation.");
            lottieAnimationViewFragment.setVisibility(View.GONE);
            lottieAnimationViewFragment.pauseAnimation(); // Pause it as well
        }
    }

    // --- START OF CHANGES: Renamed and modified from saveTransaction() ---
    private void processSaveOrUpdate() {
        Log.d(ADD_FRAG_TAG, "processSaveOrUpdate called. Edit mode: " + isEditMode);

        if (editTextDescription == null || editTextAmount == null || editTextCategory == null ||
                textInputLayoutDescription == null || textInputLayoutAmount == null || textInputLayoutCategory == null ||
                radioGroupTransactionType == null) {
            Log.e(ADD_FRAG_TAG, "processSaveOrUpdate: One or more essential views are null. Cannot proceed.");
            if (isAdded() && getContext() != null) {
                Toast.makeText(getContext(), "Error: Form not fully initialized.", Toast.LENGTH_SHORT).show();
            }
            return;
        }

        String descriptionVal = editTextDescription.getText() != null ? editTextDescription.getText().toString().trim() : "";
        String amountStr = editTextAmount.getText() != null ? editTextAmount.getText().toString().trim() : "";
        String categoryVal = editTextCategory.getText() != null ? editTextCategory.getText().toString().trim() : "";

        boolean isValid = true;
        if (descriptionVal.isEmpty()) {
            textInputLayoutDescription.setError(getString(R.string.error_description_empty));
            isValid = false;
        } else {
            textInputLayoutDescription.setError(null);
        }

        if (amountStr.isEmpty()) {
            textInputLayoutAmount.setError(getString(R.string.error_amount_empty));
            isValid = false;
        } else {
            textInputLayoutAmount.setError(null);
        }

        if (categoryVal.isEmpty()) {
            textInputLayoutCategory.setError(getString(R.string.error_category_empty));
            isValid = false;
        } else {
            textInputLayoutCategory.setError(null);
        }

        if (!isValid) {
            Log.d(ADD_FRAG_TAG, "Validation failed. Not proceeding.");
            return;
        }

        double amountValue;
        try {
            amountValue = Double.parseDouble(amountStr);
            if (amountValue <= 0) {
                textInputLayoutAmount.setError(getString(R.string.error_amount_invalid));
                Log.d(ADD_FRAG_TAG, "Amount is invalid (<=0).");
                return;
            }
        } catch (NumberFormatException e) {
            textInputLayoutAmount.setError(getString(R.string.error_amount_invalid));
            Log.e(ADD_FRAG_TAG, "Invalid number format for amount: " + amountStr, e);
            return;
        }

        int selectedTypeId = radioGroupTransactionType.getCheckedRadioButtonId();
        boolean isExpense;
        String transactionTypeString; // Assuming your Transaction POJO still uses this

        if (selectedTypeId == R.id.radio_button_expense) {
            isExpense = true;
            transactionTypeString = "Expense";
        } else if (selectedTypeId == R.id.radio_button_income) {
            isExpense = false;
            transactionTypeString = "Income";
        } else {
            Log.e(ADD_FRAG_TAG, "No transaction type selected.");
            if (isAdded() && getContext() != null) {
                Toast.makeText(getContext(), "Please select a transaction type.", Toast.LENGTH_SHORT).show();
            }
            return;
        }

        if (isEditMode) {
            // --- UPDATE EXISTING TRANSACTION ---
            if (transactionToEdit != null) {
                transactionToEdit.setDescription(descriptionVal);
                transactionToEdit.setAmount(amountValue);
                transactionToEdit.setCategory(categoryVal);
                transactionToEdit.setExpense(isExpense);
                transactionToEdit.setType(transactionTypeString);
                // transactionToEdit.setDate(...) // Date is not editable in current form, so it remains unchanged.
                // If you add a date picker, update it here.

                transactionViewModel.update(transactionToEdit);
                Log.d(ADD_FRAG_TAG, "Transaction update requested via ViewModel for ID: " + transactionToEdit.getId());
                if (isAdded() && getContext() != null) {
                    Toast.makeText(getContext(), getString(R.string.toast_transaction_updated), Toast.LENGTH_SHORT).show(); // Use string resource
                }
            } else {
                Log.e(ADD_FRAG_TAG, "Attempted to update, but transactionToEdit is null. This should not happen in edit mode if data loaded correctly.");
                if (isAdded() && getContext() != null) {
                    Toast.makeText(getContext(), "Error: Could not update transaction. Data missing.", Toast.LENGTH_LONG).show();
                }
                // Optionally navigate back or show a more specific error
                return; // Prevent further execution like popping back stack if update failed critically
            }
        } else {
            // --- INSERT NEW TRANSACTION ---
            long currentDateTimestamp = System.currentTimeMillis();
            Transaction newTransaction = new Transaction();
            newTransaction.setDescription(descriptionVal);
            newTransaction.setAmount(amountValue);
            newTransaction.setCategory(categoryVal);
            newTransaction.setDate(currentDateTimestamp);
            newTransaction.setExpense(isExpense);
            newTransaction.setType(transactionTypeString); // Set the String type field

            transactionViewModel.insert(newTransaction);
            Log.d(ADD_FRAG_TAG, "Transaction insertion requested via ViewModel.");
            if (isAdded() && getContext() != null) {
                Toast.makeText(getContext(), getString(R.string.toast_transaction_saved), Toast.LENGTH_SHORT).show(); // Use string resource
            }
        }

        // Common actions after save or update
        // No need to call clearForm() here if navigating away
        if (getParentFragmentManager() != null) {
            Log.d(ADD_FRAG_TAG, "Popping back stack after save/update.");
            getParentFragmentManager().popBackStack();
        } else {
            Log.e(ADD_FRAG_TAG, "Cannot pop back stack post-save/update. ParentFragmentManager is null.");
        }
    }
    // --- END OF CHANGES ---

    private void clearForm() {
        Log.d(ADD_FRAG_TAG, "clearForm called.");
        if (editTextDescription == null || editTextAmount == null || editTextCategory == null ||
                textInputLayoutDescription == null || textInputLayoutAmount == null || textInputLayoutCategory == null ||
                radioGroupTransactionType == null) {
            Log.e(ADD_FRAG_TAG, "clearForm: One or more views are null. Cannot clear.");
            return;
        }

        editTextDescription.setText("");
        editTextAmount.setText("");
        editTextCategory.setText("");

        if (radioGroupTransactionType.findViewById(R.id.radio_button_expense) != null) {
            radioGroupTransactionType.check(R.id.radio_button_expense);
        } else {
            Log.w(ADD_FRAG_TAG, "Radio button for expense (R.id.radio_button_expense) not found to check as default in clearForm.");
            radioGroupTransactionType.clearCheck();
        }

        textInputLayoutDescription.setError(null);
        textInputLayoutAmount.setError(null);
        textInputLayoutCategory.setError(null);

        // Request focus on the first field, typically description
        if (editTextDescription.requestFocus()) {
            Log.d(ADD_FRAG_TAG, "Focus requested on description field after clearing form.");
        }
    }


    // ... (previous code in AddTransactionFragment.java including processSaveOrUpdate and clearForm)

    @Override
    public void onDestroyView() {
        Log.d(ADD_FRAG_TAG, "onDestroyView called.");
        super.onDestroyView();

        if (lottieAnimationViewFragment != null) {
            String TAG = null;
            Log.d(TAG, "onDestroyView: Cleaning up Lottie animation.");
            lottieAnimationViewFragment.setVisibility(View.GONE); // Ensure it's hidden
            lottieAnimationViewFragment.cancelAnimation(); // Stop any ongoing animation
            lottieAnimationViewFragment = null; // Release reference
        }
        
        // Nullify view references to help prevent memory leaks and issues with view recreation
        textInputLayoutDescription = null;
        editTextDescription = null;
        textInputLayoutAmount = null;
        editTextAmount = null;
        textInputLayoutCategory = null;
        editTextCategory = null;
        radioGroupTransactionType = null;
        buttonSaveTransaction = null;
        

        // --- START OF CHANGES: Nullify edit mode specific fields ---
        transactionToEdit = null; // Clear the reference to the transaction being edited
        originalToolbarTitle = null; // Clear the stored original title
        // --- END OF CHANGES ---
        Log.d(ADD_FRAG_TAG, "Views and edit-specific fields nullified in onDestroyView.");
    }

    @Override
    public void onDestroy() {
        Log.d(ADD_FRAG_TAG, "onDestroy called.");
        super.onDestroy();
        editTextDescription = null;
        editTextAmount = null;
        editTextCategory = null;
        lottieAnimationViewFragment = null;
        buttonSaveTransaction = null;
        // ViewModel instances are managed by the ViewModelProvider and lifecycle components.
        // No explicit cleanup of transactionViewModel is typically needed here.
        // If you had any other resources specific to the fragment's instance (not views),
        // you might clean them up here, but usually, onDestroyView is for view-related cleanup.
    }

    

    // --- START OF CHANGES: Ensure your ViewModel has getTransactionById ---
    // NOTE: This is a reminder. This method should be in your TransactionViewModel.java
    // public LiveData<Transaction> getTransactionById(long id) {
    //    return repository.getTransactionById(id); // Example delegation
    // }
    // --- END OF CHANGES ---

    // --- START OF CHANGES: Ensure your ViewModel has update method ---
    // NOTE: This is a reminder. This method should be in your TransactionViewModel.java
    // public void update(Transaction transaction) {
    //    repository.update(transaction); // Example delegation
    // }
    // --- END OF CHANGES ---

    // --- START OF CHANGES: Ensure your ViewModel has insert method ---
    // NOTE: This is a reminder. This method should be in your TransactionViewModel.java
    // public void insert(Transaction transaction) {
    //    repository.insert(transaction); // Example delegation
    // }
    // --- END OF CHANGES ---
}



