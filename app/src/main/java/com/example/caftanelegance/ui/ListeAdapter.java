package com.example.caftanelegance.ui;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.TextView;

import com.example.caftanelegance.R;

import java.util.List;

/** ArrayAdapter à deux lignes, réutilisé par toutes les listes de texte. */
public class ListeAdapter<T> extends ArrayAdapter<T> {

    public interface Texte<T> {
        String de(T element);
    }

    private final Texte<T> titre;
    private final Texte<T> detail;

    public ListeAdapter(Context c, List<T> elements, Texte<T> titre, Texte<T> detail) {
        super(c, R.layout.item_ligne, elements);
        this.titre = titre;
        this.detail = detail;
    }

    @Override
    public View getView(int position, View vue, ViewGroup parent) {
        if (vue == null) {
            vue = LayoutInflater.from(getContext()).inflate(R.layout.item_ligne, parent, false);
        }
        T element = getItem(position);
        ((TextView) vue.findViewById(R.id.txtTitre)).setText(titre.de(element));
        ((TextView) vue.findViewById(R.id.txtDetail)).setText(detail.de(element));
        return vue;
    }
}
