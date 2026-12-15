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
import com.example.cookbookapp.database.DatabaseHelper;
import com.example.cookbookapp.database.SessionManager;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

public class AddRecipeActivity extends AppCompatActivity {

    ScrollView scrollForm;
    TextInputLayout tilTitle, tilPrepTime, tilIngredients, tilSteps;
    TextInputEditText etTitle, etIngredients, etSteps, etPrepTime;
    Spinner spinnerCategory;
    ImageView imgPreview;
    ImageButton btnBack;
    Button btnChooseImage, btnSave;
    DatabaseHelper db;
    SessionManager session;
    String selectedImageUri = "";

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

        db      = new DatabaseHelper(this);
        session = new SessionManager(this);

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
        btnBack         = findViewById(R.id.btnBack);

        TextView tvFormTitle = findViewById(R.id.tvFormTitle);
        tvFormTitle.setText(R.string.add_recipe_title);

        FormHelper.clearErrorOnType(tilTitle, etTitle);
        FormHelper.clearErrorOnType(tilPrepTime, etPrepTime);
        FormHelper.clearErrorOnType(tilIngredients, etIngredients);
        FormHelper.clearErrorOnType(tilSteps, etSteps);

        String[] cats = {"Main course", "Breakfast", "Dessert", "Tunisian", "Healthy", "Asian"};
        spinnerCategory.setAdapter(new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_dropdown_item, cats));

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
            tilTitle.setError("Please enter a dish name so others can find your recipe");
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
            tilIngredients.setError("Add at least one ingredient for your dish");
            focusAndScroll(etIngredients);
            return;
        }
        if (TextUtils.isEmpty(steps)) {
            tilSteps.setError("Add preparation steps so others know how to cook it");
            focusAndScroll(etSteps);
            return;
        }

        btnSave.setEnabled(false);
        btnSave.setText("Saving to Cookbook…");

        final int finalPrepTime = prepTime;
        new Thread(() -> {
            boolean ok = db.insertRecipe(title, category, ingredients, steps,
                    finalPrepTime, selectedImageUri, session.getUsername());

            runOnUiThread(() -> {
                btnSave.setEnabled(true);
                btnSave.setText(R.string.save_recipe);

                if (ok) {
                    Toast.makeText(this, "Recipe added to the cookbook!", Toast.LENGTH_SHORT).show();
                    setResult(RESULT_OK);
                    finish();
                } else {
                    Toast.makeText(this, "Could not save recipe — please try again", Toast.LENGTH_SHORT).show();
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
