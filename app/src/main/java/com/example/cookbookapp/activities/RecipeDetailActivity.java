package com.example.cookbookapp.activities;

import android.content.Intent;
import android.net.Uri;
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
import com.example.cookbookapp.database.DatabaseHelper;
import com.example.cookbookapp.database.SessionManager;
import com.example.cookbookapp.models.Recipe;

import java.util.Locale;

public class RecipeDetailActivity extends AppCompatActivity {

    TextView tvTitle, tvCategory, tvPrepTime, tvIngredients, tvSteps, tvOwner, tvDescription, tvCookingTime;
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

        // Header Views
        ivRecipeImage     = findViewById(R.id.ivRecipeImage);
        btnBack           = findViewById(R.id.btnBack);
        btnFavoriteHero   = findViewById(R.id.btnFavoriteHero);

        // Info Views
        tvTitle           = findViewById(R.id.tvTitle);
        tvCategory        = findViewById(R.id.tvCategory);
        tvPrepTime        = findViewById(R.id.tvPrepTime);
        tvCookingTime     = findViewById(R.id.tvCookingTime);

        // Owner & Rating
        tvOwner           = findViewById(R.id.tvOwner);
        ratingBar         = findViewById(R.id.ratingBar);

        // Content
        tvDescription     = findViewById(R.id.tvDescription);
        tvIngredients     = findViewById(R.id.tvIngredients);
        tvSteps           = findViewById(R.id.tvSteps);

        // Bottom Bar
        btnFavorite       = findViewById(R.id.btnFavorite);
        btnEdit           = findViewById(R.id.btnEdit);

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
                    Toast.makeText(this, "Note enregistrée", Toast.LENGTH_SHORT).show();
                }
            });
        }

        View.OnClickListener favoriteToggleListener = v -> {
            int newVal = recipe.isFavorite() == 1 ? 0 : 1;
            recipe.setFavorite(newVal);
            db.updateFavorite(recipe.getId(), newVal);
            updateFavoriteBtn();
            Toast.makeText(this, newVal == 1 ? "Ajouté aux favoris" : "Retiré des favoris",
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
        
        String timeStr = recipe.getPrepTime() + " min";
        if (tvPrepTime != null) tvPrepTime.setText(timeStr);
        if (tvCookingTime != null) tvCookingTime.setText(timeStr);

        if (tvIngredients != null) tvIngredients.setText(recipe.getIngredients());
        if (tvSteps != null) tvSteps.setText(recipe.getSteps());
        if (tvOwner != null) tvOwner.setText(recipe.getOwnerUsername());
        
        if (tvDescription != null) {
            String cat = (recipe.getCategory() != null) ? recipe.getCategory().toLowerCase(Locale.getDefault()) : "recipe";
            tvDescription.setText("Savourez cette délicieuse recette de " + cat + " préparée avec des ingrédients frais et passion.");
        }
        
        if (ratingBar != null) ratingBar.setRating(recipe.getRating());
        
        updateFavoriteBtn();

        if (ivRecipeImage != null) {
            if (recipe.getImageUri() != null && !recipe.getImageUri().isEmpty()) {
                try {
                    ivRecipeImage.setImageURI(Uri.parse(recipe.getImageUri()));
                } catch (Exception e) {
                    ivRecipeImage.setImageResource(R.drawable.cloche);
                }
            } else {
                ivRecipeImage.setImageResource(R.drawable.cloche);
            }
        }
    }

    private void updateFavoriteBtn() {
        boolean isFav = (recipe.isFavorite() == 1);
        if (btnFavorite != null) {
            btnFavorite.setActivated(isFav);
        }
        if (btnFavoriteHero != null) {
            btnFavoriteHero.setActivated(isFav);
        }
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
}
