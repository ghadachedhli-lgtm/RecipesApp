package com.example.cookbookapp.activities;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.ScrollView;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;

import com.example.cookbookapp.R;
import com.example.cookbookapp.adapters.RecipeImageLoader;
import com.example.cookbookapp.database.DatabaseHelper;
import com.example.cookbookapp.models.Recipe;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

import java.util.Arrays;

public class EditRecipeActivity extends AppCompatActivity {

    ScrollView scrollForm;
    TextInputLayout tilTitle, tilPrepTime, tilIngredients, tilSteps;
    TextInputEditText etTitle, etIngredients, etSteps, etPrepTime;
    Spinner spinnerCategory;
    ImageView imgPreview;
    Button btnChooseImage, btnSave;
    DatabaseHelper db;
    Recipe recipe;
    String selectedImageUri;

    private final ActivityResultLauncher<String[]> pickImage =
            registerForActivityResult(new ActivityResultContracts.OpenDocument(), uri -> {
                if (uri != null) {
                    try {
                        getContentResolver().takePersistableUriPermission(
                                uri, Intent.FLAG_GRANT_READ_URI_PERMISSION);
                    } catch (Exception ignored) {}
                    selectedImageUri = uri.toString();
                    imgPreview.setImageURI(uri);
                    btnChooseImage.setText(R.string.change_image);
                }
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_recipe);

        db = new DatabaseHelper(this);

        scrollForm      = findViewById(R.id.scrollForm);
        tilTitle        = findViewById(R.id.tilTitle);
        tilPrepTime     = findViewById(R.id.tilPrepTime);
        tilIngredients  = findViewById(R.id.tilIngredients);
        tilSteps        = findViewById(R.id.tilSteps);
        etTitle         = findViewById(R.id.etTitle);
        etIngredients   = findViewById(R.id.etIngredients);
        etSteps         = findViewById(R.id.etSteps);
        etPrepTime      = findViewById(R.id.etPrepTime);
        spinnerCategory = findViewById(R.id.spinnerCategory);
        imgPreview      = findViewById(R.id.imgPreview);
        btnChooseImage  = findViewById(R.id.btnChooseImage);
        btnSave         = findViewById(R.id.btnSave);
        ImageButton btnBack = findViewById(R.id.btnBack);
        TextView tvFormTitle = findViewById(R.id.tvFormTitle);

        tvFormTitle.setText(R.string.edit_recipe_title);
        btnSave.setText(R.string.update_recipe);
        btnChooseImage.setText(R.string.change_image);

        FormHelper.clearErrorOnType(tilTitle, etTitle);
        FormHelper.clearErrorOnType(tilPrepTime, etPrepTime);
        FormHelper.clearErrorOnType(tilIngredients, etIngredients);
        FormHelper.clearErrorOnType(tilSteps, etSteps);

        String[] cats = {"Main course", "Breakfast", "Dessert", "Tunisian", "Healthy", "Asian"};
        spinnerCategory.setAdapter(new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_dropdown_item, cats));

        int id = getIntent().getIntExtra("recipe_id", -1);
        if (id == -1) { finish(); return; }

        recipe = db.getRecipeById(id);
        if (recipe == null) { finish(); return; }

        selectedImageUri = recipe.getImageUri();

        etTitle.setText(recipe.getTitle());
        etIngredients.setText(recipe.getIngredients());
        etSteps.setText(recipe.getSteps());
        etPrepTime.setText(String.valueOf(recipe.getPrepTime()));

        int catIndex = Arrays.asList(cats).indexOf(recipe.getCategory());
        if (catIndex >= 0) spinnerCategory.setSelection(catIndex);

        RecipeImageLoader.load(imgPreview, selectedImageUri);

        btnChooseImage.setOnClickListener(v -> pickImage.launch(new String[]{"image/*"}));
        btnSave.setOnClickListener(v -> save());
        btnBack.setOnClickListener(v -> finish());
    }

    private void save() {
        String title       = getTrimmed(etTitle);
        String ingredients = getTrimmed(etIngredients);
        String steps       = getTrimmed(etSteps);
        String prepStr     = getTrimmed(etPrepTime);
        String category    = spinnerCategory.getSelectedItem().toString();

        if (TextUtils.isEmpty(title)) {
            tilTitle.setError("Please enter a dish name");
            focusAndScroll(etTitle);
            return;
        }

        int prepTime = 0;
        if (!TextUtils.isEmpty(prepStr)) {
            try {
                prepTime = Integer.parseInt(prepStr);
                if (prepTime <= 0 || prepTime > 1440) {
                    tilPrepTime.setError("Enter a preparation time between 1 and 1440 minutes");
                    focusAndScroll(etPrepTime);
                    return;
                }
            } catch (NumberFormatException e) {
                tilPrepTime.setError("Enter numbers only (e.g. 25)");
                focusAndScroll(etPrepTime);
                return;
            }
        }

        if (TextUtils.isEmpty(ingredients)) {
            tilIngredients.setError("Add at least one ingredient");
            focusAndScroll(etIngredients);
            return;
        }
        if (TextUtils.isEmpty(steps)) {
            tilSteps.setError("Add preparation steps");
            focusAndScroll(etSteps);
            return;
        }

        btnSave.setEnabled(false);
        btnSave.setText("Saving Changes…");

        final int finalPrepTime = prepTime;
        new Thread(() -> {
            boolean ok = db.updateRecipe(recipe.getId(), title, category, ingredients,
                    steps, finalPrepTime, selectedImageUri);

            runOnUiThread(() -> {
                btnSave.setEnabled(true);
                btnSave.setText(R.string.update_recipe);
                if (ok) {
                    Toast.makeText(this, "Recipe updated!", Toast.LENGTH_SHORT).show();
                    finish();
                } else {
                    Toast.makeText(this, "Could not update recipe — please try again", Toast.LENGTH_SHORT).show();
                }
            });
        }).start();
    }

    private void focusAndScroll(TextInputEditText target) {
        target.requestFocus();
        scrollForm.post(() -> scrollForm.smoothScrollTo(0, Math.max(0, target.getTop() - 120)));
    }

    private String getTrimmed(TextInputEditText field) {
        return field.getText() != null ? field.getText().toString().trim() : "";
    }
}
