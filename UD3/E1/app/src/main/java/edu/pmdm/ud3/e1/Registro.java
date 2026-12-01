package edu.pmdm.ud3.e1;

import android.util.Log;

/**
 * Envoltorio sobre {@link Log} que centraliza la etiqueta de depuración del
 * ejercicio (CE h: usar Logcat con una etiqueta propia para entender qué pasa).
 */
public final class Registro {

    public static final String TAG = "E1";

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
