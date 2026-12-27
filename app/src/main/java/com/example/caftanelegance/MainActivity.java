package com.example.caftanelegance;

import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;

import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.caftanelegance.admin.DashboardActivity;
import com.example.caftanelegance.cliente.CatalogueActivity;
import com.example.caftanelegance.cliente.InscriptionActivity;
import com.example.caftanelegance.cliente.LoginActivity;
import com.example.caftanelegance.cliente.MesReservationsActivity;
import com.example.caftanelegance.ui.BaseActivity;

/** Page d'accueil. */
public class MainActivity extends BaseActivity {
    private static final String RESEAU_LOCAL = "android.permission.ACCESS_LOCAL_NETWORK";

    @Override
    protected void onCreate(Bundle etat) {
        super.onCreate(etat);
        WindowCompat.enableEdgeToEdge(getWindow());
        setContentView(R.layout.activity_main);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets i = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(i.left, i.top, i.right, i.bottom);
            return insets;
        });

        // Android 17+ : autorisation nécessaire pour joindre un serveur sur le réseau local.
        if (Build.VERSION.SDK_INT >= 37
                && checkSelfPermission(RESEAU_LOCAL) != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(new String[]{RESEAU_LOCAL}, 1);
        }

        findViewById(R.id.btnDiscover).setOnClickListener(v -> ouvrir(CatalogueActivity.class));
        findViewById(R.id.btnRegister).setOnClickListener(v -> ouvrir(InscriptionActivity.class));
        findViewById(R.id.btnMenu).setOnClickListener(this::menu);
    }

    @Override
    protected void onResume() {
        super.onResume();
        Button connexion = findViewById(R.id.btnLogin);
        connexion.setText(!session.connecte() ? R.string.login_button
                : session.estAdmin() ? R.string.admin_button : R.string.reservations_button);
        connexion.setOnClickListener(v -> ouvrir(!session.connecte() ? LoginActivity.class
                : session.estAdmin() ? DashboardActivity.class : MesReservationsActivity.class));
        findViewById(R.id.btnRegister).setVisibility(session.connecte() ? View.GONE : View.VISIBLE);
    }
}
