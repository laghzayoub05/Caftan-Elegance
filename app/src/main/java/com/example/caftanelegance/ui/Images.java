package com.example.caftanelegance.ui;

import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Matrix;
import android.media.ExifInterface;
import android.util.Base64;
import android.widget.ImageView;

import com.example.caftanelegance.R;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;

/** Conversion des photos entre fichier, Base64 et ImageView. */
public final class Images {
    private static final int COTE_MAX = 800;

    private Images() { }

    public static void afficher(ImageView vue, String base64) {
        if (base64.isEmpty()) {
            vue.setImageResource(R.drawable.ic_caftan);
            return;
        }
        byte[] octets = Base64.decode(base64, Base64.DEFAULT);
        vue.setImageBitmap(BitmapFactory.decodeByteArray(octets, 0, octets.length));
    }

    /** Réduit la photo, corrige son orientation et la compresse en JPEG Base64. */
    public static String encoder(File fichier) throws IOException {
        BitmapFactory.Options o = new BitmapFactory.Options();
        o.inJustDecodeBounds = true;
        BitmapFactory.decodeFile(fichier.getPath(), o);
        o.inSampleSize = 1;
        while (Math.max(o.outWidth, o.outHeight) / (o.inSampleSize * 2) >= COTE_MAX) o.inSampleSize *= 2;
        o.inJustDecodeBounds = false;
        Bitmap image = BitmapFactory.decodeFile(fichier.getPath(), o);
        if (image == null) throw new IOException("Image illisible.");

        int sens = new ExifInterface(fichier.getPath()).getAttributeInt(
                ExifInterface.TAG_ORIENTATION, ExifInterface.ORIENTATION_NORMAL);
        Matrix m = new Matrix();
        float echelle = Math.min(1f, (float) COTE_MAX / Math.max(image.getWidth(), image.getHeight()));
        m.postScale(echelle, echelle);
        if (sens == ExifInterface.ORIENTATION_ROTATE_90) m.postRotate(90);
        if (sens == ExifInterface.ORIENTATION_ROTATE_180) m.postRotate(180);
        if (sens == ExifInterface.ORIENTATION_ROTATE_270) m.postRotate(270);
        image = Bitmap.createBitmap(image, 0, 0, image.getWidth(), image.getHeight(), m, true);

        ByteArrayOutputStream out = new ByteArrayOutputStream();
        image.compress(Bitmap.CompressFormat.JPEG, 75, out);
        return Base64.encodeToString(out.toByteArray(), Base64.NO_WRAP);
    }
}
