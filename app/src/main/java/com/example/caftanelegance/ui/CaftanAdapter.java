package com.example.caftanelegance.ui;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.ImageView;
import android.widget.TextView;

import com.example.caftanelegance.R;
import com.example.caftanelegance.data.Caftan;

import java.util.List;

/** Une carte du catalogue. */
public class CaftanAdapter extends ArrayAdapter<Caftan> {

    public CaftanAdapter(Context contexte, List<Caftan> liste) {
        super(contexte, R.layout.item_caftan, liste);
    }

    @Override
    public View getView(int position, View vue, ViewGroup parent) {
        if (vue == null) {
            vue = LayoutInflater.from(getContext()).inflate(R.layout.item_caftan, parent, false);
        }
        Caftan c = getItem(position);
        Images.afficher((ImageView) vue.findViewById(R.id.imgCaftan), c.photo);
        ((TextView) vue.findViewById(R.id.txtNom)).setText(c.nom);
        ((TextView) vue.findViewById(R.id.txtInfos)).setText(
                c.categorie + " · " + c.couleur + " · Taille " + c.taille
                        + (c.disponible ? "" : " · Indisponible"));
        ((TextView) vue.findViewById(R.id.txtPrix)).setText(c.prixJour + " DH / jour");
        return vue;
    }
}
