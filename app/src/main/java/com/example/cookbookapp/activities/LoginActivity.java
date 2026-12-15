package com.example.cookbookapp.activities;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.Button;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.example.cookbookapp.R;
import com.example.cookbookapp.database.DatabaseHelper;
import com.example.cookbookapp.database.SessionManager;
import com.example.cookbookapp.models.User;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

public class LoginActivity extends AppCompatActivity {

    TextInputLayout tilUsernameOrEmail, tilPassword;
    TextInputEditText etUsernameOrEmail, etPassword;
    Button btnLogin;
    TextView tvGoRegister;
    DatabaseHelper db;
    SessionManager session;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        session = new SessionManager(this);
        if (session.isLoggedIn()) {
            goToMain();
            return;
        }

        setContentView(R.layout.activity_login);

        db = new DatabaseHelper(this);
        tilUsernameOrEmail = findViewById(R.id.tilUsernameOrEmail);
        tilPassword = findViewById(R.id.tilPassword);
        etUsernameOrEmail = findViewById(R.id.etUsernameOrEmail);
        etPassword = findViewById(R.id.etPassword);
        btnLogin = findViewById(R.id.btnLogin);
        tvGoRegister = findViewById(R.id.tvGoRegister);

        FormHelper.clearErrorOnType(tilUsernameOrEmail, etUsernameOrEmail);
        FormHelper.clearErrorOnType(tilPassword, etPassword);

        btnLogin.setOnClickListener(v -> attemptLogin());
        tvGoRegister.setOnClickListener(v ->
                startActivity(new Intent(this, RegisterActivity.class)));
    }

    private void attemptLogin() {
        String input = etUsernameOrEmail.getText() != null
                ? etUsernameOrEmail.getText().toString().trim() : "";
        String password = etPassword.getText() != null
                ? etPassword.getText().toString().trim() : "";

        boolean valid = true;
        if (TextUtils.isEmpty(input)) {
            tilUsernameOrEmail.setError("Enter your username or email to continue");
            etUsernameOrEmail.requestFocus();
            valid = false;
        }
        if (TextUtils.isEmpty(password)) {
            tilPassword.setError("Enter your password");
            if (valid) etPassword.requestFocus();
            valid = false;
        }
        if (!valid) return;

        User user = db.loginUser(input, password);
        if (user != null) {
            session.createSession(user.getUsername(), user.getEmail());
            goToMain();
        } else if (!db.usernameExists(input) && !db.emailExists(input)) {
            tilUsernameOrEmail.setError("No account matches this username or email. Tap Sign Up below.");
            etUsernameOrEmail.requestFocus();
        } else {
            tilPassword.setError("Incorrect password for this account. Please try again.");
            etPassword.requestFocus();
        }
    }

    private void goToMain() {
        startActivity(new Intent(this, MainActivity.class));
        overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
        finish();
    }
}
