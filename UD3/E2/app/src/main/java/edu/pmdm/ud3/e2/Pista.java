package edu.pmdm.ud3.e2;

/**
 * Representa una pista de la lista de reproducción: su título visible y el
 * recurso {@code res/raw} que contiene el audio.
 */
public class Pista {

    // final = se asignan una vez en el constructor y ya no cambian (objeto inmutable).
    private final String titulo;
    private final int resId;

    public Pista(String titulo, int resId) {
        this.titulo = titulo;
        this.resId = resId;
    }

    // Getters: la única forma de leer los atributos desde fuera, porque son private
    // (encapsulación).
    public String getTitulo() {
        return titulo;
    }

    public int getResId() {
        return resId;
    }
}
