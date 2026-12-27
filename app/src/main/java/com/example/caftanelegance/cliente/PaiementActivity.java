package com.example.caftanelegance.cliente;

import android.content.Intent;
import android.os.Bundle;
import android.widget.RadioGroup;

import com.example.caftanelegance.R;
import com.example.caftanelegance.ui.BaseActivity;

/** Étape 3 : mode de paiement. Le paiement électronique est simulé. */
public class PaiementActivity extends BaseActivity {

    @Override
    protected void onCreate(Bundle etat) {
        super.onCreate(etat);
        ecran(R.layout.activity_paiement, "Paiement");
        RadioGroup groupe = findViewById(R.id.groupePaiement);
        findViewById(R.id.btnContinuer).setOnClickListener(v -> startActivity(
                new Intent(this, ConfirmationActivity.class).putExtras(getIntent())
                        .putExtra("mode_paiement",
                                groupe.getCheckedRadioButtonId() == R.id.radioElectronique
                                        ? "ELECTRONIQUE" : "BOUTIQUE")));
    }
}
