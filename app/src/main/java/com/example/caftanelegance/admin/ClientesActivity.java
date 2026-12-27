package com.example.caftanelegance.admin;

import android.os.Bundle;
import android.view.View;
import android.widget.ListView;

import com.example.caftanelegance.R;
import com.example.caftanelegance.ui.Donnees;
import com.example.caftanelegance.ui.ListeAdapter;

public class ClientesActivity extends AdminActivity {

    @Override
    protected void onCreate(Bundle etat) {
        super.onCreate(etat);
        if (isFinishing()) return;
        ecran(R.layout.activity_liste, "Clientes");
        barre(R.id.navClientes);
        findViewById(R.id.btnAjouter).setVisibility(View.GONE);
        charger(() -> api("GET", "/admin/clientes", null), json -> {
            ListView vue = findViewById(R.id.liste);
            vue.setEmptyView(findViewById(R.id.txtVide));
            vue.setAdapter(new ListeAdapter<>(this, Donnees.objets(json), u -> u.optString("nom"),
                    u -> u.optString("email") + "\n" + u.optString("telephone")));
        });
    }
}
