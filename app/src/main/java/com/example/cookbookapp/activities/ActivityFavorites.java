package com.example.cookbookapp.activities;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.LinearLayout;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.cookbookapp.R;
import com.example.cookbookapp.adapters.FavoritesAdapter;
import com.example.cookbookapp.database.DatabaseHelper;
import com.example.cookbookapp.models.Recipe;
import com.google.android.material.bottomnavigation.BottomNavigationView;

import java.util.List;

public class ActivityFavorites extends AppCompatActivity {

    private RecyclerView rvFavorites;
    private LinearLayout layoutEmpty;
    private DatabaseHelper db;
    private FavoritesAdapter adapter;
    private BottomNavigationView bottomNav;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_favorites);

        // ── Toolbar ──────────────────────────────────────────────
        androidx.appcompat.widget.Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle("My Favorites");
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }
        toolbar.setNavigationOnClickListener(v -> finish());

        // ── Views ────────────────────────────────────────────────
        rvFavorites = findViewById(R.id.recyclerView);
        layoutEmpty = findViewById(R.id.layoutEmpty);
        bottomNav   = findViewById(R.id.bottomNav);

        db = new DatabaseHelper(this);
        rvFavorites.setLayoutManager(new LinearLayoutManager(this));

        setupBottomNavigation();
        loadFavorites();
    }

    private void setupBottomNavigation() {
        bottomNav.setSelectedItemId(R.id.nav_favorites);
        bottomNav.setOnItemSelectedListener(item -> {
            int itemId = item.getItemId();

            if (itemId == R.id.nav_all) {
                startActivity(new Intent(this, MainActivity.class));
                overridePendingTransition(0, 0);
                finish();
                return true;
            } else if (itemId == R.id.nav_add_recipe) {
                startActivity(new Intent(this, AddRecipeActivity.class));
                return false;
            } else if (itemId == R.id.nav_favorites) {
                return true;
            } else if (itemId == R.id.nav_mine) {
                startActivity(new Intent(this, ProfileActivity.class));
                return false;
            }
            return false;
        });
    }

    // ─────────────────────────────────────────────────────────────
    //  Load & display favorites
    // ─────────────────────────────────────────────────────────────

    // ✅ APRÈS — charge en arrière-plan
    private void loadFavorites() {
        new Thread(() -> {
            List<Recipe> favorites = db.getFavoriteRecipes();

            runOnUiThread(() -> {
                if (favorites.isEmpty()) {
                    rvFavorites.setVisibility(View.GONE);
                    layoutEmpty.setVisibility(View.VISIBLE);
                    return;
                }

                rvFavorites.setVisibility(View.VISIBLE);
                layoutEmpty.setVisibility(View.GONE);

                adapter = new FavoritesAdapter(
                        favorites,
                        recipe -> {
                            Intent intent = new Intent(this, RecipeDetailActivity.class);
                            intent.putExtra("recipe_id", recipe.getId());
                            startActivity(intent);
                        },
                        (recipe, position) -> {
                            new AlertDialog.Builder(this)
                                    .setTitle("Retirer des favoris")
                                    .setMessage("Retirer \"" + recipe.getTitle() + "\" ?")
                                    .setPositiveButton("Retirer", (dialog, which) -> {
                                        db.updateFavorite(recipe.getId(), 0);
                                        adapter.removeAt(position);
                                        if (adapter.getItemCount() == 0) {
                                            rvFavorites.setVisibility(View.GONE);
                                            layoutEmpty.setVisibility(View.VISIBLE);
                                        }
                                    })
                                    .setNegativeButton("Annuler", null)
                                    .show();
                        }
                );
                rvFavorites.setAdapter(adapter);
            });
        }).start();
    }
    // ─────────────────────────────────────────────────────────────
    //  Refresh when returning from detail (user may have changed fav)
    // ─────────────────────────────────────────────────────────────

    @Override
    protected void onResume() {
        super.onResume();
        bottomNav.setSelectedItemId(R.id.nav_favorites);
        loadFavorites();
    }
}
