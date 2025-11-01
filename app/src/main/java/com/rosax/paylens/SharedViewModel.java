package com.rosax.paylens; // Or your specific package

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

public class SharedViewModel extends ViewModel {

    // MutableLiveData to hold the search query.
    // Only this ViewModel should be able to change its value.
    private final MutableLiveData<String> searchQuery = new MutableLiveData<>();
    private final MutableLiveData<Boolean> showAddTransactionAnimation = new MutableLiveData<>();


    // Public method to update the search query.
    // Called from MainActivity when the user types or submits a search.
    public void setSearchQuery(String query) {
        searchQuery.setValue(query);
    }

    // LiveData to be observed by Fragments.
    // Fragments can observe this to get updates but cannot change its value directly.
    public LiveData<String> getSearchQuery() {
        return searchQuery;
    }



    // You can add other shared data here if needed in the future.
    // For example, if multiple fragments need to react to a user login/logout event,
    // you could add LiveData for that here.
}