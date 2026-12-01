package edu.pmdm.ud3.practica;

import android.util.Log;

/**
 * Envoltorio sobre {@link Log} que centraliza la etiqueta de depuración de
 * toda la práctica (CE h: una única etiqueta propia, "DIARIO", para poder
 * filtrar Logcat durante la prueba completa: grabar, escuchar, foto, vídeo).
 */
public final class Registro {

    public static final String TAG = "DIARIO";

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
