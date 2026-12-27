package com.example.caftanelegance;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;

import androidx.appcompat.app.AppCompatActivity;

/** Écran de démarrage. */
public class SplashActivity extends AppCompatActivity {
    private final Handler attente = new Handler(Looper.getMainLooper());
    private final Runnable suite = () -> {
        startActivity(new Intent(this, MainActivity.class));
        finish();
    };

    @Override
    protected void onCreate(Bundle etat) {
        super.onCreate(etat);
        setContentView(R.layout.activity_splash);
    }

    @Override
    protected void onResume() {
        super.onResume();
        attente.postDelayed(suite, 1200);
    }

    @Override
    protected void onPause() {
        attente.removeCallbacks(suite);
        super.onPause();
    }
}
