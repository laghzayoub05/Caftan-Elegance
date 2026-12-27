package com.example.caftanelegance.ui;

import android.app.AlertDialog;
import android.content.Intent;
import android.content.IntentFilter;
import android.net.ConnectivityManager;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.PopupMenu;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.caftanelegance.MainActivity;
import com.example.caftanelegance.R;
import com.example.caftanelegance.admin.DashboardActivity;
import com.example.caftanelegance.cliente.CatalogueActivity;
import com.example.caftanelegance.cliente.LoginActivity;
import com.example.caftanelegance.cliente.MesReservationsActivity;
import com.example.caftanelegance.cliente.ProfilActivity;
import com.example.caftanelegance.data.Api;
import com.example.caftanelegance.data.BaseLocale;
import com.example.caftanelegance.data.Session;

import org.json.JSONObject;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Ce que tous les écrans partagent : en-tête et menu, marges système, ProgressBar,
 * thread secondaire, gestion des erreurs et détection de la connexion.
 */
public abstract class BaseActivity extends AppCompatActivity {

    /** Travail exécuté hors de l'interface. */
    public interface Tache<T> {
        T executer() throws Exception;
    }

    /** Suite exécutée sur le thread de l'interface. */
    public interface Succes<T> {
        void recevoir(T resultat) throws Exception;
    }

    private final ExecutorService fil = Executors.newSingleThreadExecutor();
    private final Handler ui = new Handler(Looper.getMainLooper());
    private ConnexionReceiver receiver;
    private int enCours;
    protected Session session;
    protected BaseLocale base;

    @Override
    protected void onCreate(Bundle etat) {
        super.onCreate(etat);
        session = new Session(this);
        base = new BaseLocale(this);
    }

    protected void ecran(int layout, String titre) {
        WindowCompat.enableEdgeToEdge(getWindow());
        setContentView(R.layout.activity_base);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.racine), (v, insets) -> {
            Insets i = insets.getInsets(WindowInsetsCompat.Type.systemBars() | WindowInsetsCompat.Type.ime());
            v.setPadding(i.left, i.top, i.right, i.bottom);
            return insets;
        });
        getLayoutInflater().inflate(layout, (FrameLayout) findViewById(R.id.contenu), true);
        ((TextView) findViewById(R.id.txtEntete)).setText(titre);
        findViewById(R.id.btnBack).setOnClickListener(v -> finish());
        findViewById(R.id.btnMenu).setOnClickListener(this::menu);
    }

    protected void menu(View ancre) {
        PopupMenu m = new PopupMenu(this, ancre);
        m.getMenuInflater().inflate(R.menu.menu_principal, m.getMenu());
        boolean connecte = session.connecte();
        boolean admin = session.estAdmin();
        m.getMenu().findItem(R.id.menuReservations).setVisible(connecte && !admin);
        m.getMenu().findItem(R.id.menuProfil).setVisible(connecte);
        m.getMenu().findItem(R.id.menuAdmin).setVisible(admin);
        m.getMenu().findItem(R.id.menuConnexion).setVisible(!connecte);
        m.getMenu().findItem(R.id.menuDeconnexion).setVisible(connecte);
        m.setOnMenuItemClickListener(item -> {
            int id = item.getItemId();
            if (id == R.id.menuCatalogue) ouvrir(CatalogueActivity.class);
            else if (id == R.id.menuReservations) ouvrir(MesReservationsActivity.class);
            else if (id == R.id.menuProfil) ouvrir(ProfilActivity.class);
            else if (id == R.id.menuAdmin) ouvrir(DashboardActivity.class);
            else if (id == R.id.menuConnexion) ouvrir(LoginActivity.class);
            else if (id == R.id.menuDeconnexion) deconnecter();
            else if (id == R.id.menuServeur) choisirServeur();
            return true;
        });
        m.show();
    }

    protected void ouvrir(Class<?> ecran) {
        startActivity(new Intent(this, ecran));
    }

    /** Revient à l'accueil en vidant la pile des écrans. */
    protected void retourAccueil() {
        startActivity(new Intent(this, MainActivity.class)
                .addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK));
        finish();
    }

    protected void deconnecter() {
        String serveur = session.serveur();
        String jeton = session.jeton();
        session.fermer();
        fil.execute(() -> {
            try {
                Api.appeler(serveur, "POST", "/auth/deconnexion", null, jeton);
            } catch (Exception ignore) {
                // le jeton expirera de toute façon
            }
        });
        retourAccueil();
    }

    protected void choisirServeur() {
        EditText champ = new EditText(this);
        champ.setText(session.serveur());
        new AlertDialog.Builder(this).setTitle("Adresse du serveur").setView(champ)
                .setPositiveButton("Enregistrer", (d, w) -> session.setServeur(champ.getText().toString()))
                .setNegativeButton("Fermer", null).show();
    }

    public String api(String methode, String chemin, JSONObject corps) throws Exception {
        return Api.appeler(session.serveur(), methode, chemin, corps, session.jeton());
    }

    protected <T> void charger(Tache<T> tache, Succes<T> succes) {
        charger(tache, succes, null);
    }

    /** Lance la tâche dans un thread secondaire avec un indicateur de chargement. */
    protected <T> void charger(Tache<T> tache, Succes<T> succes, Runnable echec) {
        progression(1);
        fil.execute(() -> {
            try {
                T resultat = tache.executer();
                ui.post(() -> {
                    if (isFinishing() || isDestroyed()) return;
                    progression(-1);
                    try {
                        succes.recevoir(resultat);
                    } catch (Exception e) {
                        erreur(e);
                    }
                });
            } catch (Exception e) {
                ui.post(() -> {
                    if (isFinishing() || isDestroyed()) return;
                    progression(-1);
                    erreur(e);
                    if (echec != null) echec.run();
                });
            }
        });
    }

    private void progression(int pas) {
        enCours += pas;
        View barre = findViewById(R.id.progression);
        if (barre != null) barre.setVisibility(enCours > 0 ? View.VISIBLE : View.GONE);
    }

    private void erreur(Exception e) {
        if (e instanceof Api.Erreur) {
            message(e.getMessage());
            if (((Api.Erreur) e).code == 401 && session.connecte()) {
                session.fermer();
                ouvrir(LoginActivity.class);
                finish();
            }
        } else {
            message("Serveur injoignable : " + session.serveur()
                    + "\nVérifiez qu'il est lancé et l'adresse (menu ⋮ ou Paramètres).");
        }
    }

    protected void message(String texte) {
        Toast.makeText(this, texte, Toast.LENGTH_LONG).show();
    }

    protected String texte(int id) {
        return ((TextView) findViewById(id)).getText().toString().trim();
    }

    protected void ecrire(int id, String valeur) {
        ((TextView) findViewById(id)).setText(valeur);
    }

    /** Signale le premier champ vide. */
    protected boolean remplis(int... ids) {
        for (int id : ids) {
            if (texte(id).isEmpty()) {
                EditText champ = findViewById(id);
                champ.setError("Champ obligatoire");
                champ.requestFocus();
                return false;
            }
        }
        return true;
    }

    @Override
    @SuppressWarnings("deprecation")
    protected void onStart() {
        super.onStart();
        View bandeau = findViewById(R.id.bandeauHorsLigne);
        if (bandeau != null) {
            receiver = new ConnexionReceiver(bandeau);
            registerReceiver(receiver, new IntentFilter(ConnectivityManager.CONNECTIVITY_ACTION));
        }
    }

    @Override
    protected void onStop() {
        if (receiver != null) {
            unregisterReceiver(receiver);
            receiver = null;
        }
        super.onStop();
    }

    @Override
    protected void onDestroy() {
        fil.shutdown();
        super.onDestroy();
    }
}
