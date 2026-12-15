package com.example.cookbookapp.activities;

import android.content.Intent;
import android.content.res.ColorStateList;
import android.os.Bundle;
import android.text.InputType;
import android.util.Patterns;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.SwitchCompat;
import androidx.appcompat.widget.Toolbar;
import androidx.core.content.ContextCompat;

import com.example.cookbookapp.R;
import com.example.cookbookapp.database.DatabaseHelper;
import com.example.cookbookapp.database.SessionManager;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

public class ProfileActivity extends AppCompatActivity {

    private static final int REQUEST_ADD_RECIPE = 100;

    private TextView tvUsername, tvEmail, tvRecipeCount, tvFavCount;
    private Button btnLogout, btnEditProfile;
    private LinearLayout cardStatRecipes, cardStatFavorites;
    private LinearLayout rowMyRecipes, rowFavorites, rowAddRecipe, rowChangePassword;
    private SwitchCompat switchNotifications;
    private BottomNavigationView bottomNav;

    private SessionManager session;
    private DatabaseHelper db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        toolbar.setNavigationOnClickListener(v -> finish());

        session = new SessionManager(this);
        db      = new DatabaseHelper(this);

        initViews();
        loadUserData();
        setupClickListeners();
        BistroNav.setup(this, bottomNav, R.id.nav_mine);
    }

    private void initViews() {
        tvUsername          = findViewById(R.id.tvUsername);
        tvEmail             = findViewById(R.id.tvEmail);
        tvRecipeCount       = findViewById(R.id.tvRecipeCount);
        tvFavCount          = findViewById(R.id.tvFavCount);
        btnLogout           = findViewById(R.id.btnLogout);
        btnEditProfile      = findViewById(R.id.btnEditProfile);
        cardStatRecipes     = findViewById(R.id.cardStatRecipes);
        cardStatFavorites   = findViewById(R.id.cardStatFavorites);
        rowMyRecipes        = findViewById(R.id.rowMyRecipes);
        rowFavorites        = findViewById(R.id.rowFavorites);
        rowAddRecipe        = findViewById(R.id.rowAddRecipe);
        rowChangePassword   = findViewById(R.id.rowChangePassword);
        switchNotifications = findViewById(R.id.switchNotifications);
        bottomNav           = findViewById(R.id.bottomNav);
    }

    private void loadUserData() {
        tvUsername.setText(session.getUsername());
        tvEmail.setText(session.getEmail());
        refreshStats();
        switchNotifications.setChecked(session.getNotificationsEnabled());
    }

    private void refreshStats() {
        String username = session.getUsername();
        tvRecipeCount.setText(String.valueOf(db.getMyRecipes(username).size()));
        tvFavCount.setText(String.valueOf(db.getFavoriteRecipes().size()));
    }

    private void setupClickListeners() {
        btnEditProfile.setOnClickListener(v -> showEditProfileDialog());

        cardStatRecipes.setOnClickListener(v ->
                startActivity(new Intent(this, MyRecipesActivity.class)));
        rowMyRecipes.setOnClickListener(v ->
                startActivity(new Intent(this, MyRecipesActivity.class)));

        cardStatFavorites.setOnClickListener(v ->
                startActivity(new Intent(this, ActivityFavorites.class)));
        rowFavorites.setOnClickListener(v ->
                startActivity(new Intent(this, ActivityFavorites.class)));

        rowAddRecipe.setOnClickListener(v -> {
            Intent intent = new Intent(this, AddRecipeActivity.class);
            startActivityForResult(intent, REQUEST_ADD_RECIPE);
        });

        rowChangePassword.setOnClickListener(v -> showChangePasswordDialog());

        switchNotifications.setOnCheckedChangeListener((btn, isChecked) -> {
            session.setNotificationsEnabled(isChecked);
            String msg = isChecked ? "Kitchen reminders enabled" : "Kitchen reminders muted";
            Toast.makeText(this, msg, Toast.LENGTH_SHORT).show();
        });

        btnLogout.setOnClickListener(v ->
                new AlertDialog.Builder(this)
                        .setTitle("Sign Out")
                        .setMessage("Step out of the kitchen for now?")
                        .setPositiveButton("Sign Out", (d, w) -> {
                            session.logout();
                            Intent intent = new Intent(this, LoginActivity.class);
                            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK
                                    | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                            startActivity(intent);
                        })
                        .setNegativeButton("Stay", null)
                        .show()
        );
    }

    private void showEditProfileDialog() {
        int dp16 = (int) (16 * getResources().getDisplayMetrics().density);
        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(dp16 + 8, dp16, dp16 + 8, 4);

        TextInputLayout tilUsername = createDialogField("Username", InputType.TYPE_CLASS_TEXT, session.getUsername());
        TextInputEditText etUsername = (TextInputEditText) tilUsername.getEditText();
        layout.addView(tilUsername);

        TextInputLayout tilEmail = createDialogField("Email", InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_EMAIL_ADDRESS, session.getEmail());
        TextInputEditText etEmail = (TextInputEditText) tilEmail.getEditText();
        layout.addView(tilEmail);

        FormHelper.clearErrorOnType(tilUsername, etUsername);
        FormHelper.clearErrorOnType(tilEmail, etEmail);

        AlertDialog dialog = new AlertDialog.Builder(this)
                .setTitle("Edit Chef Profile")
                .setView(layout)
                .setPositiveButton("Save", null)
                .setNegativeButton("Cancel", null)
                .create();

        dialog.setOnShowListener(d -> dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v -> {
            String newUsername = etUsername != null && etUsername.getText() != null
                    ? etUsername.getText().toString().trim() : "";
            String newEmail = etEmail != null && etEmail.getText() != null
                    ? etEmail.getText().toString().trim() : "";

            if (newUsername.length() < 3) {
                tilUsername.setError("Username must be at least 3 characters");
                etUsername.requestFocus();
                return;
            }
            if (newEmail.isEmpty() || !Patterns.EMAIL_ADDRESS.matcher(newEmail).matches()) {
                tilEmail.setError("Enter a valid email address");
                etEmail.requestFocus();
                return;
            }

            String oldUsername = session.getUsername();
            if (db.updateUser(oldUsername, newUsername, newEmail)) {
                session.createSession(newUsername, newEmail);
                tvUsername.setText(newUsername);
                tvEmail.setText(newEmail);
                Toast.makeText(this, "Profile updated!", Toast.LENGTH_SHORT).show();
                dialog.dismiss();
            } else {
                tilUsername.setError("Username or email is already used by another chef");
                etUsername.requestFocus();
            }
        }));
        dialog.show();
    }

    private void showChangePasswordDialog() {
        int dp16 = (int) (16 * getResources().getDisplayMetrics().density);
        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(dp16 + 8, dp16, dp16 + 8, 4);

        int pwdType = InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD;
        TextInputLayout tilCurrent = createDialogField("Current password", pwdType, "");
        TextInputLayout tilNew = createDialogField("New password (min 6 chars)", pwdType, "");
        TextInputLayout tilConfirm = createDialogField("Confirm new password", pwdType, "");

        TextInputEditText etCurrent = (TextInputEditText) tilCurrent.getEditText();
        TextInputEditText etNew = (TextInputEditText) tilNew.getEditText();
        TextInputEditText etConfirm = (TextInputEditText) tilConfirm.getEditText();

        layout.addView(tilCurrent);
        layout.addView(tilNew);
        layout.addView(tilConfirm);

        FormHelper.clearErrorOnType(tilCurrent, etCurrent);
        FormHelper.clearErrorOnType(tilNew, etNew);
        FormHelper.clearErrorOnType(tilConfirm, etConfirm);

        AlertDialog dialog = new AlertDialog.Builder(this)
                .setTitle("Change Password")
                .setView(layout)
                .setPositiveButton("Update", null)
                .setNegativeButton("Cancel", null)
                .create();

        dialog.setOnShowListener(d -> dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v -> {
            String currentPwd = etCurrent != null && etCurrent.getText() != null ? etCurrent.getText().toString() : "";
            String newPwd     = etNew != null && etNew.getText() != null ? etNew.getText().toString() : "";
            String confirmPwd = etConfirm != null && etConfirm.getText() != null ? etConfirm.getText().toString() : "";

            if (currentPwd.isEmpty()) {
                tilCurrent.setError("Enter your current password");
                etCurrent.requestFocus();
                return;
            }
            if (newPwd.length() < 6) {
                tilNew.setError("New password must be at least 6 characters");
                etNew.requestFocus();
                return;
            }
            if (!newPwd.equals(confirmPwd)) {
                tilConfirm.setError("Passwords do not match");
                etConfirm.requestFocus();
                return;
            }

            if (db.changePassword(session.getUsername(), currentPwd, newPwd)) {
                Toast.makeText(this, "Password updated!", Toast.LENGTH_SHORT).show();
                dialog.dismiss();
            } else {
                tilCurrent.setError("Current password is incorrect");
                etCurrent.requestFocus();
            }
        }));
        dialog.show();
    }

    private TextInputLayout createDialogField(String hint, int inputType, String initialText) {
        TextInputLayout til = new TextInputLayout(this, null,
                com.google.android.material.R.style.Widget_MaterialComponents_TextInputLayout_OutlinedBox);
        til.setHint(hint);
        til.setErrorEnabled(true);
        til.setDefaultHintTextColor(ColorStateList.valueOf(ContextCompat.getColor(this, R.color.colorTextSecondary)));
        til.setHintTextColor(ColorStateList.valueOf(ContextCompat.getColor(this, R.color.colorDanger)));
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        params.bottomMargin = (int) (8 * getResources().getDisplayMetrics().density);
        til.setLayoutParams(params);

        TextInputEditText et = new TextInputEditText(til.getContext());
        et.setInputType(inputType);
        et.setText(initialText);
        et.setTextColor(ContextCompat.getColor(this, R.color.colorText));
        et.setHintTextColor(ContextCompat.getColor(this, R.color.colorTextSecondary));
        til.addView(et);
        return til;
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == REQUEST_ADD_RECIPE && resultCode == RESULT_OK) {
            refreshStats();
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        BistroNav.setup(this, bottomNav, R.id.nav_mine);
        refreshStats();
    }
}
