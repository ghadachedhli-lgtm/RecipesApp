package com.example.cookbookapp.activities;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;

import com.example.cookbookapp.R;
import com.example.cookbookapp.database.DatabaseHelper;
import com.example.cookbookapp.models.Recipe;

import java.util.Arrays;

public class EditRecipeActivity extends AppCompatActivity {

    EditText etTitle, etIngredients, etSteps, etPrepTime;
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
                    } catch (Exception e) { e.printStackTrace(); }
                    selectedImageUri = uri.toString();
                    imgPreview.setImageURI(uri);
                }
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_recipe); // Reuse same layout

        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle("Edit Recipe");
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        db = new DatabaseHelper(this);

        etTitle       = findViewById(R.id.etTitle);
        etIngredients = findViewById(R.id.etIngredients);
        etSteps       = findViewById(R.id.etSteps);
        etPrepTime    = findViewById(R.id.etPrepTime);
        spinnerCategory = findViewById(R.id.spinnerCategory);
        imgPreview    = findViewById(R.id.imgPreview);
        btnChooseImage = findViewById(R.id.btnChooseImage);
        btnSave       = findViewById(R.id.btnSave);
        btnSave.setText("Update");

        String[] cats = {"Main course", "Breakfast", "Dessert", "Tunisian", "Healthy", "Asian"};
        spinnerCategory.setAdapter(new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_dropdown_item, cats));

        int id = getIntent().getIntExtra("recipe_id", -1);
        if (id == -1) { finish(); return; }

        recipe = db.getRecipeById(id);
        if (recipe == null) { finish(); return; }

        selectedImageUri = recipe.getImageUri();

        // Pre-fill fields
        etTitle.setText(recipe.getTitle());
        etIngredients.setText(recipe.getIngredients());
        etSteps.setText(recipe.getSteps());
        etPrepTime.setText(String.valueOf(recipe.getPrepTime()));

        int catIndex = Arrays.asList(cats).indexOf(recipe.getCategory());
        if (catIndex >= 0) spinnerCategory.setSelection(catIndex);

        if (!TextUtils.isEmpty(selectedImageUri)) {
            try { imgPreview.setImageURI(Uri.parse(selectedImageUri)); } catch (Exception ignored) {}
        }

        btnChooseImage.setOnClickListener(v -> pickImage.launch(new String[]{"image/*"}));
        btnSave.setOnClickListener(v -> save());
        ImageButton btnBack = findViewById(R.id.btnBack);
        if (btnBack != null) {
            btnBack.setOnClickListener(v -> finish());
        }
    }

    private void save() {
        String title = etTitle.getText().toString().trim();
        String ingredients = etIngredients.getText().toString().trim();
        String steps = etSteps.getText().toString().trim();
        String prepStr = etPrepTime.getText().toString().trim();
        String category = spinnerCategory.getSelectedItem().toString();

        if (TextUtils.isEmpty(title)) { etTitle.setError("Required"); return; }
        if (TextUtils.isEmpty(ingredients)) { etIngredients.setError("Required"); return; }
        if (TextUtils.isEmpty(steps)) { etSteps.setError("Required"); return; }

        int prepTime = 0;
        if (!TextUtils.isEmpty(prepStr)) {
            try { prepTime = Integer.parseInt(prepStr); } catch (NumberFormatException ignored) {}
        }

        boolean ok = db.updateRecipe(recipe.getId(), title, category, ingredients,
                steps, prepTime, selectedImageUri);

        if (ok) {
            Toast.makeText(this, "Recipe updated!", Toast.LENGTH_SHORT).show();
            finish();
        } else {
            Toast.makeText(this, "Error", Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    public boolean onSupportNavigateUp() { finish(); return true; }
}
