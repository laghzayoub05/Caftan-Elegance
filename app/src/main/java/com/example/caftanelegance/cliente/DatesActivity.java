package com.example.caftanelegance.cliente;

import android.content.Intent;
import android.os.Bundle;
import android.widget.TextView;

import com.example.caftanelegance.R;
import com.example.caftanelegance.ui.BaseActivity;
import com.example.caftanelegance.ui.ChoixDate;

import org.json.JSONObject;

/** Étape 1 : période, disponibilité et prix. */
public class DatesActivity extends BaseActivity {
    private String total;

    @Override
    protected void onCreate(Bundle etat) {
        super.onCreate(etat);
        ecran(R.layout.activity_dates, "Choisir les dates");
        ecrire(R.id.txtNom, getIntent().getStringExtra("nom"));
        TextView debut = findViewById(R.id.btnDebut);
        TextView fin = findViewById(R.id.btnFin);
        ChoixDate.brancher(this, debut, this::verifier);
        ChoixDate.brancher(this, fin, this::verifier);
        findViewById(R.id.btnContinuer).setEnabled(false);
        findViewById(R.id.btnContinuer).setOnClickListener(v -> startActivity(
                new Intent(this, LivraisonActivity.class).putExtras(getIntent())
                        .putExtra("date_debut", ChoixDate.lire(debut))
                        .putExtra("date_fin", ChoixDate.lire(fin))
                        .putExtra("total", total)));
    }

    private void verifier() {
        String debut = ChoixDate.lire(findViewById(R.id.btnDebut));
        String fin = ChoixDate.lire(findViewById(R.id.btnFin));
        findViewById(R.id.btnContinuer).setEnabled(false);
        ecrire(R.id.txtResultat, "");
        if (debut.isEmpty() || fin.isEmpty()) return;
        String id = getIntent().getStringExtra("caftan_id");
        charger(() -> api("GET", "/caftans/" + id + "/disponibilite?debut=" + debut + "&fin=" + fin, null),
                json -> {
                    // Ignore une réponse arrivée après un nouveau choix de dates.
                    if (!debut.equals(ChoixDate.lire(findViewById(R.id.btnDebut)))
                            || !fin.equals(ChoixDate.lire(findViewById(R.id.btnFin)))) return;
                    JSONObject o = new JSONObject(json);
                    boolean libre = o.getBoolean("disponible");
                    total = String.valueOf(o.getInt("prix_total"));
                    ecrire(R.id.txtResultat, libre
                            ? "Disponible\n" + o.getInt("jours") + " jour(s) : " + total + " DH"
                            : "Ce caftan est déjà réservé pendant cette période.");
                    findViewById(R.id.btnContinuer).setEnabled(libre);
                });
    }
}
