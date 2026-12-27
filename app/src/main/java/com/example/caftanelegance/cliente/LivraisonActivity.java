package com.example.caftanelegance.cliente;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.RadioGroup;

import com.example.caftanelegance.R;
import com.example.caftanelegance.ui.BaseActivity;

import org.json.JSONObject;

/** Étape 2 : retrait en boutique ou livraison. */
public class LivraisonActivity extends BaseActivity {

    @Override
    protected void onCreate(Bundle etat) {
        super.onCreate(etat);
        ecran(R.layout.activity_livraison, "Retrait ou livraison");
        RadioGroup groupe = findViewById(R.id.groupeLivraison);
        groupe.setOnCheckedChangeListener((g, id) -> findViewById(R.id.blocAdresse)
                .setVisibility(id == R.id.radioDomicile ? View.VISIBLE : View.GONE));

        // Pré-remplir avec le profil
        charger(() -> api("GET", "/profil", null), json -> {
            JSONObject u = new JSONObject(json);
            if (texte(R.id.edtAdresse).isEmpty()) ecrire(R.id.edtAdresse, u.getString("adresse"));
            if (texte(R.id.edtTelephone).isEmpty()) ecrire(R.id.edtTelephone, u.getString("telephone"));
        });

        findViewById(R.id.btnContinuer).setOnClickListener(v -> {
            boolean domicile = groupe.getCheckedRadioButtonId() == R.id.radioDomicile;
            if (domicile && !remplis(R.id.edtAdresse, R.id.edtTelephone)) return;
            if (domicile && (texte(R.id.edtAdresse).length() < 5 || texte(R.id.edtTelephone).length() < 8)) {
                message("Adresse ou téléphone trop court.");
                return;
            }
            startActivity(new Intent(this, PaiementActivity.class).putExtras(getIntent())
                    .putExtra("mode_livraison", domicile ? "DOMICILE" : "RETRAIT")
                    .putExtra("adresse", domicile ? texte(R.id.edtAdresse) : "")
                    .putExtra("telephone", domicile ? texte(R.id.edtTelephone) : ""));
        });
    }
}
