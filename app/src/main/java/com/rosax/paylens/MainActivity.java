package com.rosax.paylens; // Ensure this matches your package name

import android.os.Bundle;
import android.util.Log;
import android.view.Menu;
import android.view.MenuInflater;
import android.view.MenuItem;
import android.view.View;
import android.widget.Toast;

import androidx.appcompat.widget.SearchView;
import androidx.activity.OnBackPressedCallback;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.splashscreen.SplashScreen;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.lifecycle.ViewModelProvider; // <<< ADDED: For ViewModel instantiation
import androidx.navigation.NavController;
import androidx.navigation.fragment.NavHostFragment;
import androidx.viewpager2.widget.ViewPager2;

// import com.google.android.material.bottomnavigation.BottomNavigationView; // Not directly used here, but by binding
import com.rosax.paylens.databinding.ActivityMainBinding;
import com.rosax.paylens.SharedViewModel;   // <<< ADDED: Import your SharedViewModel
import com.rosax.paylens.ViewPagerAdapter;

public class MainActivity extends AppCompatActivity
        implements FragmentManager.OnBackStackChangedListener {

    private ActivityMainBinding binding;
    private ViewPagerAdapter viewPagerAdapter;
    private SharedViewModel sharedViewModel; // <<< ADDED: Declare SharedViewModel instance

    private static final String TAG = "MainActivity";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        SplashScreen.installSplashScreen(this);
        super.onCreate(savedInstanceState);
        Log.d(TAG, "onCreate started");

        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        Log.d(TAG, "MainActivity: onCreate - ContentView set.");

        setSupportActionBar(binding.topAppBar);
        Log.d(TAG, "Toolbar set as ActionBar.");

        // --- ADDED: Initialize Shared ViewModel ---
        // Scope it to the Activity (this) so it's shared by fragments
        sharedViewModel = new ViewModelProvider(this).get(SharedViewModel.class);
        Log.d(TAG, "SharedViewModel initialized.");
        // --- END OF ADDITION ---

        getSupportFragmentManager().addOnBackStackChangedListener(this);

        viewPagerAdapter = new ViewPagerAdapter(this);
        binding.viewPager.setAdapter(viewPagerAdapter);
        Log.d(TAG, "ViewPager and Adapter initialized.");

        setupBottomNavigation();
        setupViewPagerListener();
        Log.d(TAG, "MainActivity: BEFORE calling setupOnBackPressed()");
        setupOnBackPressed(); // Call after other setups that might affect back stack
        Log.d(TAG, "MainActivity: AFTER calling setupOnBackPressed()");
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        MenuInflater inflater = getMenuInflater();
        inflater.inflate(R.menu.main_menu, menu);
        Log.d(TAG, "onCreateOptionsMenu: Menu inflated.");

        MenuItem searchItem = menu.findItem(R.id.action_search);
        if (searchItem == null) {
            Log.e(TAG, "onCreateOptionsMenu: Could not find action_search in menu.");
            return true;
        }

        SearchView searchView = (SearchView) searchItem.getActionView();
        if (searchView == null) {
            Log.e(TAG, "onCreateOptionsMenu: SearchView is null. Check app:actionViewClass in menu XML.");
            return true;
        }

        searchView.setQueryHint("Search transactions...");

        searchView.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
            @Override
            public boolean onQueryTextSubmit(String query) {
                Log.d(TAG, "Search submitted: " + query);
                Toast.makeText(MainActivity.this, "Searching for: " + query, Toast.LENGTH_SHORT).show();

                // --- MODIFIED: Pass the query to SharedViewModel ---
                if (sharedViewModel != null) {
                    sharedViewModel.setSearchQuery(query);
                }
                // --- END OF MODIFICATION ---

                searchView.clearFocus();
                // searchItem.collapseActionView(); // Consider if you want to collapse on submit
                return true;
            }

            @Override
            public boolean onQueryTextChange(String newText) {
                Log.d(TAG, "Search text changed: " + newText);

                // --- MODIFIED: Pass the newText to SharedViewModel for live filtering ---
                if (sharedViewModel != null) {
                    sharedViewModel.setSearchQuery(newText);
                }
                // --- END OF MODIFICATION ---
                return true;
            }
        });

        searchItem.setOnActionExpandListener(new MenuItem.OnActionExpandListener() {
            @Override
            public boolean onMenuItemActionExpand(@NonNull MenuItem item) {
                Log.d(TAG, "Search view expanded.");
                // Optionally hide other menu items like profile when search is active
                // MenuItem profileItem = menu.findItem(R.id.action_profile);
                // if (profileItem != null) profileItem.setVisible(false);
                return true;
            }

            @Override
            public boolean onMenuItemActionCollapse(@NonNull MenuItem item) {
                Log.d(TAG, "Search view collapsed.");
                // Optionally show other menu items again
                // MenuItem profileItem = menu.findItem(R.id.action_profile);
                // if (profileItem != null) profileItem.setVisible(true);

                // --- MODIFIED: Clear search query in SharedViewModel when search is closed ---
                if (sharedViewModel != null) {
                    sharedViewModel.setSearchQuery(null); // Or "" (empty string)
                    // This ensures the list reverts to unfiltered state.
                }
                // --- END OF MODIFICATION ---
                return true;
            }
        });
        return true;
    }

    // (Continued from Part 1)

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        int itemId = item.getItemId();
        if (itemId == R.id.action_search) {
            // This is typically handled by the SearchView itself when it's an action view.
            Log.d(TAG, "Search icon selected (handled by SearchView).");
            return true;
        } else if (itemId == R.id.action_profile) {
            Log.d(TAG, "Profile icon selected.");
            Toast.makeText(this, "Hello sahil, Wellcome to Peofile!", Toast.LENGTH_SHORT).show();
            // TODO: Navigate to ProfileFragment or show profile dialog
            return true;
        }
        // Handle other menu items if you have them
        // ...

        return super.onOptionsItemSelected(item);
    }

    private void setupBottomNavigation() {
        binding.bottomNavigationView.setOnItemSelectedListener(navItem -> { // Changed 'item' to 'navItem' for clarity
            int itemId = navItem.getItemId();
            Log.d(TAG, "BottomNav item selected: " + navItem.getTitle());
            if (itemId == R.id.navigation_home) {
                binding.viewPager.setCurrentItem(0, true);
                return true;
            } else if (itemId == R.id.navigation_summary) {
                binding.viewPager.setCurrentItem(1, true);
                return true;
            } else if (itemId == R.id.navigation_settings) {
                binding.viewPager.setCurrentItem(2, true);
                return true;
            }
            return false;
        });
        Log.d(TAG, "Bottom navigation setup complete.");
    }

    private void setupViewPagerListener() {
        binding.viewPager.registerOnPageChangeCallback(new ViewPager2.OnPageChangeCallback() {
            @Override
            public void onPageSelected(int position) {
                super.onPageSelected(position);
                Log.d(TAG, "ViewPager page selected: " + position);
                switch (position) {
                    case 0:
                        binding.bottomNavigationView.setSelectedItemId(R.id.navigation_home);
                        break;
                    case 1:
                        binding.bottomNavigationView.setSelectedItemId(R.id.navigation_summary);
                        break;
                    case 2:
                        binding.bottomNavigationView.setSelectedItemId(R.id.navigation_settings);
                        break;
                    default:
                        Log.w(TAG, "ViewPager selected unknown position: " + position);
                        break;
                }
            }
        });
        Log.d(TAG, "ViewPager listener setup complete.");
    }

    private void setupOnBackPressed() {
        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                Log.d(TAG, "MainActivity: handleOnBackPressed triggered.");

                // Check if SearchView is active and expanded, if so, collapse it
                // Ensure topAppBar and its menu are available.
                if (binding.topAppBar != null && binding.topAppBar.getMenu() != null) {
                    MenuItem searchItem = binding.topAppBar.getMenu().findItem(R.id.action_search);
                    if (searchItem != null && searchItem.isActionViewExpanded()) {
                        Log.d(TAG, "Search view is expanded, collapsing it on back press.");
                        searchItem.collapseActionView(); // This will trigger onMenuItemActionCollapse
                        return; // Back press handled by collapsing search view
                    }
                } else {
                    Log.w(TAG, "handleOnBackPressed: topAppBar or its menu is null, cannot check searchItem state.");
                }


                Fragment globalModalFragment = getSupportFragmentManager().findFragmentById(R.id.fragment_container_modal);
                if (globalModalFragment != null && globalModalFragment.isVisible()) {
                    Log.d(TAG, "MainActivity: Global modal is visible, popping it.");
                    getSupportFragmentManager().popBackStack("addTransactionModal", FragmentManager.POP_BACK_STACK_INCLUSIVE);
                    return;
                }

                int currentViewPagerItem = binding.viewPager.getCurrentItem();
                ViewPagerAdapter adapter = (ViewPagerAdapter) binding.viewPager.getAdapter();

                if (adapter != null && adapter.getItemCount() > currentViewPagerItem) {
                    Fragment currentFragmentInViewPager = getSupportFragmentManager().findFragmentByTag("f" + currentViewPagerItem);

                    if (currentFragmentInViewPager instanceof HomeFragment) {
                        NavHostFragment nestedNavHostFragment = (NavHostFragment) currentFragmentInViewPager.getChildFragmentManager()
                                .findFragmentById(R.id.nav_host_fragment_home_container);

                        if (nestedNavHostFragment != null) {
                            NavController nestedNavController = nestedNavHostFragment.getNavController();
                            if (nestedNavController.getCurrentDestination() != null &&
                                    nestedNavController.getCurrentDestination().getId() != nestedNavController.getGraph().getStartDestinationId()) {
                                Log.d(TAG, "MainActivity: Nested NavController in HomeFragment can pop. Popping it.");
                                nestedNavController.popBackStack();
                                return;
                            }
                        }
                    }
                    // Add similar checks for other fragments with nested NavHosts if applicable
                }

                if (binding.viewPager.getCurrentItem() == 0) {
                    Log.d(TAG, "MainActivity: On first ViewPager page and no nested backstack or active search. Finishing.");
                    finish();
                } else {
                    Log.d(TAG, "MainActivity: Not on first ViewPager page. Selecting previous page.");
                    binding.viewPager.setCurrentItem(binding.viewPager.getCurrentItem() - 1, true);
                }
            }
        });
        Log.d(TAG, "MainActivity: Custom OnBackPressedCallback added.");
    }

    @Override
    public void onBackStackChanged() {
        Fragment modalFragment = getSupportFragmentManager().findFragmentById(R.id.fragment_container_modal);
        boolean isModalFragmentVisible = modalFragment != null && modalFragment.isVisible();
        Log.d(TAG, "onBackStackChanged. isModalFragmentVisible: " + isModalFragmentVisible);

        int mainUiVisibility = isModalFragmentVisible ? View.GONE : View.VISIBLE;
        int modalUiVisibility = isModalFragmentVisible ? View.VISIBLE : View.GONE;

        if (binding.viewPager.getVisibility() != mainUiVisibility) {
            binding.viewPager.setVisibility(mainUiVisibility);
            Log.d(TAG, "onBackStackChanged: ViewPager visibility set to " + (mainUiVisibility == View.VISIBLE ? "VISIBLE" : "GONE"));
        }
        if (binding.bottomNavigationView.getVisibility() != mainUiVisibility) {
            binding.bottomNavigationView.setVisibility(mainUiVisibility);
            Log.d(TAG, "onBackStackChanged: BottomNavigationView visibility set to " + (mainUiVisibility == View.VISIBLE ? "VISIBLE" : "GONE"));
        }

        View modalContainer = findViewById(R.id.fragment_container_modal);
        if (modalContainer != null && modalContainer.getVisibility() != modalUiVisibility) {
            modalContainer.setVisibility(modalUiVisibility);
            Log.d(TAG, "onBackStackChanged: Modal container visibility set to " + (modalUiVisibility == View.VISIBLE ? "VISIBLE" : "GONE"));
        }
    }

    // Removed commented out @OptIn annotations as they are not used.
    // Ensure any interface methods from fragments are correctly implemented if needed.
}
