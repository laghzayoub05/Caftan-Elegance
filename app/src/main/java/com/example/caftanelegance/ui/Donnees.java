package com.example.caftanelegance.ui;

import com.example.caftanelegance.data.Caftan;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;

/** Traitement des réponses JSON. */
public final class Donnees {
    private Donnees() { }

    public static List<Caftan> caftans(String json) throws JSONException {
        List<Caftan> liste = new ArrayList<>();
        for (JSONObject o : objets(json)) liste.add(Caftan.depuisJson(o));
        return liste;
    }

    public static List<JSONObject> objets(String json) throws JSONException {
        JSONArray tableau = new JSONArray(json);
        List<JSONObject> liste = new ArrayList<>();
        for (int i = 0; i < tableau.length(); i++) liste.add(tableau.getJSONObject(i));
        return liste;
    }

    public static String statut(String code) {
        switch (code) {
            case "CONFIRMEE": return "Confirmée";
            case "ANNULEE": return "Annulée";
            case "ANNULATION_DEMANDEE": return "Annulation en attente de validation";
            default: return code;
        }
    }
}
