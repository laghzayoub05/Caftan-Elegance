package com.example.caftanelegance.admin;

import android.os.Bundle;
import android.view.View;

import com.example.caftanelegance.R;
import com.example.caftanelegance.cliente.CatalogueActivity;
import com.example.caftanelegance.cliente.ProfilActivity;

import org.json.JSONArray;
import org.json.JSONObject;

public class DashboardActivity extends AdminActivity {

    @Override
    protected void onCreate(Bundle etat) {
        super.onCreate(etat);
        if (isFinishing()) return;
        ecran(R.layout.activity_dashboard, "Tableau de bord");
        findViewById(R.id.entete).setVisibility(View.GONE); // cet écran a son propre titre
        barre(R.id.navAccueil);
        findViewById(R.id.carteCaftans).setOnClickListener(v -> ouvrir(AdminCaftansActivity.class));
        findViewById(R.id.carteClientes).setOnClickListener(v -> ouvrir(ClientesActivity.class));
        findViewById(R.id.carteEnCours).setOnClickListener(v -> ouvrir(AdminReservationsActivity.class));
        findViewById(R.id.carteAnnulations).setOnClickListener(v -> ouvrir(AdminReservationsActivity.class));
        findViewById(R.id.btnCloche).setOnClickListener(v -> ouvrir(AdminReservationsActivity.class));
        findViewById(R.id.btnAvatar).setOnClickListener(v -> ouvrir(ProfilActivity.class));
        findViewById(R.id.btnVoirCatalogue).setOnClickListener(v -> ouvrir(CatalogueActivity.class));
        findViewById(R.id.btnAjouterCaftan).setOnClickListener(v -> ouvrir(CaftanFormActivity.class));
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (isFinishing()) return;
        charger(() -> api("GET", "/admin/statistiques", null), json -> {
            JSONObject s = new JSONObject(json);
            ecrire(R.id.carteCaftansNombre, String.valueOf(s.getInt("caftans")));
            ecrire(R.id.carteClientesNombre, String.valueOf(s.getInt("clientes")));
            ecrire(R.id.carteEnCoursNombre, String.valueOf(s.getInt("en_cours")));
            ecrire(R.id.carteAnnulationsNombre, String.valueOf(s.getInt("demandes")));
            ecrire(R.id.txtStatut, s.getInt("en_cours") == 0 ? "Aucune location en cours actuellement"
                    : s.getInt("en_cours") + " location(s) en cours");
            JSONArray dernieres = s.getJSONArray("dernieres");
            StringBuilder texte = new StringBuilder(dernieres.length() == 0 ? "Aucune réservation." : "");
            for (int i = 0; i < dernieres.length(); i++) {
                JSONObject r = dernieres.getJSONObject(i);
                if (i > 0) texte.append("\n");
                texte.append("• ").append(r.getString("caftan")).append(" · ").append(r.getString("cliente"))
                        .append(" · ").append(r.getString("date_debut"));
            }
            ecrire(R.id.txtOperations, texte.toString());
        });
    }
}
