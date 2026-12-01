package edu.pmdm.ud3.e5;

import android.util.Log;

/**
 * Envoltorio sobre {@link Log} con la etiqueta propia del ejercicio E5.
 */
public final class Registro {

    public static final String TAG = "E5";

    private Registro() {
    }

    public static void d(String mensaje) {
        Log.d(TAG, mensaje);
    }

    public static void e(String mensaje) {
        Log.e(TAG, mensaje);
    }

    public static void e(String mensaje, Throwable error) {
        Log.e(TAG, mensaje, error);
    }
}
