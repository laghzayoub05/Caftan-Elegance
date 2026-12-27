package com.example.caftanelegance.admin;

import android.app.AlertDialog;
import android.content.Intent;
import android.os.Bundle;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import com.example.caftanelegance.R;
import com.example.caftanelegance.cliente.CatalogueActivity;
import com.example.caftanelegance.cliente.ProfilActivity;
import com.example.caftanelegance.ui.BaseActivity;

/** Protège les écrans d'administration et ajoute la barre de navigation du bas. */
public abstract class AdminActivity extends BaseActivity {

    @Override
    protected void onCreate(Bundle etat) {
        super.onCreate(etat);
        if (!session.estAdmin()) finish();
    }

    /** @param actif identifiant de l'onglet à mettre en évidence */
    protected void barre(int actif) {
        ViewGroup zone = findViewById(R.id.barreBas);
        getLayoutInflater().inflate(R.layout.nav_admin, zone, true);
        int[] onglets = {R.id.navAccueil, R.id.navCaftans, R.id.navClientes, R.id.navLocations, R.id.navParametres};
        for (int id : onglets) {
            LinearLayout onglet = findViewById(id);
            int couleur = getColor(id == actif ? R.color.burgundy : R.color.gray_text);
            ((ImageView) onglet.getChildAt(0)).setColorFilter(couleur);
            ((TextView) onglet.getChildAt(1)).setTextColor(couleur);
        }
        findViewById(R.id.navAccueil).setOnClickListener(v -> {
            if (actif == R.id.navAccueil) return;
            startActivity(new Intent(this, DashboardActivity.class)
                    .addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP));
            finish();
        });
        brancher(R.id.navCaftans, actif, AdminCaftansActivity.class);
        brancher(R.id.navClientes, actif, ClientesActivity.class);
        brancher(R.id.navLocations, actif, AdminReservationsActivity.class);
        findViewById(R.id.navParametres).setOnClickListener(v -> parametres());
    }

    private void brancher(int onglet, int actif, Class<?> ecran) {
        findViewById(onglet).setOnClickListener(v -> {
            if (onglet == actif) return;
            ouvrir(ecran);
            if (actif != R.id.navAccueil) finish();
        });
    }

    private void parametres() {
        String[] choix = {"Catégories", "Statistiques", "Mon profil", "Voir le catalogue",
                "Adresse du serveur", "Se déconnecter"};
        new AlertDialog.Builder(this).setTitle("Paramètres").setItems(choix, (d, i) -> {
            if (i == 0) ouvrir(CategoriesActivity.class);
            else if (i == 1) ouvrir(StatsActivity.class);
            else if (i == 2) ouvrir(ProfilActivity.class);
            else if (i == 3) ouvrir(CatalogueActivity.class);
            else if (i == 4) choisirServeur();
            else deconnecter();
        }).show();
    }
}
