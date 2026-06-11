package com.example.mangaswap;

import android.graphics.Bitmap;
import android.graphics.BitmapFactory;

public class ImageUtils {

    // Décode une image depuis un chemin en la réduisant (évite les plantages mémoire)
    public static Bitmap decoder(String chemin, int tailleMax) {
        if (chemin == null || chemin.isEmpty()) return null;
        try {
            BitmapFactory.Options options = new BitmapFactory.Options();
            options.inJustDecodeBounds = true;
            BitmapFactory.decodeFile(chemin, options);

            int scale = 1;
            while (options.outWidth / scale > tailleMax
                    || options.outHeight / scale > tailleMax) {
                scale *= 2;
            }

            options.inJustDecodeBounds = false;
            options.inSampleSize = scale;
            return BitmapFactory.decodeFile(chemin, options);
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }
}