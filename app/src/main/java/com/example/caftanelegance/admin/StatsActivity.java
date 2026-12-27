package com.example.caftanelegance.admin;

import android.os.Bundle;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;

import com.example.caftanelegance.R;

import org.json.JSONArray;
import org.json.JSONObject;

public class StatsActivity extends AdminActivity {

    @Override
    protected void onCreate(Bundle etat) {
        super.onCreate(etat);
        if (isFinishing()) return;
        ecran(R.layout.activity_stats, "Statistiques");
        barre(R.id.navParametres);
        charger(() -> api("GET", "/admin/statistiques", null), json -> {
            JSONObject s = new JSONObject(json);
            ecrire(R.id.txtResume, s.getInt("reservations") + " réservations actives\n"
                    + s.getInt("revenu") + " DH de revenu prévu");
            LinearLayout bloc = findViewById(R.id.blocTop);
            JSONArray top = s.getJSONArray("top");
            for (int i = 0; i < top.length(); i++) {
                JSONObject c = top.getJSONObject(i);
                TextView nom = new TextView(this);
                nom.setText(c.getString("nom") + " : " + c.getInt("nombre"));
                nom.setPadding(0, 24, 0, 4);
                ProgressBar barre = new ProgressBar(this, null, android.R.attr.progressBarStyleHorizontal);
                barre.setMax(top.getJSONObject(0).getInt("nombre"));
                barre.setProgress(c.getInt("nombre"));
                bloc.addView(nom);
                bloc.addView(barre);
            }
        });
    }
}
