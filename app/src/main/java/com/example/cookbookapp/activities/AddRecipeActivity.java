package com.example.cookbookapp.activities;

import android.content.Intent;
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
import com.example.cookbookapp.database.SessionManager;

public class AddRecipeActivity extends AppCompatActivity {

    EditText etTitle, etIngredients, etSteps, etPrepTime;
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
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                    selectedImageUri = uri.toString();
                    imgPreview.setImageURI(uri);
                }
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_recipe);

        if (getSupportActionBar() != null) {
            getSupportActionBar().hide();
        }

        db      = new DatabaseHelper(this);
        session = new SessionManager(this);

        etTitle         = findViewById(R.id.etTitle);
        etIngredients   = findViewById(R.id.etIngredients);
        etSteps         = findViewById(R.id.etSteps);
        etPrepTime      = findViewById(R.id.etPrepTime);
        spinnerCategory = findViewById(R.id.spinnerCategory);
        imgPreview      = findViewById(R.id.imgPreview);
        btnChooseImage  = findViewById(R.id.btnChooseImage);
        btnSave         = findViewById(R.id.btnSave);
        btnBack         = findViewById(R.id.btnBack);

        // Category spinner
        String[] cats = {"Main course", "Breakfast", "Dessert", "Tunisian", "Healthy", "Asian"};
        spinnerCategory.setAdapter(new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_dropdown_item, cats));

        // Choose image
        btnChooseImage.setOnClickListener(v ->
                pickImage.launch(new String[]{"image/*"}));

        // Save
        btnSave.setOnClickListener(v -> save());

        // Back
        btnBack.setOnClickListener(v -> finish());
    }

    // ─────────────────────────────────────────────────────────────
    //  Save recipe — DB write on background thread to avoid ANR
    // ─────────────────────────────────────────────────────────────

    private void save() {
        String title       = etTitle.getText().toString().trim();
        String ingredients = etIngredients.getText().toString().trim();
        String steps       = etSteps.getText().toString().trim();
        String prepStr     = etPrepTime.getText().toString().trim();
        String category    = spinnerCategory.getSelectedItem().toString();

        // Validate on UI thread (fast — no ANR risk)
        if (TextUtils.isEmpty(title))       { etTitle.setError("Required");       return; }
        if (TextUtils.isEmpty(ingredients)) { etIngredients.setError("Required"); return; }
        if (TextUtils.isEmpty(steps))       { etSteps.setError("Required");       return; }

        int prepTime = 0;
        if (!TextUtils.isEmpty(prepStr)) {
            try { prepTime = Integer.parseInt(prepStr); } catch (NumberFormatException ignored) {}
        }

        // Disable button to prevent double-tap
        btnSave.setEnabled(false);
        btnSave.setText("Saving...");

        final int finalPrepTime = prepTime;

        // ✅ DB insert on background thread — no ANR
        new Thread(() -> {
            boolean ok = db.insertRecipe(title, category, ingredients, steps,
                    finalPrepTime, selectedImageUri, session.getUsername());

            // Back to UI thread to show result
            runOnUiThread(() -> {
                btnSave.setEnabled(true);
                btnSave.setText("Save");

                if (ok) {
                    Toast.makeText(this, "Recipe added! ✓", Toast.LENGTH_SHORT).show();
                    setResult(RESULT_OK);   // notify ProfileActivity to refresh count
                    finish();
                } else {
                    Toast.makeText(this, "Error saving recipe", Toast.LENGTH_SHORT).show();
                }
            });
        }).start();
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
}