package com.example.caftanelegance.cliente;

import android.app.AlertDialog;
import android.content.Intent;
import android.os.Bundle;

import com.example.caftanelegance.R;
import com.example.caftanelegance.ui.BaseActivity;

import org.json.JSONObject;

/** Étape 4 : récapitulatif, montant et confirmation. */
public class ConfirmationActivity extends BaseActivity {

    @Override
    protected void onCreate(Bundle etat) {
        super.onCreate(etat);
        ecran(R.layout.activity_confirmation, "Confirmation");
        Intent i = getIntent();
        boolean domicile = "DOMICILE".equals(i.getStringExtra("mode_livraison"));
        boolean electronique = "ELECTRONIQUE".equals(i.getStringExtra("mode_paiement"));
        ecrire(R.id.txtRecap, i.getStringExtra("nom")
                + "\n\nDu " + i.getStringExtra("date_debut") + " au " + i.getStringExtra("date_fin")
                + "\n" + (domicile ? "Livraison : " + i.getStringExtra("adresse") : "Retrait en boutique")
                + "\n" + (electronique ? "Paiement électronique (simulation)" : "Paiement en boutique"));
        ecrire(R.id.txtTotal, "Total : " + i.getStringExtra("total") + " DH");

        findViewById(R.id.btnConfirmer).setOnClickListener(v -> {
            v.setEnabled(false); // évite le double clic
            charger(() -> api("POST", "/reservations", new JSONObject()
                            .put("caftan_id", Integer.parseInt(i.getStringExtra("caftan_id")))
                            .put("date_debut", i.getStringExtra("date_debut"))
                            .put("date_fin", i.getStringExtra("date_fin"))
                            .put("mode_paiement", i.getStringExtra("mode_paiement"))
                            .put("mode_livraison", i.getStringExtra("mode_livraison"))
                            .put("adresse", i.getStringExtra("adresse"))
                            .put("telephone", i.getStringExtra("telephone"))),
                    json -> succes(new JSONObject(json).getString("numero")),
                    () -> v.setEnabled(true));
        });
    }

    private void succes(String numero) {
        new AlertDialog.Builder(this).setTitle("Réservation confirmée")
                .setMessage("Votre numéro : " + numero).setCancelable(false)
                .setPositiveButton("Mes réservations", (d, w) -> {
                    retourAccueil();
                    ouvrir(MesReservationsActivity.class);
                }).show();
    }
}
