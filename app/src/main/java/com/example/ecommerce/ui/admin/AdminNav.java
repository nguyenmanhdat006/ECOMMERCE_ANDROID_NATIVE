package com.example.ecommerce.ui.admin;

import androidx.fragment.app.Fragment;
import androidx.lifecycle.SavedStateHandle;
import androidx.navigation.NavBackStackEntry;
import androidx.navigation.NavController;
import androidx.navigation.fragment.NavHostFragment;



public final class AdminNav {

    private static final String KEY_DATA_CHANGED = "dataChanged";

    private AdminNav() {
    }


    public static void markChanged(Fragment fragment) {
        NavBackStackEntry previous = NavHostFragment.findNavController(fragment).getPreviousBackStackEntry();
        if (previous != null) {
            previous.getSavedStateHandle().set(KEY_DATA_CHANGED, true);
        }
    }


    public static void backWithChange(Fragment fragment) {
        markChanged(fragment);
        NavHostFragment.findNavController(fragment).popBackStack();
    }




    public static void onDataChanged(Fragment fragment, int screenId, Runnable onChanged) {
        NavController navController = NavHostFragment.findNavController(fragment);
        NavBackStackEntry entry = navController.getBackStackEntry(screenId);
        SavedStateHandle state = entry.getSavedStateHandle();
        state.<Boolean>getLiveData(KEY_DATA_CHANGED, false).observe(fragment.getViewLifecycleOwner(), changed -> {
            if (changed) {
                state.set(KEY_DATA_CHANGED, false);
                onChanged.run();
            }
        });
    }
}
