package com.rosax.paylens; // Make sure this matches your actual package name

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentActivity; // Or AppCompatActivity if your MainActivity extends it
import androidx.viewpager2.adapter.FragmentStateAdapter;

// Import your actual fragment classes.
// Ensure these paths are correct based on where your fragment files are located.
import com.rosax.paylens.HomeFragment;
import com.rosax.paylens.SummaryFragment;
import com.rosax.paylens.SettingsFragment;

public class ViewPagerAdapter extends FragmentStateAdapter {

    // The number of tabs/fragments. This MUST match your BottomNavigationView items.
    private static final int NUM_TABS = 3;

    public ViewPagerAdapter(@NonNull FragmentActivity fragmentActivity) {
        super(fragmentActivity);
    }

    @NonNull
    @Override
    public Fragment createFragment(int position) {
        // This method is called when the ViewPager2 needs a new fragment for a given position.
        // The order of cases (0, 1, 2) should match the visual order of your
        // BottomNavigationView menu items from left to right.

        switch (position) {
            case 0:
                // First tab (leftmost in BottomNavigationView)
                return new HomeFragment();
            case 1:
                // Second tab
                return new SummaryFragment();
            case 2:
                // Third tab (rightmost in BottomNavigationView)
                return new SettingsFragment();
            default:
                // This should ideally not be reached if NUM_TABS is correct
                // and matches your BottomNavigationView items.
                // Return a default fragment or handle error appropriately.
                return new HomeFragment(); // Fallback to HomeFragment
        }
    }

    @Override
    public int getItemCount() {
        // This method returns the total number of fragments/tabs.
        return NUM_TABS;
    }
}