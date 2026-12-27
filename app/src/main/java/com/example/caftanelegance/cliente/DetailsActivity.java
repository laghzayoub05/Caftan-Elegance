package com.example.caftanelegance.cliente;

import android.app.Dialog;
import android.content.ClipData;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.util.Base64;
import android.widget.Button;
import android.widget.ImageView;

import androidx.core.content.FileProvider;

import com.example.caftanelegance.R;
import com.example.caftanelegance.data.Caftan;
import com.example.caftanelegance.ui.BaseActivity;
import com.example.caftanelegance.ui.Donnees;
import com.example.caftanelegance.ui.Galerie;
import com.example.caftanelegance.ui.Images;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class DetailsActivity extends BaseActivity {
    private Caftan caftan;
    private final List<String> photos = new ArrayList<>();
    private int choisie;

    @Override
    protected void onCreate(Bundle etat) {
        super.onCreate(etat);
        ecran(R.layout.activity_details, "Détails");
        String id = getIntent().getStringExtra("caftan_id");
        caftan = id == null ? null : base.trouver(Integer.parseInt(id));
        if (caftan == null) {
            finish();
            return;
        }
        photos.add(caftan.photo); // copie locale, en attendant la galerie
        montrer(0);
        findViewById(R.id.imgCaftan).setOnClickListener(v -> pleinEcran());
        charger(() -> api("GET", "/caftans/" + caftan.id + "/photos", null), json -> {
            JSONArray liste = new JSONArray(json);
            if (liste.length() == 0) return;
            photos.clear();
            for (int i = 0; i < liste.length(); i++) photos.add(liste.getString(i));
            montrer(0);
        });
        ecrire(R.id.txtNom, caftan.nom);
        ecrire(R.id.txtInfos, caftan.categorie + " · " + caftan.couleur + " · Taille " + caftan.taille);
        ecrire(R.id.txtPrix, caftan.prixJour + " DH / jour");
        ecrire(R.id.txtDescription, caftan.description);

        Button reserver = findViewById(R.id.btnReserver);
        reserver.setEnabled(caftan.disponible);
        if (!caftan.disponible) reserver.setText(R.string.indisponible);
        reserver.setOnClickListener(v -> {
            if (!session.connecte()) {
                message("Connectez-vous pour réserver.");
                ouvrir(LoginActivity.class);
            } else if (session.estAdmin()) {
                message("La réservation se fait avec un compte cliente.");
            } else {
                startActivity(new Intent(this, DatesActivity.class)
                        .putExtra("caftan_id", id).putExtra("nom", caftan.nom));
            }
        });
        findViewById(R.id.btnPartager).setOnClickListener(v -> partager());
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (caftan == null) return;
        charger(() -> api("GET", "/caftans/" + caftan.id + "/periodes", null), json -> {
            List<JSONObject> periodes = Donnees.objets(json);
            StringBuilder s = new StringBuilder(periodes.isEmpty()
                    ? "Aucune réservation à venir." : "Périodes déjà réservées :");
            for (JSONObject p : periodes) {
                s.append("\n• ").append(p.getString("date_debut")).append(" au ").append(p.getString("date_fin"));
            }
            ecrire(R.id.txtPeriodes, s.toString());
        });
    }

    private void montrer(int position) {
        choisie = position;
        Images.afficher(findViewById(R.id.imgCaftan), photos.get(position));
        if (photos.size() > 1) Galerie.remplir(findViewById(R.id.miniatures), photos, position, this::montrer);
    }

    /** Affiche la photo choisie en grand ; toucher pour fermer. */
    private void pleinEcran() {
        Dialog d = new Dialog(this, android.R.style.Theme_Black_NoTitleBar_Fullscreen);
        ImageView vue = new ImageView(this);
        Images.afficher(vue, photos.get(choisie));
        vue.setOnClickListener(v -> d.dismiss());
        d.setContentView(vue);
        d.show();
    }

    /** Intent implicite : l'utilisatrice choisit l'application de partage. */
    private void partager() {
        Intent envoi = new Intent(Intent.ACTION_SEND).setType("text/plain")
                .putExtra(Intent.EXTRA_TEXT, "Découvrez le " + caftan.nom + " (" + caftan.couleur
                        + ", taille " + caftan.taille + ") à " + caftan.prixJour
                        + " DH / jour chez Caftan Élégance.");
        if (!caftan.photo.isEmpty()) {
            File fichier = new File(getCacheDir(), "partage.jpg");
            try (FileOutputStream out = new FileOutputStream(fichier)) {
                out.write(Base64.decode(caftan.photo, Base64.DEFAULT));
                Uri uri = FileProvider.getUriForFile(this, getPackageName() + ".fichiers", fichier);
                envoi.setType("image/jpeg").putExtra(Intent.EXTRA_STREAM, uri)
                        .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
                envoi.setClipData(ClipData.newRawUri("", uri));
            } catch (IOException e) {
                message("Photo non jointe.");
            }
        }
        startActivity(Intent.createChooser(envoi, "Partager ce caftan"));
    }
}
