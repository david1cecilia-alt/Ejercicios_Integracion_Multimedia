package edu.pmdm.ud3.e4;

import android.util.Log;

/**
 * Envoltorio sobre {@link Log} con la etiqueta propia del ejercicio E4.
 */
public final class Registro {

    public static final String TAG = "E4";

    // Constructor privado: nadie puede hacer new Registro(). Solo se usan sus
    // métodos static.
    private Registro() {
    }

    // static = se llaman sin crear objeto: Registro.d("texto").
    // d = debug (información normal), e = error. En Logcat filtra por tag:E4.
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
