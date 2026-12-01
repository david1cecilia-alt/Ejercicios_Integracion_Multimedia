package edu.pmdm.ud3.practica;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.view.animation.DecelerateInterpolator;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.card.MaterialCardView;

/**
 * Pantalla de menú del Diario multimedia (CE a, f).
 * <p>
 * Muestra tres tarjetas grandes (Nota de voz, Foto del día, Vídeo) que entran
 * con una animación escalonada de deslizamiento + aparición, y navega a la
 * pantalla correspondiente al tocar cada una.
 */
public class MenuActivity extends AppCompatActivity {

    private static final long DURACION_MS = 350L;
    private static final long RETARDO_ENTRE_TARJETAS_MS = 120L;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_menu);

        MaterialCardView cardNota = findViewById(R.id.cardNota);
        MaterialCardView cardFoto = findViewById(R.id.cardFoto);
        MaterialCardView cardVideo = findViewById(R.id.cardVideo);

        cardNota.setOnClickListener(v -> startActivity(new Intent(this, NotaVozActivity.class)));
        cardFoto.setOnClickListener(v -> startActivity(new Intent(this, FotoDiaActivity.class)));
        cardVideo.setOnClickListener(v -> startActivity(new Intent(this, VideoActivity.class)));

        animarEntrada(cardNota, 0);
        animarEntrada(cardFoto, 1);
        animarEntrada(cardVideo, 2);

        Registro.d("Menú mostrado");
    }

    private void animarEntrada(View vista, int posicion) {
        vista.setAlpha(0f);
        vista.setTranslationX(-200f);
        vista.animate()
                .alpha(1f)
                .translationX(0f)
                .setStartDelay(posicion * RETARDO_ENTRE_TARJETAS_MS)
                .setDuration(DURACION_MS)
                .setInterpolator(new DecelerateInterpolator())
                .start();
    }
}
