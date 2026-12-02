package com.example.cookbookapp.activities;

import android.content.Intent;
import android.os.Bundle;
import android.text.InputType;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.SwitchCompat;

import com.example.cookbookapp.R;
import com.example.cookbookapp.database.DatabaseHelper;
import com.example.cookbookapp.database.SessionManager;

public class ProfileActivity extends AppCompatActivity {

    private static final int REQUEST_ADD_RECIPE = 100;

    // Views
    private TextView tvUsername, tvEmail, tvRecipeCount, tvFavCount;
    private Button btnLogout, btnEditProfile;
    private LinearLayout rowMyRecipes, rowFavorites, rowAddRecipe, rowChangePassword;
    private SwitchCompat switchNotifications;

    // Helpers
    private SessionManager session;
    private DatabaseHelper db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile);

        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle("Mon Profil");
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        session = new SessionManager(this);
        db      = new DatabaseHelper(this);

        initViews();
        loadUserData();
        setupClickListeners();
    }

    private void initViews() {
        tvUsername         = findViewById(R.id.tvUsername);
        tvEmail            = findViewById(R.id.tvEmail);
        tvRecipeCount      = findViewById(R.id.tvRecipeCount);
        tvFavCount         = findViewById(R.id.tvFavCount);
        btnLogout          = findViewById(R.id.btnLogout);
        btnEditProfile     = findViewById(R.id.btnEditProfile);
        rowMyRecipes       = findViewById(R.id.rowMyRecipes);
        rowFavorites       = findViewById(R.id.rowFavorites);
        rowAddRecipe       = findViewById(R.id.rowAddRecipe);
        rowChangePassword  = findViewById(R.id.rowChangePassword);
        switchNotifications = findViewById(R.id.switchNotifications);
    }

    private void loadUserData() {
        String username = session.getUsername();
        tvUsername.setText(username);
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

        // Now opens the dedicated MyRecipesActivity
        rowMyRecipes.setOnClickListener(v -> {
            startActivity(new Intent(this, MyRecipesActivity.class));
        });

        // Consistent with ActivityFavorites
        rowFavorites.setOnClickListener(v -> {
            startActivity(new Intent(this, ActivityFavorites.class));
        });

        rowAddRecipe.setOnClickListener(v -> {
            Intent intent = new Intent(this, AddRecipeActivity.class);
            startActivityForResult(intent, REQUEST_ADD_RECIPE);
        });

        rowChangePassword.setOnClickListener(v -> showChangePasswordDialog());

        switchNotifications.setOnCheckedChangeListener((btn, isChecked) -> {
            session.setNotificationsEnabled(isChecked);
            String msg = isChecked ? "Notifications activées" : "Notifications désactivées";
            Toast.makeText(this, msg, Toast.LENGTH_SHORT).show();
        });

        btnLogout.setOnClickListener(v ->
                new AlertDialog.Builder(this)
                        .setTitle("Déconnexion")
                        .setMessage("Voulez-vous vraiment vous déconnecter ?")
                        .setPositiveButton("Oui", (d, w) -> {
                            session.logout();
                            Intent intent = new Intent(this, LoginActivity.class);
                            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK
                                    | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                            startActivity(intent);
                        })
                        .setNegativeButton("Non", null)
                        .show()
        );
    }

    private void showEditProfileDialog() {
        int dp16 = (int) (16 * getResources().getDisplayMetrics().density);
        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(dp16 * 2, dp16, dp16 * 2, dp16);

        EditText etUsername = new EditText(this);
        etUsername.setHint("Nom d'utilisateur");
        etUsername.setText(session.getUsername());
        etUsername.setInputType(InputType.TYPE_CLASS_TEXT);
        layout.addView(etUsername);

        EditText etEmail = new EditText(this);
        etEmail.setHint("Email");
        etEmail.setText(session.getEmail());
        etEmail.setInputType(InputType.TYPE_TEXT_VARIATION_EMAIL_ADDRESS);
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        params.topMargin = dp16;
        etEmail.setLayoutParams(params);
        layout.addView(etEmail);

        new AlertDialog.Builder(this)
                .setTitle("Modifier le profil")
                .setView(layout)
                .setPositiveButton("Enregistrer", (dialog, which) -> {
                    String newUsername = etUsername.getText().toString().trim();
                    String newEmail    = etEmail.getText().toString().trim();

                    if (newUsername.isEmpty() || newEmail.isEmpty()) {
                        Toast.makeText(this, "Veuillez remplir tous les champs", Toast.LENGTH_SHORT).show();
                        return;
                    }

                    String oldUsername = session.getUsername();
                    boolean success = db.updateUser(oldUsername, newUsername, newEmail);

                    if (success) {
                        session.createSession(newUsername, newEmail);
                        tvUsername.setText(newUsername);
                        tvEmail.setText(newEmail);
                        Toast.makeText(this, "Profil mis à jour ✓", Toast.LENGTH_SHORT).show();
                    } else {
                        Toast.makeText(this, "Nom d'utilisateur ou email déjà utilisé", Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton("Annuler", null)
                .show();
    }

    private void showChangePasswordDialog() {
        int dp16 = (int) (16 * getResources().getDisplayMetrics().density);
        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(dp16 * 2, dp16, dp16 * 2, dp16);

        EditText etCurrent = new EditText(this);
        etCurrent.setHint("Mot de passe actuel");
        etCurrent.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD);
        layout.addView(etCurrent);

        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        params.topMargin = dp16;

        EditText etNew = new EditText(this);
        etNew.setHint("Nouveau mot de passe");
        etNew.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD);
        etNew.setLayoutParams(params);
        layout.addView(etNew);

        EditText etConfirm = new EditText(this);
        etConfirm.setHint("Confirmer le mot de passe");
        etConfirm.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD);
        etConfirm.setLayoutParams(params);
        layout.addView(etConfirm);

        new AlertDialog.Builder(this)
                .setTitle("Changer le mot de passe")
                .setView(layout)
                .setPositiveButton("Enregistrer", (dialog, which) -> {
                    String currentPwd = etCurrent.getText().toString();
                    String newPwd     = etNew.getText().toString();
                    String confirmPwd = etConfirm.getText().toString();

                    if (currentPwd.isEmpty() || newPwd.isEmpty() || confirmPwd.isEmpty()) {
                        Toast.makeText(this, "Veuillez remplir tous les champs", Toast.LENGTH_SHORT).show();
                    } else if (!newPwd.equals(confirmPwd)) {
                        Toast.makeText(this, "Les mots de passe ne correspondent pas", Toast.LENGTH_SHORT).show();
                    } else if (newPwd.length() < 6) {
                        Toast.makeText(this, "Le mot de passe doit contenir au moins 6 caractères", Toast.LENGTH_SHORT).show();
                    } else {
                        String username = session.getUsername();
                        boolean success = db.changePassword(username, currentPwd, newPwd);
                        if (success) {
                            Toast.makeText(this, "Mot de passe modifié ✓", Toast.LENGTH_SHORT).show();
                        } else {
                            Toast.makeText(this, "Mot de passe actuel incorrect", Toast.LENGTH_SHORT).show();
                        }
                    }
                })
                .setNegativeButton("Annuler", null)
                .show();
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
        refreshStats();
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
}