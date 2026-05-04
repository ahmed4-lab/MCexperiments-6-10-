package com.instabusiness.app.activities;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;

import androidx.appcompat.app.AppCompatActivity;

import com.instabusiness.app.R;
import com.instabusiness.app.utils.AppPrefs;

public class SplashActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_splash);

        // After 1.8s decide where to go
        new Handler(Looper.getMainLooper()).postDelayed(() -> {
            Intent intent;
            if (AppPrefs.isOnboarded(this)) {
                intent = new Intent(this, MainActivity.class);
            } else {
                intent = new Intent(this, OnboardingActivity.class);
            }
            startActivity(intent);
            finish();
            overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
        }, 1800);
    }
}
