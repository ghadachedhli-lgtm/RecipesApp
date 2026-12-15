package com.example.cookbookapp.activities;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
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

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        toolbar.setNavigationOnClickListener(v -> finish());

        rvFavorites = findViewById(R.id.recyclerView);
        layoutEmpty = findViewById(R.id.layoutEmpty);
        bottomNav   = findViewById(R.id.bottomNav);
        Button btnExplore = findViewById(R.id.btnExplore);

        db = new DatabaseHelper(this);
        rvFavorites.setLayoutManager(new LinearLayoutManager(this));

        btnExplore.setOnClickListener(v -> {
            Intent intent = new Intent(this, MainActivity.class);
            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
            startActivity(intent);
            finish();
        });

        BistroNav.setup(this, bottomNav, R.id.nav_favorites);
        loadFavorites();
    }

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
                        (recipe, position) -> new AlertDialog.Builder(this)
                                .setTitle("Remove from Favorites")
                                .setMessage("Remove \"" + recipe.getTitle() + "\" from your favorites?")
                                .setPositiveButton("Remove", (dialog, which) -> {
                                    db.updateFavorite(recipe.getId(), 0);
                                    adapter.removeAt(position);
                                    if (adapter.getItemCount() == 0) {
                                        rvFavorites.setVisibility(View.GONE);
                                        layoutEmpty.setVisibility(View.VISIBLE);
                                    }
                                })
                                .setNegativeButton("Keep", null)
                                .show()
                );
                rvFavorites.setAdapter(adapter);
            });
        }).start();
    }

    @Override
    protected void onResume() {
        super.onResume();
        BistroNav.setup(this, bottomNav, R.id.nav_favorites);
        loadFavorites();
    }
}
