package com.example.caftanelegance.data;

import android.content.Context;
import android.content.SharedPreferences;

import org.json.JSONException;
import org.json.JSONObject;

/** Utilisateur connecté et adresse du serveur. */
public class Session {
    /** 10.0.2.2 = l'ordinateur, vu depuis l'émulateur Android. */
    public static final String SERVEUR_DEFAUT = "http://10.0.2.2:8000";

    private final SharedPreferences p;

    public Session(Context contexte) {
        p = contexte.getSharedPreferences("session", Context.MODE_PRIVATE);
    }

    public void ouvrir(JSONObject reponse) throws JSONException {
        JSONObject u = reponse.getJSONObject("utilisateur");
        p.edit().putString("jeton", reponse.getString("jeton"))
                .putString("role", u.getString("role"))
                .putString("nom", u.getString("nom")).apply();
    }

    public void fermer() {
        p.edit().remove("jeton").remove("role").remove("nom").apply();
    }

    public String jeton() {
        return p.getString("jeton", "");
    }

    public boolean connecte() {
        return !jeton().isEmpty();
    }

    public boolean estAdmin() {
        return "ADMIN".equals(p.getString("role", ""));
    }

    public String serveur() {
        return p.getString("serveur", SERVEUR_DEFAUT);
    }

    public void setServeur(String url) {
        p.edit().putString("serveur", url.trim().replaceAll("/+$", "")).apply();
    }
}
