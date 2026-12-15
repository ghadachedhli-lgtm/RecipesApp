package com.example.cookbookapp.activities;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;

import androidx.appcompat.app.AppCompatActivity;

import com.example.cookbookapp.R;
import com.example.cookbookapp.database.SessionManager;

public class SplashActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_splash);

        SessionManager session = new SessionManager(this);
        Button btnGetStarted = findViewById(R.id.btnGetStarted);
        if (session.isLoggedIn()) {
            btnGetStarted.setText("Continue to Kitchen");
        }

        btnGetStarted.setOnClickListener(v -> {
            Class<?> next = session.isLoggedIn() ? MainActivity.class : LoginActivity.class;
            startActivity(new Intent(SplashActivity.this, next));
            overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
            finish();
        });
    }
}
