package com.example.campuseventapp.activities;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import androidx.appcompat.app.AppCompatActivity;
import com.example.campuseventapp.R;
import com.google.firebase.auth.FirebaseAuth;

public class SplashActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_splash);

        // Hide action bar
        if (getSupportActionBar() != null) {
            getSupportActionBar().hide();
        }

        // Wait 2 seconds then go to correct screen
        new Handler().postDelayed(() -> {
            if (FirebaseAuth.getInstance().getCurrentUser() != null) {
                // Already logged in → go to MainActivity
                startActivity(new Intent(this, MainActivity.class));
            } else {
                // Not logged in → go to LoginActivity
                startActivity(new Intent(this, LoginActivity.class));
            }
            finish();
        }, 2000);
    }
}