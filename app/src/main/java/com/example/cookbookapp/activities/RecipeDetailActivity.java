package com.example.cookbookapp.activities;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.RatingBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.cookbookapp.R;
import com.example.cookbookapp.adapters.RecipeImageLoader;
import com.example.cookbookapp.database.DatabaseHelper;
import com.example.cookbookapp.database.SessionManager;
import com.example.cookbookapp.models.Recipe;

import java.util.Locale;

public class RecipeDetailActivity extends AppCompatActivity {

    TextView tvTitle, tvCategory, tvCategoryStat, tvIngredients, tvSteps, tvOwner, tvDescription, tvCookingTime;
    ImageView ivRecipeImage;
    RatingBar ratingBar;
    ImageButton btnFavorite, btnFavoriteHero, btnBack;
    Button btnEdit;
    DatabaseHelper db;
    SessionManager session;
    Recipe recipe;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_recipe_detail);

        db = new DatabaseHelper(this);
        session = new SessionManager(this);

        ivRecipeImage   = findViewById(R.id.ivRecipeImage);
        btnBack         = findViewById(R.id.btnBack);
        btnFavoriteHero = findViewById(R.id.btnFavoriteHero);
        tvTitle         = findViewById(R.id.tvTitle);
        tvCategory      = findViewById(R.id.tvCategory);
        tvCategoryStat  = findViewById(R.id.tvCategoryStat);
        tvCookingTime   = findViewById(R.id.tvCookingTime);
        tvOwner         = findViewById(R.id.tvOwner);
        ratingBar       = findViewById(R.id.ratingBar);
        tvDescription   = findViewById(R.id.tvDescription);
        tvIngredients   = findViewById(R.id.tvIngredients);
        tvSteps         = findViewById(R.id.tvSteps);
        btnFavorite     = findViewById(R.id.btnFavorite);
        btnEdit         = findViewById(R.id.btnEdit);

        int recipeId = getIntent().getIntExtra("recipe_id", -1);
        if (recipeId == -1) { finish(); return; }

        recipe = db.getRecipeById(recipeId);
        if (recipe == null) { finish(); return; }

        bindData();

        if (recipe.getOwnerUsername() != null && !recipe.getOwnerUsername().equals(session.getUsername())) {
            btnEdit.setVisibility(View.GONE);
        }

        if (ratingBar != null) {
            ratingBar.setOnRatingBarChangeListener((rb, rating, fromUser) -> {
                if (fromUser) {
                    recipe.setRating(rating);
                    db.updateRating(recipe.getId(), rating);
                    Toast.makeText(this, "Rating saved (" + rating + " ★)", Toast.LENGTH_SHORT).show();
                }
            });
        }

        View.OnClickListener favoriteToggleListener = v -> {
            int newVal = recipe.isFavorite() == 1 ? 0 : 1;
            recipe.setFavorite(newVal);
            db.updateFavorite(recipe.getId(), newVal);
            updateFavoriteBtn();
            Toast.makeText(this, newVal == 1 ? "Saved to Favorites" : "Removed from Favorites",
                    Toast.LENGTH_SHORT).show();
        };

        if (btnFavorite != null) btnFavorite.setOnClickListener(favoriteToggleListener);
        if (btnFavoriteHero != null) btnFavoriteHero.setOnClickListener(favoriteToggleListener);

        if (btnEdit != null) {
            btnEdit.setOnClickListener(v -> {
                Intent i = new Intent(this, EditRecipeActivity.class);
                i.putExtra("recipe_id", recipe.getId());
                startActivity(i);
            });
        }

        if (btnBack != null) {
            btnBack.setOnClickListener(v -> finish());
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (recipe != null) {
            recipe = db.getRecipeById(recipe.getId());
            if (recipe != null) bindData();
        }
    }

    private void bindData() {
        if (tvTitle != null) tvTitle.setText(recipe.getTitle());
        if (tvCategory != null) tvCategory.setText(recipe.getCategory());
        if (tvCategoryStat != null) tvCategoryStat.setText(recipe.getCategory());

        String timeStr = recipe.getPrepTime() + " min";
        if (tvCookingTime != null) tvCookingTime.setText(timeStr);

        if (tvIngredients != null) tvIngredients.setText(recipe.getIngredients());
        if (tvSteps != null) tvSteps.setText(recipe.getSteps());
        if (tvOwner != null) tvOwner.setText("Chef " + recipe.getOwnerUsername());

        if (tvDescription != null) {
            String cat = (recipe.getCategory() != null)
                    ? recipe.getCategory().toLowerCase(Locale.getDefault()) : "bistro";
            tvDescription.setText("Savor this cozy " + cat
                    + " dish prepared with fresh ingredients and Parisian kitchen care.");
        }

        if (ratingBar != null) ratingBar.setRating(recipe.getRating());
        updateFavoriteBtn();
        RecipeImageLoader.load(ivRecipeImage, recipe.getImageUri());
    }

    private void updateFavoriteBtn() {
        boolean isFav = (recipe.isFavorite() == 1);
        if (btnFavorite != null) btnFavorite.setActivated(isFav);
        if (btnFavoriteHero != null) btnFavoriteHero.setActivated(isFav);
    }
}
