package com.example.caftanelegance.admin;

import android.app.AlertDialog;
import android.os.Bundle;
import android.widget.EditText;
import android.widget.ListView;

import com.example.caftanelegance.R;
import com.example.caftanelegance.ui.Donnees;
import com.example.caftanelegance.ui.ListeAdapter;

import org.json.JSONObject;

import java.util.List;

public class CategoriesActivity extends AdminActivity {

    @Override
    protected void onCreate(Bundle etat) {
        super.onCreate(etat);
        if (isFinishing()) return;
        ecran(R.layout.activity_liste, "Catégories");
        barre(R.id.navParametres);
        findViewById(R.id.btnAjouter).setOnClickListener(v -> editer(null));
        actualiser();
    }

    private void actualiser() {
        charger(() -> api("GET", "/categories", null), json -> {
            List<JSONObject> liste = Donnees.objets(json);
            ListView vue = findViewById(R.id.liste);
            vue.setEmptyView(findViewById(R.id.txtVide));
            vue.setAdapter(new ListeAdapter<>(this, liste, c -> c.optString("nom"), c -> "Toucher pour modifier"));
            vue.setOnItemClickListener((p, v, position, id) -> editer(liste.get(position)));
        });
    }

    /** Dialogue d'ajout (categorie == null) ou de modification. */
    private void editer(JSONObject categorie) {
        EditText champ = new EditText(this);
        champ.setHint("Nom de la catégorie");
        if (categorie != null) champ.setText(categorie.optString("nom"));
        AlertDialog.Builder d = new AlertDialog.Builder(this)
                .setTitle(categorie == null ? "Nouvelle catégorie" : "Modifier").setView(champ)
                .setPositiveButton("Enregistrer", (x, w) -> {
                    String nom = champ.getText().toString().trim();
                    charger(() -> {
                        JSONObject corps = new JSONObject().put("nom", nom);
                        return categorie == null ? api("POST", "/admin/categories", corps)
                                : api("PUT", "/admin/categories/" + categorie.optInt("id"), corps);
                    }, r -> actualiser());
                })
                .setNegativeButton("Fermer", null);
        if (categorie != null) {
            d.setNeutralButton("Supprimer", (x, w) -> charger(
                    () -> api("DELETE", "/admin/categories/" + categorie.optInt("id"), null),
                    r -> actualiser()));
        }
        d.show();
    }
}
