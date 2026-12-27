package com.example.caftanelegance.admin;

import android.app.AlertDialog;
import android.os.Bundle;
import android.view.View;
import android.widget.ListView;

import com.example.caftanelegance.R;
import com.example.caftanelegance.ui.Donnees;
import com.example.caftanelegance.ui.ListeAdapter;

import org.json.JSONObject;

import java.util.List;

/** Toutes les réservations, périodes de location et demandes d'annulation. */
public class AdminReservationsActivity extends AdminActivity {

    @Override
    protected void onCreate(Bundle etat) {
        super.onCreate(etat);
        if (isFinishing()) return;
        ecran(R.layout.activity_liste, "Réservations");
        barre(R.id.navLocations);
        findViewById(R.id.btnAjouter).setVisibility(View.GONE);
        actualiser();
    }

    private void actualiser() {
        charger(() -> api("GET", "/admin/reservations", null), json -> {
            List<JSONObject> liste = Donnees.objets(json);
            ListView vue = findViewById(R.id.liste);
            vue.setEmptyView(findViewById(R.id.txtVide));
            vue.setAdapter(new ListeAdapter<>(this, liste,
                    r -> r.optString("caftan") + " · " + r.optString("cliente"),
                    r -> r.optString("date_debut") + " au " + r.optString("date_fin") + " · "
                            + r.optInt("prix_total") + " DH\n" + Donnees.statut(r.optString("statut"))
                            + " · " + ("DOMICILE".equals(r.optString("mode_livraison"))
                            ? "Livraison : " + r.optString("adresse") : "Retrait")
                            + " · " + r.optString("telephone")));
            vue.setOnItemClickListener((p, v, position, id) -> decider(liste.get(position)));
        });
    }

    private void decider(JSONObject r) {
        if (!"ANNULATION_DEMANDEE".equals(r.optString("statut"))) return;
        new AlertDialog.Builder(this).setTitle("Demande d'annulation")
                .setMessage(r.optString("numero"))
                .setPositiveButton("Accepter", (d, w) -> envoyer(r.optInt("id"), true))
                .setNegativeButton("Refuser", (d, w) -> envoyer(r.optInt("id"), false))
                .setNeutralButton("Plus tard", null).show();
    }

    private void envoyer(int id, boolean accepter) {
        charger(() -> api("POST", "/admin/reservations/" + id + "/decision",
                new JSONObject().put("accepter", accepter)), x -> actualiser());
    }
}
