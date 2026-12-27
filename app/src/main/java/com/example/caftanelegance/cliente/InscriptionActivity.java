package com.example.caftanelegance.cliente;

import android.os.Bundle;
import android.util.Patterns;
import android.widget.EditText;

import com.example.caftanelegance.R;
import com.example.caftanelegance.ui.BaseActivity;

import org.json.JSONObject;

public class InscriptionActivity extends BaseActivity {

    @Override
    protected void onCreate(Bundle etat) {
        super.onCreate(etat);
        ecran(R.layout.activity_inscription, "Créer un compte");
        findViewById(R.id.btnValider).setOnClickListener(v -> valider());
    }

    private void valider() {
        if (!remplis(R.id.edtNom, R.id.edtEmail, R.id.edtTelephone, R.id.edtMotDePasse)) return;
        if (!Patterns.EMAIL_ADDRESS.matcher(texte(R.id.edtEmail)).matches()) {
            ((EditText) findViewById(R.id.edtEmail)).setError("E-mail invalide");
            return;
        }
        if (!texte(R.id.edtTelephone).matches("\\+?[0-9 ]{8,20}")) {
            ((EditText) findViewById(R.id.edtTelephone)).setError("Numéro invalide");
            return;
        }
        String motDePasse = ((EditText) findViewById(R.id.edtMotDePasse)).getText().toString();
        if (motDePasse.length() < 8) {
            ((EditText) findViewById(R.id.edtMotDePasse)).setError("8 caractères au minimum");
            return;
        }
        String nom = texte(R.id.edtNom);
        String email = texte(R.id.edtEmail);
        String telephone = texte(R.id.edtTelephone);
        charger(() -> api("POST", "/auth/inscription", new JSONObject().put("nom", nom)
                        .put("email", email).put("telephone", telephone).put("mot_de_passe", motDePasse)),
                reponse -> {
                    session.ouvrir(new JSONObject(reponse));
                    message("Compte créé. Bienvenue !");
                    retourAccueil();
                });
    }
}
