package com.example.caftanelegance.cliente;

import android.app.AlertDialog;
import android.os.Bundle;
import android.view.View;
import android.widget.ListView;

import com.example.caftanelegance.R;
import com.example.caftanelegance.ui.BaseActivity;
import com.example.caftanelegance.ui.Donnees;
import com.example.caftanelegance.ui.ListeAdapter;

import org.json.JSONObject;

import java.util.List;

public class MesReservationsActivity extends BaseActivity {

    @Override
    protected void onCreate(Bundle etat) {
        super.onCreate(etat);
        ecran(R.layout.activity_liste, "Mes réservations");
        findViewById(R.id.btnAjouter).setVisibility(View.GONE);
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (!session.connecte()) {
            finish();
            return;
        }
        actualiser();
    }

    private void actualiser() {
        charger(() -> api("GET", "/reservations/moi", null), json -> {
            List<JSONObject> liste = Donnees.objets(json);
            ListView vue = findViewById(R.id.liste);
            vue.setEmptyView(findViewById(R.id.txtVide));
            vue.setAdapter(new ListeAdapter<>(this, liste,
                    r -> r.optString("caftan") + " · " + r.optString("numero"),
                    r -> r.optString("date_debut") + " au " + r.optString("date_fin") + " · "
                            + r.optInt("prix_total") + " DH\n" + Donnees.statut(r.optString("statut"))));
            vue.setOnItemClickListener((p, v, position, id) -> proposerAnnulation(liste.get(position)));
        });
    }

    private void proposerAnnulation(JSONObject r) {
        if (!"CONFIRMEE".equals(r.optString("statut"))) return;
        new AlertDialog.Builder(this).setTitle("Annuler " + r.optString("numero") + " ?")
                .setMessage("Gratuit jusqu'à 48 h avant le début. Plus tard, l'administrateur doit valider.")
                .setPositiveButton("Annuler la réservation", (d, w) -> charger(
                        () -> api("POST", "/reservations/" + r.optInt("id") + "/annuler", null),
                        json -> {
                            message(Donnees.statut(new JSONObject(json).getString("statut")));
                            actualiser();
                        }))
                .setNegativeButton("Garder", null).show();
    }
}
