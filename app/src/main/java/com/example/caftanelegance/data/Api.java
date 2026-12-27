package com.example.caftanelegance.data;

import org.json.JSONException;
import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;

/** Appels à l'API REST. À utiliser uniquement dans un thread secondaire. */
public final class Api {

    /** Erreur renvoyée par le serveur, avec son code HTTP. */
    public static class Erreur extends IOException {
        public final int code;

        public Erreur(int code, String message) {
            super(message);
            this.code = code;
        }
    }

    private Api() { }

    public static String appeler(String serveur, String methode, String chemin,
                                 JSONObject corps, String jeton) throws IOException {
        HttpURLConnection c = (HttpURLConnection) new URL(serveur + chemin).openConnection();
        try {
            c.setRequestMethod(methode);
            c.setConnectTimeout(8000);
            c.setReadTimeout(15000);
            c.setRequestProperty("Accept", "application/json");
            if (!jeton.isEmpty()) c.setRequestProperty("Authorization", "Bearer " + jeton);
            if (corps != null) {
                c.setDoOutput(true);
                c.setRequestProperty("Content-Type", "application/json; charset=utf-8");
                try (OutputStream out = c.getOutputStream()) {
                    out.write(corps.toString().getBytes("UTF-8"));
                }
            }
            int code = c.getResponseCode();
            String texte = lire(code < 400 ? c.getInputStream() : c.getErrorStream());
            if (code >= 400) throw new Erreur(code, message(texte));
            return texte;
        } finally {
            c.disconnect();
        }
    }

    private static String lire(InputStream in) throws IOException {
        if (in == null) return "";
        try (InputStream flux = in) {
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            byte[] tampon = new byte[8192];
            int n;
            while ((n = flux.read(tampon)) != -1) out.write(tampon, 0, n);
            return out.toString("UTF-8");
        }
    }

    private static String message(String texte) {
        try {
            Object detail = new JSONObject(texte).get("detail");
            if (detail instanceof String) return (String) detail;
        } catch (JSONException ignore) {
            // réponse non JSON : message générique
        }
        return "Vérifiez les informations saisies.";
    }
}
