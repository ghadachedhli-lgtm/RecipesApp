package com.example.cookbookapp.activities;

import android.app.Activity;
import android.content.Intent;

import com.example.cookbookapp.R;
import com.google.android.material.bottomnavigation.BottomNavigationView;

/**
 * Shared bottom-navigation wiring so tab transitions stay smooth and avoid duplicate back-stack loops.
 */
public final class BistroNav {

    private BistroNav() {}

    public static void setup(Activity activity, BottomNavigationView bottomNav, int selectedItemId) {
        bottomNav.setSelectedItemId(selectedItemId);
        bottomNav.setOnItemSelectedListener(item -> {
            int itemId = item.getItemId();
            if (itemId == selectedItemId) {
                return true;
            }
            if (itemId == R.id.nav_add_recipe) {
                activity.startActivity(new Intent(activity, AddRecipeActivity.class));
                return false;
            }

            Class<? extends Activity> target;
            if (itemId == R.id.nav_all) {
                target = MainActivity.class;
            } else if (itemId == R.id.nav_favorites) {
                target = ActivityFavorites.class;
            } else if (itemId == R.id.nav_mine) {
                target = ProfileActivity.class;
            } else {
                return false;
            }

            Intent intent = new Intent(activity, target);
            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
            activity.startActivity(intent);
            activity.overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
            if (!(activity instanceof MainActivity)) {
                activity.finish();
            }
            return true;
        });
    }
}
