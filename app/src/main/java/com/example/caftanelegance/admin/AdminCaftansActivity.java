package com.example.caftanelegance.admin;

import android.app.AlertDialog;
import android.content.Intent;
import android.os.Bundle;
import android.widget.ListView;

import com.example.caftanelegance.R;
import com.example.caftanelegance.data.Caftan;
import com.example.caftanelegance.ui.CaftanAdapter;
import com.example.caftanelegance.ui.Donnees;

import java.util.List;

/** Liste des caftans : toucher pour modifier, appui long pour supprimer. */
public class AdminCaftansActivity extends AdminActivity {

    @Override
    protected void onCreate(Bundle etat) {
        super.onCreate(etat);
        if (isFinishing()) return;
        ecran(R.layout.activity_liste, "Caftans");
        barre(R.id.navCaftans);
        findViewById(R.id.btnAjouter).setOnClickListener(v -> ouvrir(CaftanFormActivity.class));
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (!isFinishing()) actualiser();
    }

    private void actualiser() {
        charger(() -> {
            List<Caftan> liste = Donnees.caftans(api("GET", "/caftans", null));
            base.remplacer(liste);
            return liste;
        }, liste -> {
            ListView vue = findViewById(R.id.liste);
            vue.setEmptyView(findViewById(R.id.txtVide));
            vue.setAdapter(new CaftanAdapter(this, liste));
            vue.setOnItemClickListener((p, v, position, id) -> startActivity(
                    new Intent(this, CaftanFormActivity.class)
                            .putExtra("caftan_id", String.valueOf(liste.get(position).id))));
            vue.setOnItemLongClickListener((p, v, position, id) -> {
                confirmer(liste.get(position));
                return true;
            });
        });
    }

    private void confirmer(Caftan c) {
        new AlertDialog.Builder(this).setTitle("Supprimer " + c.nom + " ?")
                .setPositiveButton("Supprimer", (d, w) -> charger(() -> {
                    api("DELETE", "/admin/caftans/" + c.id, null);
                    base.supprimer(c.id);
                    return null;
                }, r -> actualiser()))
                .setNegativeButton("Annuler", null).show();
    }
}
