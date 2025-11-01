package com.rosax.paylens; // Ensure this is your actual package name

import android.os.Bundle;
import android.util.Log; // Keep for logging if needed
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.navigation.NavController; // Will be used by the child NavHostFragment
import androidx.navigation.fragment.NavHostFragment; // Important for nested navigation

public class HomeFragment extends Fragment {

    private static final String TAG = "HomeFragment"; // Updated TAG for clarity

    // No ViewModel, Adapter, RecyclerView, or other UI elements directly in this Fragment anymore.
    // All that logic has been moved to HomeBaseContentFragment.

    public HomeFragment() {
        // Required empty public constructor
    }

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        Log.d(TAG, "onCreate: HomeFragment (Container)");
        // Any setup that HomeFragment itself needs, if any (usually minimal now).
        // ViewModel initialization previously here is now in HomeBaseContentFragment.
    }

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        Log.d(TAG, "onCreateView: Inflating layout for HomeFragment (Container)");
        // Inflate the layout for this fragment.
        // This layout (fragment_home.xml) will soon be modified to only contain
        // a FragmentContainerView for the NavHostFragment.
        return inflater.inflate(R.layout.fragment_home, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        Log.d(TAG, "onViewCreated: HomeFragment (Container)");

        // --- ADDED CODE for Nested Navigation ---
        // Find the NavHostFragment within this HomeFragment's layout.
        // We will define R.id.nav_host_fragment_home_container in fragment_home.xml in the next step.
        NavHostFragment navHostFragment = (NavHostFragment) getChildFragmentManager()
                .findFragmentById(R.id.nav_host_fragment_home_container);

        if (navHostFragment != null) {
            // Set the navigation graph for this nested NavHostFragment.
            // This graph (home_nav_graph.xml) defines navigation starting with HomeBaseContentFragment.
            navHostFragment.getNavController().setGraph(R.navigation.home_nav_graph);
            Log.d(TAG, "Nested NavHostFragment found and graph set to home_nav_graph.");
        } else {
            Log.e(TAG, "Could not find NavHostFragment with ID nav_host_fragment_home_container. " +
                    "Ensure it's defined in fragment_home.xml and HomeFragment is correctly inflated.");
            // Fallback or alternative setup if needed, though ideally, it should be found.
            // For instance, if you prefer to create it programmatically if not found:
            /* NavHostFragment finalHost = NavHostFragment.create(R.navigation.home_nav_graph);
             getChildFragmentManager().beginTransaction()
                    .replace(R.id.nav_host_fragment_home_container, finalHost) // you'd need a FrameLayout in fragment_home.xml
                  .setPrimaryNavigationFragment(finalHost) // Important for back button behavior within this nested graph
                    .commit();*/
        }
        // --- END OF ADDED CODE ---

        // All other UI setup (RecyclerView, FAB clicks, ViewModel observation)
        // has been moved to HomeBaseContentFragment, which will be loaded by the
        // NavHostFragment above.
    }

    // All other methods previously in HomeFragment (like setupRecyclerView, observeViewModel, etc.)
    // have been removed as their functionality is now in HomeBaseContentFragment.
}