package com.example.caftanelegance.ui;

import android.content.Context;
import android.widget.ImageView;
import android.widget.LinearLayout;

import java.util.List;

/** Rangée de miniatures sous la photo principale. */
public final class Galerie {

    public interface Choix {
        void choisir(int position);
    }

    private Galerie() { }

    public static void remplir(LinearLayout rangee, List<String> photos, int selection, Choix choix) {
        Context contexte = rangee.getContext();
        float dp = contexte.getResources().getDisplayMetrics().density;
        rangee.removeAllViews();
        for (int i = 0; i < photos.size(); i++) {
            ImageView vue = new ImageView(contexte);
            LinearLayout.LayoutParams taille = new LinearLayout.LayoutParams((int) (72 * dp), (int) (96 * dp));
            taille.setMargins(0, (int) (8 * dp), (int) (8 * dp), 0);
            vue.setLayoutParams(taille);
            vue.setScaleType(ImageView.ScaleType.CENTER_CROP);
            vue.setAlpha(i == selection ? 1f : 0.55f);
            vue.setContentDescription("Photo " + (i + 1));
            Images.afficher(vue, photos.get(i));
            final int position = i;
            vue.setOnClickListener(v -> choix.choisir(position));
            rangee.addView(vue);
        }
    }
}
