package com.example.cookbookapp.activities;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.cookbookapp.R;
import com.example.cookbookapp.adapters.RecipeAdapter;
import com.example.cookbookapp.database.DatabaseHelper;
import com.example.cookbookapp.database.SessionManager;
import com.example.cookbookapp.models.Recipe;
import com.google.android.material.bottomnavigation.BottomNavigationView;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

public class MainActivity extends AppCompatActivity {

    private static final String[] CATEGORIES = {
            "All", "Main course", "Breakfast", "Dessert", "Tunisian", "Healthy", "Asian"
    };
    private static final String[] SORT_OPTIONS = {
            "Newest First", "Top Rated", "Quickest Prep Time", "Alphabetical (A–Z)"
    };

    RecyclerView recyclerView;
    DatabaseHelper db;
    SessionManager session;
    EditText etSearch;
    ImageButton ivFilter;
    LinearLayout llCategories, layoutEmpty;
    TextView tvWelcome, tvFilterStatus;
    Button btnResetFilters;
    BottomNavigationView bottomNav;

    private String selectedCategory = "All";
    private int sortIndex = 0;
    private List<Recipe> fullList = new ArrayList<>();
    private final List<TextView> categoryChips = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        session = new SessionManager(this);
        if (!session.isLoggedIn()) {
            startActivity(new Intent(this, LoginActivity.class));
            finish();
            return;
        }

        setContentView(R.layout.activity_main);
        setSupportActionBar(findViewById(R.id.toolbar));

        db              = new DatabaseHelper(this);
        recyclerView    = findViewById(R.id.recyclerView);
        etSearch        = findViewById(R.id.etSearch);
        ivFilter        = findViewById(R.id.ivFilter);
        llCategories    = findViewById(R.id.llCategories);
        layoutEmpty     = findViewById(R.id.layoutEmpty);
        tvWelcome       = findViewById(R.id.tvWelcome);
        tvFilterStatus  = findViewById(R.id.tvFilterStatus);
        btnResetFilters = findViewById(R.id.btnResetFilters);
        bottomNav       = findViewById(R.id.bottomNav);

        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        tvWelcome.setText("Bonjour, " + session.getUsername() + "!");

        buildCategoryChips();

        etSearch.addTextChangedListener(new TextWatcher() {
            public void beforeTextChanged(CharSequence s, int st, int c, int a) {}
            public void afterTextChanged(Editable s) {}
            public void onTextChanged(CharSequence s, int st, int b, int c) { applyFilters(); }
        });

        ivFilter.setOnClickListener(v -> showSortDialog());
        btnResetFilters.setOnClickListener(v -> resetAllFilters());

        BistroNav.setup(this, bottomNav, R.id.nav_all);
        loadRecipes();
    }

    private void buildCategoryChips() {
        llCategories.removeAllViews();
        categoryChips.clear();
        for (String category : CATEGORIES) {
            TextView chip = (TextView) getLayoutInflater()
                    .inflate(R.layout.item_category_chip, llCategories, false);
            chip.setText(category);
            chip.setOnClickListener(v -> {
                selectedCategory = category;
                updateChipStyles();
                applyFilters();
            });
            llCategories.addView(chip);
            categoryChips.add(chip);
        }
        updateChipStyles();
    }

    private void updateChipStyles() {
        int activeText = ContextCompat.getColor(this, android.R.color.white);
        int inactiveText = ContextCompat.getColor(this, R.color.colorText);
        for (int i = 0; i < categoryChips.size(); i++) {
            TextView chip = categoryChips.get(i);
            boolean active = CATEGORIES[i].equals(selectedCategory);
            chip.setBackgroundResource(active ? R.drawable.bg_chip_selected : R.drawable.bg_chip_unselected);
            chip.setTextColor(active ? activeText : inactiveText);
        }
    }

    private void showSortDialog() {
        new AlertDialog.Builder(this)
                .setTitle("Sort Today's Menu")
                .setSingleChoiceItems(SORT_OPTIONS, sortIndex, (dialog, which) -> {
                    sortIndex = which;
                    applyFilters();
                    dialog.dismiss();
                })
                .setNeutralButton("Reset Filters", (dialog, which) -> resetAllFilters())
                .setNegativeButton("Close", null)
                .show();
    }

    private void resetAllFilters() {
        selectedCategory = "All";
        sortIndex = 0;
        etSearch.setText("");
        updateChipStyles();
        applyFilters();
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (bottomNav != null) {
            BistroNav.setup(this, bottomNav, R.id.nav_all);
        }
        if (tvWelcome != null) {
            tvWelcome.setText("Bonjour, " + session.getUsername() + "!");
        }
        loadRecipes();
    }

    private void loadRecipes() {
        fullList = db.getAllRecipes();
        applyFilters();
    }

    private void applyFilters() {
        Locale locale = Locale.getDefault();
        String query = etSearch.getText().toString().trim().toLowerCase(locale);
        String cat = "All".equals(selectedCategory) ? "" : selectedCategory;

        List<Recipe> filtered = new ArrayList<>();
        for (Recipe r : fullList) {
            boolean matchQuery = query.isEmpty()
                    || r.getTitle().toLowerCase(locale).contains(query)
                    || r.getIngredients().toLowerCase(locale).contains(query)
                    || r.getCategory().toLowerCase(locale).contains(query);
            boolean matchCat = cat.isEmpty() || r.getCategory().equals(cat);
            if (matchQuery && matchCat) {
                filtered.add(r);
            }
        }

        if (sortIndex == 1) {
            Collections.sort(filtered, (a, b) -> Float.compare(b.getRating(), a.getRating()));
        } else if (sortIndex == 2) {
            Collections.sort(filtered, Comparator.comparingInt(Recipe::getPrepTime));
        } else if (sortIndex == 3) {
            Collections.sort(filtered, (a, b) -> a.getTitle().compareToIgnoreCase(b.getTitle()));
        }

        String status = filtered.size() + (filtered.size() == 1 ? " dish" : " dishes");
        if (!cat.isEmpty()) status += " • " + cat;
        if (sortIndex > 0) status += " • " + SORT_OPTIONS[sortIndex];
        tvFilterStatus.setText(status);

        boolean empty = filtered.isEmpty();
        layoutEmpty.setVisibility(empty ? View.VISIBLE : View.GONE);
        recyclerView.setVisibility(empty ? View.GONE : View.VISIBLE);

        RecipeAdapter adapter = new RecipeAdapter(filtered, db, recipe -> {
            Intent i = new Intent(this, RecipeDetailActivity.class);
            i.putExtra("recipe_id", recipe.getId());
            startActivity(i);
        }, (recipe, position) -> {
            if (recipe.getOwnerUsername().equals(session.getUsername())) {
                new AlertDialog.Builder(this)
                        .setTitle("Delete Recipe")
                        .setMessage("Remove \"" + recipe.getTitle() + "\" from your cookbook?")
                        .setPositiveButton("Delete", (d, w) -> {
                            db.deleteRecipe(recipe.getId());
                            loadRecipes();
                        })
                        .setNegativeButton("Cancel", null)
                        .show();
            }
        });
        recyclerView.setAdapter(adapter);
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.main_menu, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        int id = item.getItemId();
        if (id == R.id.action_logout) {
            new AlertDialog.Builder(this)
                    .setTitle("Sign Out")
                    .setMessage("Step out of the kitchen for now?")
                    .setPositiveButton("Sign Out", (d, w) -> {
                        session.logout();
                        Intent i = new Intent(this, LoginActivity.class);
                        i.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK
                                | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                        startActivity(i);
                    })
                    .setNegativeButton("Stay", null)
                    .show();
            return true;
        } else if (id == R.id.action_profile) {
            startActivity(new Intent(this, ProfileActivity.class));
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
}
