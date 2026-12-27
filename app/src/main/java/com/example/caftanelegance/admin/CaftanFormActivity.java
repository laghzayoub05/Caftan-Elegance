package com.example.caftanelegance.admin;

import android.Manifest;
import android.app.AlertDialog;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.CheckBox;
import android.widget.Spinner;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.core.content.FileProvider;

import com.example.caftanelegance.R;
import com.example.caftanelegance.data.Caftan;
import com.example.caftanelegance.ui.Donnees;
import com.example.caftanelegance.ui.Galerie;
import com.example.caftanelegance.ui.Images;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.ArrayList;
import java.util.List;

/** Ajouter ou modifier un caftan, avec photo (caméra ou galerie). */
public class CaftanFormActivity extends AdminActivity {
    private static final String[] TAILLES = {"XS", "S", "M", "L", "XL", "XXL"};
    private static final int MAX_PHOTOS = 6;
    private final List<Integer> idsCategories = new ArrayList<>();
    private final List<String> photos = new ArrayList<>();
    private String id;
    private boolean photosChargees;

    private final ActivityResultLauncher<Uri> camera = registerForActivityResult(
            new ActivityResultContracts.TakePicture(), reussi -> {
                if (reussi) charger(() -> Images.encoder(fichierPhoto()), this::ajouterPhoto);
            });

    private final ActivityResultLauncher<String> permission = registerForActivityResult(
            new ActivityResultContracts.RequestPermission(), accordee -> {
                if (accordee) prendrePhoto();
                else message("Permission caméra refusée.");
            });

    private final ActivityResultLauncher<String> galerie = registerForActivityResult(
            new ActivityResultContracts.GetMultipleContents(), uris -> {
                for (Uri uri : uris) {
                    charger(() -> {
                        try (InputStream in = getContentResolver().openInputStream(uri);
                             OutputStream out = new FileOutputStream(fichierPhoto())) {
                            byte[] tampon = new byte[8192];
                            int n;
                            while ((n = in.read(tampon)) != -1) out.write(tampon, 0, n);
                        }
                        return Images.encoder(fichierPhoto());
                    }, this::ajouterPhoto);
                }
            });

    @Override
    protected void onCreate(Bundle etat) {
        super.onCreate(etat);
        if (isFinishing()) return;
        id = getIntent().getStringExtra("caftan_id");
        ecran(R.layout.activity_caftan_form, id == null ? "Ajouter un caftan" : "Modifier le caftan");
        ((Spinner) findViewById(R.id.spnTaille)).setAdapter(
                new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, TAILLES));

        Caftan c = id == null ? null : base.trouver(Integer.parseInt(id));
        if (c != null) {
            if (etat == null) {
                ecrire(R.id.edtNom, c.nom);
                ecrire(R.id.edtDescription, c.description);
                ecrire(R.id.edtCouleur, c.couleur);
                ecrire(R.id.edtPrix, String.valueOf(c.prixJour));
                ((CheckBox) findViewById(R.id.chkDisponible)).setChecked(c.disponible);
                for (int i = 0; i < TAILLES.length; i++) {
                    if (TAILLES[i].equals(c.taille)) ((Spinner) findViewById(R.id.spnTaille)).setSelection(i);
                }
            }
        }
        photosChargees = id == null;
        if (id != null) {
            charger(() -> api("GET", "/caftans/" + id + "/photos", null), json -> {
                JSONArray liste = new JSONArray(json);
                for (int i = 0; i < liste.length(); i++) photos.add(i, liste.getString(i));
                photosChargees = true;
                afficherPhotos();
            });
            findViewById(R.id.btnSupprimer).setVisibility(View.VISIBLE);
            findViewById(R.id.btnSupprimer).setOnClickListener(v -> supprimer());
        }
        afficherPhotos();

        charger(() -> api("GET", "/categories", null), json -> {
            List<String> noms = new ArrayList<>();
            int choix = 0;
            for (JSONObject o : Donnees.objets(json)) {
                if (c != null && o.getInt("id") == c.categorieId) choix = noms.size();
                noms.add(o.getString("nom"));
                idsCategories.add(o.getInt("id"));
            }
            Spinner s = findViewById(R.id.spnCategorie);
            s.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, noms));
            s.setSelection(choix);
        });

        findViewById(R.id.btnPhoto).setOnClickListener(v -> permission.launch(Manifest.permission.CAMERA));
        findViewById(R.id.btnGalerie).setOnClickListener(v -> galerie.launch("image/*"));
        findViewById(R.id.btnValider).setOnClickListener(v -> enregistrer());
    }

    private File fichierPhoto() {
        return new File(getCacheDir(), "photo.jpg");
    }

    private void prendrePhoto() {
        camera.launch(FileProvider.getUriForFile(this, getPackageName() + ".fichiers", fichierPhoto()));
    }

    private void ajouterPhoto(String base64) {
        if (photos.size() >= MAX_PHOTOS) {
            message(MAX_PHOTOS + " photos au maximum.");
            return;
        }
        photos.add(base64);
        afficherPhotos();
    }

    private void afficherPhotos() {
        Images.afficher(findViewById(R.id.imgCaftan), photos.isEmpty() ? "" : photos.get(0));
        Galerie.remplir(findViewById(R.id.miniatures), photos, 0, this::modifierPhoto);
    }

    private void modifierPhoto(int position) {
        new AlertDialog.Builder(this).setTitle("Photo " + (position + 1))
                .setItems(new String[]{"Mettre en photo principale", "Retirer"}, (d, choix) -> {
                    String photo = photos.remove(position);
                    if (choix == 0) photos.add(0, photo);
                    afficherPhotos();
                }).show();
    }

    private void supprimer() {
        new AlertDialog.Builder(this).setTitle("Supprimer définitivement ce caftan ?")
                .setMessage("Il disparaîtra du catalogue avec ses photos.")
                .setPositiveButton("Supprimer", (d, w) -> charger(() -> {
                    api("DELETE", "/admin/caftans/" + id, null);
                    base.supprimer(Integer.parseInt(id));
                    return null;
                }, r -> {
                    message("Caftan supprimé.");
                    finish();
                }))
                .setNegativeButton("Annuler", null).show();
    }

    private void enregistrer() {
        if (!remplis(R.id.edtNom, R.id.edtCouleur, R.id.edtPrix)) return;
        if (!photosChargees) {
            message("Les photos ne sont pas encore chargées. Rouvrez cet écran.");
            return;
        }
        int categorie = ((Spinner) findViewById(R.id.spnCategorie)).getSelectedItemPosition();
        if (categorie < 0 || categorie >= idsCategories.size()) {
            message("Créez d'abord une catégorie.");
            return;
        }
        int prix;
        try {
            prix = Integer.parseInt(texte(R.id.edtPrix));
        } catch (NumberFormatException e) {
            message("Prix invalide.");
            return;
        }
        String nom = texte(R.id.edtNom);
        String description = texte(R.id.edtDescription);
        String couleur = texte(R.id.edtCouleur);
        String taille = ((Spinner) findViewById(R.id.spnTaille)).getSelectedItem().toString();
        boolean disponible = ((CheckBox) findViewById(R.id.chkDisponible)).isChecked();
        int categorieId = idsCategories.get(categorie);
        charger(() -> {
            JSONObject corps = new JSONObject().put("nom", nom).put("description", description)
                    .put("categorie_id", categorieId).put("couleur", couleur).put("taille", taille)
                    .put("prix_jour", prix).put("disponible", disponible)
                    .put("photos", new JSONArray(photos));
            String reponse = id == null ? api("POST", "/admin/caftans", corps)
                    : api("PUT", "/admin/caftans/" + id, corps);
            base.enregistrer(Caftan.depuisJson(new JSONObject(reponse)));
            return reponse;
        }, r -> {
            message("Caftan enregistré.");
            finish();
        });
    }
}
