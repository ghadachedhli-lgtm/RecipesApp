package com.example.cookbookapp.activities;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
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

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        toolbar.setNavigationOnClickListener(v -> finish());

        recyclerView = findViewById(R.id.recyclerView);
        layoutEmpty = findViewById(R.id.layoutEmpty);
        bottomNav = findViewById(R.id.bottomNav);
        Button btnCreateFirst = findViewById(R.id.btnCreateFirst);

        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        btnCreateFirst.setOnClickListener(v ->
                startActivity(new Intent(this, AddRecipeActivity.class)));

        BistroNav.setup(this, bottomNav, R.id.nav_mine);
        loadMyRecipes();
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
                    Intent intent = new Intent(this, RecipeDetailActivity.class);
                    intent.putExtra("recipe_id", recipe.getId());
                    startActivity(intent);
                },
                recipe -> {
                    Intent intent = new Intent(this, EditRecipeActivity.class);
                    intent.putExtra("recipe_id", recipe.getId());
                    startActivity(intent);
                },
                (recipe, position) -> new AlertDialog.Builder(this)
                        .setTitle("Delete Recipe")
                        .setMessage("Are you sure you want to remove \"" + recipe.getTitle() + "\"?")
                        .setPositiveButton("Delete", (dialog, which) -> {
                            db.deleteRecipe(recipe.getId());
                            adapter.removeAt(position);
                            if (adapter.getItemCount() == 0) {
                                recyclerView.setVisibility(View.GONE);
                                layoutEmpty.setVisibility(View.VISIBLE);
                            }
                            Toast.makeText(this, "Recipe removed", Toast.LENGTH_SHORT).show();
                        })
                        .setNegativeButton("Cancel", null)
                        .show()
        );

        recyclerView.setAdapter(adapter);
    }

    @Override
    protected void onResume() {
        super.onResume();
        BistroNav.setup(this, bottomNav, R.id.nav_mine);
        loadMyRecipes();
    }
}
