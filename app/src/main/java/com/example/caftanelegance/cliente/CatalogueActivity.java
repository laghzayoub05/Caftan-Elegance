package com.example.caftanelegance.cliente;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.ListView;
import android.widget.Spinner;
import android.widget.TextView;

import com.example.caftanelegance.R;
import com.example.caftanelegance.data.Caftan;
import com.example.caftanelegance.ui.BaseActivity;
import com.example.caftanelegance.ui.CaftanAdapter;
import com.example.caftanelegance.ui.ChoixDate;
import com.example.caftanelegance.ui.Donnees;

import org.json.JSONObject;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/** Catalogue (ListView + ArrayAdapter), recherche et filtres. */
public class CatalogueActivity extends BaseActivity {
    private final List<Caftan> affiches = new ArrayList<>();
    private final List<Integer> idsCategories = new ArrayList<>();
    /** Caftans libres aux dates choisies ; null si aucun filtre de dates. */
    private Set<Integer> libres;
    private CaftanAdapter adapter;

    @Override
    protected void onCreate(Bundle etat) {
        super.onCreate(etat);
        ecran(R.layout.activity_catalogue, "Notre Collection");

        adapter = new CaftanAdapter(this, affiches);
        ListView liste = findViewById(R.id.listeCaftans);
        liste.setEmptyView(findViewById(R.id.txtVide));
        liste.setAdapter(adapter);
        liste.setOnItemClickListener((p, v, position, id) ->
                startActivity(new Intent(this, DetailsActivity.class)
                        .putExtra("caftan_id", String.valueOf(affiches.get(position).id))));

        findViewById(R.id.btnFiltres).setOnClickListener(v -> {
            View panneau = findViewById(R.id.panneauFiltres);
            panneau.setVisibility(panneau.getVisibility() == View.VISIBLE ? View.GONE : View.VISIBLE);
        });

        TextWatcher surveillant = new TextWatcher() {
            public void beforeTextChanged(CharSequence s, int a, int b, int c) { }
            public void onTextChanged(CharSequence s, int a, int b, int c) { filtrer(); }
            public void afterTextChanged(Editable s) { }
        };
        for (int id : new int[]{R.id.edtRecherche, R.id.edtCouleur, R.id.edtPrixMax}) {
            ((TextView) findViewById(id)).addTextChangedListener(surveillant);
        }
        AdapterView.OnItemSelectedListener selection = new AdapterView.OnItemSelectedListener() {
            public void onItemSelected(AdapterView<?> p, View v, int pos, long id) { filtrer(); }
            public void onNothingSelected(AdapterView<?> p) { }
        };
        remplir(R.id.spnTaille, new String[]{"Toutes les tailles", "XS", "S", "M", "L", "XL", "XXL"});
        ((Spinner) findViewById(R.id.spnTaille)).setOnItemSelectedListener(selection);
        ((Spinner) findViewById(R.id.spnCategorie)).setOnItemSelectedListener(selection);

        TextView debut = findViewById(R.id.btnDebut);
        TextView fin = findViewById(R.id.btnFin);
        ChoixDate.brancher(this, debut, this::filtrerParDates);
        ChoixDate.brancher(this, fin, this::filtrerParDates);
        findViewById(R.id.btnEffacer).setOnClickListener(v -> {
            ecrire(R.id.edtRecherche, "");
            ecrire(R.id.edtCouleur, "");
            ecrire(R.id.edtPrixMax, "");
            ((Spinner) findViewById(R.id.spnTaille)).setSelection(0);
            ((Spinner) findViewById(R.id.spnCategorie)).setSelection(0);
            debut.setTag(null);
            debut.setText(R.string.date_debut);
            fin.setTag(null);
            fin.setText(R.string.date_fin);
            libres = null;
            filtrer();
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        synchroniser();
    }

    private void synchroniser() {
        charger(() -> {
            base.remplacer(Donnees.caftans(api("GET", "/caftans", null)));
            return api("GET", "/categories", null);
        }, categories -> {
            Spinner spinner = findViewById(R.id.spnCategorie);
            int choix = spinner.getSelectedItemPosition();
            List<String> noms = new ArrayList<>();
            noms.add("Toutes les catégories");
            idsCategories.clear();
            idsCategories.add(0);
            for (JSONObject o : Donnees.objets(categories)) {
                noms.add(o.getString("nom"));
                idsCategories.add(o.getInt("id"));
            }
            remplir(R.id.spnCategorie, noms.toArray(new String[0]));
            if (choix > 0 && choix < noms.size()) spinner.setSelection(choix);
            filtrer();
            filtrerParDates(); // les disponibilités ont pu changer
        }, this::filtrer); // hors connexion : on affiche la copie SQLite
    }

    private void remplir(int id, String[] valeurs) {
        ((Spinner) findViewById(id)).setAdapter(
                new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, valeurs));
    }

    private void filtrerParDates() {
        String debut = ChoixDate.lire(findViewById(R.id.btnDebut));
        String fin = ChoixDate.lire(findViewById(R.id.btnFin));
        if (debut.isEmpty() || fin.isEmpty()) return;
        charger(() -> Donnees.caftans(api("GET", "/caftans?debut=" + debut + "&fin=" + fin, null)), liste -> {
            libres = new HashSet<>();
            for (Caftan c : liste) libres.add(c.id);
            filtrer();
        });
    }

    private void filtrer() {
        Spinner taille = findViewById(R.id.spnTaille);
        int categorie = ((Spinner) findViewById(R.id.spnCategorie)).getSelectedItemPosition();
        int prixMax = 0;
        try {
            prixMax = Integer.parseInt(texte(R.id.edtPrixMax));
        } catch (NumberFormatException ignore) {
            // champ vide
        }
        List<Caftan> resultat = base.chercher(texte(R.id.edtRecherche), texte(R.id.edtCouleur),
                taille.getSelectedItemPosition() > 0 ? taille.getSelectedItem().toString() : "",
                categorie > 0 && categorie < idsCategories.size() ? idsCategories.get(categorie) : 0,
                prixMax);
        affiches.clear();
        for (Caftan c : resultat) {
            if (libres == null || libres.contains(c.id)) affiches.add(c);
        }
        adapter.notifyDataSetChanged();
    }
}
