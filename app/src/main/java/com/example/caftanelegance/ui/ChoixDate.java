package com.example.caftanelegance.ui;

import android.app.DatePickerDialog;
import android.content.Context;
import android.widget.TextView;

import java.util.Calendar;
import java.util.Locale;

/** Ouvre un calendrier et écrit la date (AAAA-MM-JJ) dans le bouton. */
public final class ChoixDate {
    private ChoixDate() { }

    public static void brancher(Context contexte, TextView bouton, Runnable apres) {
        bouton.setOnClickListener(v -> {
            Calendar c = Calendar.getInstance();
            DatePickerDialog d = new DatePickerDialog(contexte, (vue, annee, mois, jour) -> {
                String date = String.format(Locale.US, "%04d-%02d-%02d", annee, mois + 1, jour);
                bouton.setTag(date);
                bouton.setText(date);
                if (apres != null) apres.run();
            }, c.get(Calendar.YEAR), c.get(Calendar.MONTH), c.get(Calendar.DAY_OF_MONTH));
            d.getDatePicker().setMinDate(System.currentTimeMillis() - 1000);
            d.show();
        });
    }

    public static String lire(TextView bouton) {
        return bouton.getTag() == null ? "" : (String) bouton.getTag();
    }
}
