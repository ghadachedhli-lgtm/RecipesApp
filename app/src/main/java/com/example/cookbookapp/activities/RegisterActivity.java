package com.example.cookbookapp.activities;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Patterns;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.cookbookapp.R;
import com.example.cookbookapp.database.DatabaseHelper;
import com.example.cookbookapp.database.SessionManager;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

public class RegisterActivity extends AppCompatActivity {

    TextInputLayout tilUsername, tilEmail, tilPassword, tilConfirmPassword;
    TextInputEditText etUsername, etEmail, etPassword, etConfirmPassword;
    Button btnRegister;
    TextView tvGoLogin;
    DatabaseHelper db;
    SessionManager session;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        db = new DatabaseHelper(this);
        session = new SessionManager(this);

        tilUsername = findViewById(R.id.tilUsername);
        tilEmail = findViewById(R.id.tilEmail);
        tilPassword = findViewById(R.id.tilPassword);
        tilConfirmPassword = findViewById(R.id.tilConfirmPassword);

        etUsername = findViewById(R.id.etUsername);
        etEmail = findViewById(R.id.etEmail);
        etPassword = findViewById(R.id.etPassword);
        etConfirmPassword = findViewById(R.id.etConfirmPassword);
        btnRegister = findViewById(R.id.btnRegister);
        tvGoLogin = findViewById(R.id.tvGoLogin);

        FormHelper.clearErrorOnType(tilUsername, etUsername);
        FormHelper.clearErrorOnType(tilEmail, etEmail);
        FormHelper.clearErrorOnType(tilPassword, etPassword);
        FormHelper.clearErrorOnType(tilConfirmPassword, etConfirmPassword);

        btnRegister.setOnClickListener(v -> attemptRegister());
        tvGoLogin.setOnClickListener(v -> finish());
    }

    private void attemptRegister() {
        String username = getTrimmed(etUsername);
        String email = getTrimmed(etEmail);
        String password = getTrimmed(etPassword);
        String confirm = getTrimmed(etConfirmPassword);

        if (TextUtils.isEmpty(username)) {
            tilUsername.setError("Choose a chef username");
            etUsername.requestFocus();
            return;
        }
        if (username.length() < 3) {
            tilUsername.setError("Username must be at least 3 characters");
            etUsername.requestFocus();
            return;
        }
        if (TextUtils.isEmpty(email) || !Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            tilEmail.setError("Enter a valid email address (e.g. chef@bistro.com)");
            etEmail.requestFocus();
            return;
        }
        if (TextUtils.isEmpty(password) || password.length() < 6) {
            tilPassword.setError("Password must be at least 6 characters");
            etPassword.requestFocus();
            return;
        }
        if (!password.equals(confirm)) {
            tilConfirmPassword.setError("Passwords do not match — please re-enter");
            etConfirmPassword.requestFocus();
            return;
        }
        if (db.usernameExists(username)) {
            tilUsername.setError("That username is already taken — try another");
            etUsername.requestFocus();
            return;
        }
        if (db.emailExists(email)) {
            tilEmail.setError("An account with this email already exists");
            etEmail.requestFocus();
            return;
        }

        boolean success = db.registerUser(username, email, password);
        if (success) {
            session.createSession(username, email);
            Toast.makeText(this, "Welcome to the kitchen, " + username + "!", Toast.LENGTH_SHORT).show();
            Intent intent = new Intent(this, MainActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
        } else {
            Toast.makeText(this, "Could not create account — please try again", Toast.LENGTH_SHORT).show();
        }
    }

    private String getTrimmed(TextInputEditText field) {
        return field.getText() != null ? field.getText().toString().trim() : "";
    }
}
