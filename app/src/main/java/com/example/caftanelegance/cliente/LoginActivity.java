package com.example.caftanelegance.cliente;

import android.os.Bundle;
import android.widget.EditText;

import com.example.caftanelegance.R;
import com.example.caftanelegance.admin.DashboardActivity;
import com.example.caftanelegance.ui.BaseActivity;

import org.json.JSONObject;

/** Connexion commune : le rôle renvoyé par le serveur décide de l'espace ouvert. */
public class LoginActivity extends BaseActivity {

    @Override
    protected void onCreate(Bundle etat) {
        super.onCreate(etat);
        ecran(R.layout.activity_login, "Connexion");
        findViewById(R.id.btnValider).setOnClickListener(v -> {
            if (!remplis(R.id.edtEmail, R.id.edtMotDePasse)) return;
            String email = texte(R.id.edtEmail);
            String motDePasse = ((EditText) findViewById(R.id.edtMotDePasse)).getText().toString();
            charger(() -> api("POST", "/auth/connexion",
                            new JSONObject().put("email", email).put("mot_de_passe", motDePasse)),
                    reponse -> {
                        session.ouvrir(new JSONObject(reponse));
                        if (session.estAdmin()) {
                            ouvrir(DashboardActivity.class);
                        }
                        finish();
                    });
        });
        findViewById(R.id.btnCreer).setOnClickListener(v -> {
            ouvrir(InscriptionActivity.class);
            finish();
        });
    }
}
