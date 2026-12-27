package com.example.caftanelegance.data;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.util.ArrayList;
import java.util.List;

/** Copie locale SQLite du catalogue : consultation hors connexion, recherche et CRUD. */
public class BaseLocale extends SQLiteOpenHelper {

    public BaseLocale(Context contexte) {
        super(contexte.getApplicationContext(), "caftan.db", null, 1);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE caftans (id INTEGER PRIMARY KEY, nom TEXT, description TEXT,"
                + " categorie_id INTEGER, categorie TEXT, couleur TEXT, taille TEXT,"
                + " prix_jour INTEGER, photo TEXT, disponible INTEGER)");
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int ancienne, int nouvelle) {
        db.execSQL("DROP TABLE IF EXISTS caftans");
        onCreate(db);
    }

    /** Ajouter ou modifier. */
    public void enregistrer(Caftan c) {
        ContentValues v = new ContentValues();
        v.put("id", c.id);
        v.put("nom", c.nom);
        v.put("description", c.description);
        v.put("categorie_id", c.categorieId);
        v.put("categorie", c.categorie);
        v.put("couleur", c.couleur);
        v.put("taille", c.taille);
        v.put("prix_jour", c.prixJour);
        v.put("photo", c.photo);
        v.put("disponible", c.disponible ? 1 : 0);
        getWritableDatabase().insertWithOnConflict("caftans", null, v, SQLiteDatabase.CONFLICT_REPLACE);
    }

    public void supprimer(int id) {
        getWritableDatabase().delete("caftans", "id = ?", new String[]{String.valueOf(id)});
    }

    /** Remplace tout le cache par la liste reçue du serveur. */
    public void remplacer(List<Caftan> liste) {
        SQLiteDatabase db = getWritableDatabase();
        db.beginTransaction();
        try {
            db.delete("caftans", null, null);
            for (Caftan c : liste) enregistrer(c);
            db.setTransactionSuccessful();
        } finally {
            db.endTransaction();
        }
    }

    /** Recherche. Un critère vide (ou 0) est ignoré. */
    public List<Caftan> chercher(String nom, String couleur, String taille, int categorieId, int prixMax) {
        StringBuilder ou = new StringBuilder("1 = 1");
        List<String> args = new ArrayList<>();
        if (!nom.isEmpty()) {
            ou.append(" AND nom LIKE ?");
            args.add("%" + nom + "%");
        }
        if (!couleur.isEmpty()) {
            ou.append(" AND couleur LIKE ?");
            args.add("%" + couleur + "%");
        }
        if (!taille.isEmpty()) {
            ou.append(" AND taille = ?");
            args.add(taille);
        }
        if (categorieId > 0) {
            ou.append(" AND categorie_id = ").append(categorieId);
        }
        if (prixMax > 0) {
            ou.append(" AND prix_jour <= ").append(prixMax);
        }
        List<Caftan> resultat = new ArrayList<>();
        try (Cursor k = getReadableDatabase().query("caftans", null, ou.toString(),
                args.toArray(new String[0]), null, null, "nom")) {
            while (k.moveToNext()) resultat.add(lire(k));
        }
        return resultat;
    }

    public Caftan trouver(int id) {
        try (Cursor k = getReadableDatabase().query("caftans", null, "id = ?",
                new String[]{String.valueOf(id)}, null, null, null)) {
            return k.moveToFirst() ? lire(k) : null;
        }
    }

    private Caftan lire(Cursor k) {
        Caftan c = new Caftan();
        c.id = k.getInt(k.getColumnIndexOrThrow("id"));
        c.nom = k.getString(k.getColumnIndexOrThrow("nom"));
        c.description = k.getString(k.getColumnIndexOrThrow("description"));
        c.categorieId = k.getInt(k.getColumnIndexOrThrow("categorie_id"));
        c.categorie = k.getString(k.getColumnIndexOrThrow("categorie"));
        c.couleur = k.getString(k.getColumnIndexOrThrow("couleur"));
        c.taille = k.getString(k.getColumnIndexOrThrow("taille"));
        c.prixJour = k.getInt(k.getColumnIndexOrThrow("prix_jour"));
        c.photo = k.getString(k.getColumnIndexOrThrow("photo"));
        c.disponible = k.getInt(k.getColumnIndexOrThrow("disponible")) == 1;
        return c;
    }
}
