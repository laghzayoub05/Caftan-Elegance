package com.example.caftanelegance.ui;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.net.ConnectivityManager;
import android.net.NetworkInfo;
import android.view.View;

/** Affiche un bandeau quand le téléphone perd la connexion. */
public class ConnexionReceiver extends BroadcastReceiver {
    private final View bandeau;

    public ConnexionReceiver(View bandeau) {
        this.bandeau = bandeau;
    }

    @Override
    @SuppressWarnings("deprecation")
    public void onReceive(Context contexte, Intent intent) {
        ConnectivityManager cm = (ConnectivityManager) contexte.getSystemService(Context.CONNECTIVITY_SERVICE);
        NetworkInfo reseau = cm.getActiveNetworkInfo();
        bandeau.setVisibility(reseau != null && reseau.isConnected() ? View.GONE : View.VISIBLE);
    }
}
