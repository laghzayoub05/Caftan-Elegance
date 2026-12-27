package com.example.caftanelegance.data;

import org.json.JSONException;
import org.json.JSONObject;

/** Un caftan du catalogue. */
public class Caftan {
    public int id;
    public int categorieId;
    public int prixJour;
    public boolean disponible = true;
    public String nom = "";
    public String description = "";
    public String categorie = "";
    public String couleur = "";
    public String taille = "";
    public String photo = "";

    public static Caftan depuisJson(JSONObject o) throws JSONException {
        Caftan c = new Caftan();
        c.id = o.getInt("id");
        c.categorieId = o.getInt("categorie_id");
        c.prixJour = o.getInt("prix_jour");
        c.disponible = o.getBoolean("disponible");
        c.nom = o.getString("nom");
        c.description = o.getString("description");
        c.categorie = o.getString("categorie");
        c.couleur = o.getString("couleur");
        c.taille = o.getString("taille");
        c.photo = o.getString("photo");
        return c;
    }

    @Override
    public String toString() {
        return nom;
    }
}
