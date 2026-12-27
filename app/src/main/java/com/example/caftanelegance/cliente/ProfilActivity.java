package com.example.caftanelegance.cliente;

import android.os.Bundle;

import com.example.caftanelegance.R;
import com.example.caftanelegance.ui.BaseActivity;

import org.json.JSONObject;

public class ProfilActivity extends BaseActivity {

    @Override
    protected void onCreate(Bundle etat) {
        super.onCreate(etat);
        ecran(R.layout.activity_profil, "Mon profil");
        charger(() -> api("GET", "/profil", null), json -> {
            JSONObject u = new JSONObject(json);
            ecrire(R.id.txtEmail, u.getString("email"));
            ecrire(R.id.edtNom, u.getString("nom"));
            ecrire(R.id.edtTelephone, u.getString("telephone"));
            ecrire(R.id.edtAdresse, u.getString("adresse"));
        });
        findViewById(R.id.btnValider).setOnClickListener(v -> {
            if (!remplis(R.id.edtNom, R.id.edtTelephone)) return;
            String nom = texte(R.id.edtNom);
            String telephone = texte(R.id.edtTelephone);
            String adresse = texte(R.id.edtAdresse);
            charger(() -> api("PUT", "/profil", new JSONObject().put("nom", nom)
                            .put("telephone", telephone).put("adresse", adresse)),
                    json -> message("Profil enregistré."));
        });
    }
}
