package com.example.cookbookapp.activities;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.cookbookapp.R;
import com.example.cookbookapp.adapters.MyRecipesAdapter;
import com.example.cookbookapp.database.DatabaseHelper;
import com.example.cookbookapp.database.SessionManager;
import com.example.cookbookapp.models.Recipe;
import com.google.android.material.bottomnavigation.BottomNavigationView;

import java.util.List;

public class MyRecipesActivity extends AppCompatActivity {

    private RecyclerView recyclerView;
    private LinearLayout layoutEmpty;
    private DatabaseHelper db;
    private SessionManager session;
    private MyRecipesAdapter adapter;
    private BottomNavigationView bottomNav;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_my_recipes);

        db = new DatabaseHelper(this);
        session = new SessionManager(this);

        // ── Toolbar ──────────────────────────────────────────────
        androidx.appcompat.widget.Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle("My Recipes");
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }
        toolbar.setNavigationOnClickListener(v -> finish());

        // ── Views ────────────────────────────────────────────────
        recyclerView = findViewById(R.id.recyclerView);
        layoutEmpty = findViewById(R.id.layoutEmpty);
        bottomNav = findViewById(R.id.bottomNav);

        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        setupBottomNavigation();
        loadMyRecipes();
    }

    private void setupBottomNavigation() {
        // Highlighting the profile icon since My Recipes is part of the user's section
        bottomNav.setSelectedItemId(R.id.nav_mine);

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
                startActivity(new Intent(this, ActivityFavorites.class));
                overridePendingTransition(0, 0);
                finish();
                return true;
            } else if (itemId == R.id.nav_mine) {
                startActivity(new Intent(this, ProfileActivity.class));
                overridePendingTransition(0, 0);
                finish();
                return true;
            }
            return false;
        });
    }

    private void loadMyRecipes() {
        List<Recipe> myRecipes = db.getMyRecipes(session.getUsername());

        if (myRecipes.isEmpty()) {
            recyclerView.setVisibility(View.GONE);
            layoutEmpty.setVisibility(View.VISIBLE);
            return;
        }

        recyclerView.setVisibility(View.VISIBLE);
        layoutEmpty.setVisibility(View.GONE);

        adapter = new MyRecipesAdapter(
                myRecipes,
                recipe -> {
                    // Click -> Detail
                    Intent intent = new Intent(this, RecipeDetailActivity.class);
                    intent.putExtra("recipe_id", recipe.getId());
                    startActivity(intent);
                },
                recipe -> {
                    // Edit
                    Intent intent = new Intent(this, EditRecipeActivity.class);
                    intent.putExtra("recipe_id", recipe.getId());
                    startActivity(intent);
                },
                (recipe, position) -> {
                    // Delete -> Trash can logic
                    new AlertDialog.Builder(this)
                            .setTitle("Supprimer la recette")
                            .setMessage("Voulez-vous vraiment supprimer \"" + recipe.getTitle() + "\" ?")
                            .setPositiveButton("Supprimer", (dialog, which) -> {
                                db.deleteRecipe(recipe.getId());
                                adapter.removeAt(position);
                                if (adapter.getItemCount() == 0) {
                                    recyclerView.setVisibility(View.GONE);
                                    layoutEmpty.setVisibility(View.VISIBLE);
                                }
                                Toast.makeText(this, "Recette supprimée", Toast.LENGTH_SHORT).show();
                            })
                            .setNegativeButton("Annuler", null)
                            .show();
                }
        );

        recyclerView.setAdapter(adapter);
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadMyRecipes();
    }
}
