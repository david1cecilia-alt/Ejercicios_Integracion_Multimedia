package edu.pmdm.ud3.e2;

import android.animation.ObjectAnimator;
import android.content.res.AssetFileDescriptor;
import android.media.MediaPlayer;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.view.animation.LinearInterpolator;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.SeekBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * E2 · Lista de reproducción.
 * <p>
 * Nivel 1: barra de progreso y tiempo sincronizados con el MediaPlayer.
 * Nivel 2: lista circular de pistas con Anterior/Siguiente y paso automático
 * al terminar. Reto: una pista dañada ({@code pista_rota}) no cierra la app,
 * el disco gira solo mientras suena y la pista actual se conserva al girar
 * la pantalla.
 */
public class MainActivity extends AppCompatActivity {

    // Clave con la que se guarda el índice en el Bundle al girar la pantalla, y
    // cada cuánto (ms) se actualiza la barra.
    private static final String CLAVE_INDICE = "indice_actual";
    private static final int INTERVALO_MS = 250;

    // La lista de canciones (objetos Pista) y la posición de la que está sonando.
    private final List<Pista> listaPistas = new ArrayList<>();
    private int indiceActual = 0;

    // @Nullable avisa de que puede valer null (antes de crearlo o tras liberarlo).
    @Nullable
    private MediaPlayer reproductor;
    // MediaPlayer es una MÁQUINA DE ESTADOS: Idle → Initialized → Preparing →
    // Prepared → Started/Paused → Completed. Hasta que no está Prepared no se puede
    // llamar a getDuration() ni a seekTo(): por eso guardamos si ya lo está.
    // usuarioArrastrando: mientras tienes el dedo en la barra, el bucle no la mueve.
    private boolean estaPreparado = false;
    private boolean usuarioArrastrando = false;

    private ImageView imgDisco;
    private TextView txtPista, txtTiempo;
    private SeekBar seekProgreso;
    private Button btnAnterior, btnSiguiente, btnPlayPause;

    // ObjectAnimator anima una propiedad de una vista: aquí, la rotación del disco.
    private ObjectAnimator animacionDisco;

    // Handler + Runnable = un bucle en el hilo principal: el Runnable actualiza la
    // barra y el tiempo, y se vuelve a programar con postDelayed() cada 250 ms.
    private final Handler handler = new Handler(Looper.getMainLooper());
    private final Runnable actualizarProgreso = new Runnable() {
        @Override
        public void run() {
            if (reproductor != null && estaPreparado && !usuarioArrastrando) {
                int actual = reproductor.getCurrentPosition();
                seekProgreso.setProgress(actual);
                txtTiempo.setText(getString(R.string.tiempo_formato, mmss(actual), mmss(reproductor.getDuration())));
            }
            handler.postDelayed(this, INTERVALO_MS);
        }
    };

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Se llena la lista. La última es un archivo roto a propósito, para probar
        // que los errores no cierran la app.
        listaPistas.add(new Pista("Pista 1", R.raw.pista1));
        listaPistas.add(new Pista("Pista 2", R.raw.pista2));
        listaPistas.add(new Pista("Pista 3", R.raw.pista3));
        listaPistas.add(new Pista("Pista dañada", R.raw.pista_rota));

        imgDisco = findViewById(R.id.imgDisco);
        txtPista = findViewById(R.id.txtPista);
        txtTiempo = findViewById(R.id.txtTiempo);
        seekProgreso = findViewById(R.id.seekProgreso);
        btnAnterior = findViewById(R.id.btnAnterior);
        btnSiguiente = findViewById(R.id.btnSiguiente);
        btnPlayPause = findViewById(R.id.btnPlayPause);

        // Disco: gira de 0 a 360° en 4 s y se repite sin fin. LinearInterpolator =
        // velocidad constante (sin acelerar al empezar ni frenar al acabar).
        animacionDisco = ObjectAnimator.ofFloat(imgDisco, View.ROTATION, 0f, 360f);
        animacionDisco.setDuration(4000);
        animacionDisco.setRepeatCount(ObjectAnimator.INFINITE);
        animacionDisco.setInterpolator(new LinearInterpolator());

        // Barra de progreso. fromUser es true solo si la mueve el dedo (no el bucle).
        // Mientras arrastras solo cambia el texto; el salto real (seekTo) se hace al soltar.
        seekProgreso.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progreso, boolean fromUser) {
                if (fromUser) {
                    txtTiempo.setText(getString(R.string.tiempo_formato, mmss(progreso),
                            mmss(reproductor != null ? reproductor.getDuration() : 0)));
                }
            }

            @Override
            public void onStartTrackingTouch(SeekBar seekBar) {
                usuarioArrastrando = true;
            }

            @Override
            public void onStopTrackingTouch(SeekBar seekBar) {
                usuarioArrastrando = false;
                if (reproductor != null && estaPreparado) {
                    reproductor.seekTo(seekBar.getProgress());
                }
            }
        });

        btnAnterior.setOnClickListener(v -> cambiarPista(-1));
        btnSiguiente.setOnClickListener(v -> cambiarPista(+1));
        btnPlayPause.setOnClickListener(v -> alternarReproduccion());

        // savedInstanceState trae lo guardado en onSaveInstanceState si la Activity se
        // ha recreado (al girar la pantalla). La primera vez que se abre vale null.
        indiceActual = savedInstanceState != null ? savedInstanceState.getInt(CLAVE_INDICE, 0) : 0;
        // No se reproduce automáticamente al abrir la app: solo al pulsar Play,
        // o al cambiar de pista manualmente, terminar una pista o saltar un error.
        cargarPista(indiceActual, false);

        // Arranca el bucle de la barra de progreso.
        handler.post(actualizarProgreso);
    }

    // Android llama a esto antes de destruir la Activity al girar: guardamos qué
    // pista sonaba para recuperarla en onCreate.
    @Override
    protected void onSaveInstanceState(@androidx.annotation.NonNull Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putInt(CLAVE_INDICE, indiceActual);
    }

    @Override
    protected void onStop() {
        super.onStop();
        if (reproductor != null && reproductor.isPlaying()) {
            reproductor.pause();
            animacionDisco.pause();
            btnPlayPause.setText(R.string.boton_play);
        }
    }

    // Quitar el Runnable evita que el bucle siga funcionando con la Activity ya
    // destruida (sería una fuga de memoria).
    @Override
    protected void onDestroy() {
        super.onDestroy();
        handler.removeCallbacks(actualizarProgreso);
        liberarReproductor();
    }

    // ---------------------------------------------------------------
    // Carga y máquina de estados del MediaPlayer
    // ---------------------------------------------------------------

    /**
     * Prepara la pista indicada en un MediaPlayer nuevo. La preparación es
     * asíncrona (prepareAsync) para no bloquear la interfaz; cuando termina,
     * onPrepared ajusta la barra de progreso y, si se pidió, empieza a sonar.
     * Si la pista falla al abrir o al reproducirse, se avisa con un Toast y
     * se salta a la siguiente.
     *
     * @param indice   posición de la pista en la lista
     * @param autoPlay true para reproducir en cuanto esté preparada
     */
    private void cargarPista(int indice, boolean autoPlay) {
        liberarReproductor();
        estaPreparado = false;

        Pista pista = listaPistas.get(indice);
        actualizarTextoPista();

        // Estado Idle: recién creado, todavía sin archivo.
        reproductor = new MediaPlayer();
        // EVENTOS: los listeners se registran ANTES de preparar, para no perder avisos.
        // onPrepared → ya está Prepared: se puede leer la duración y reproducir.
        reproductor.setOnPreparedListener(mp -> {
            estaPreparado = true;
            seekProgreso.setMax(mp.getDuration());
            Registro.d("Pista preparada: " + pista.getTitulo() + " (" + mp.getDuration() + " ms)");
            if (autoPlay) {
                mp.start();
                animacionDisco.start();
                btnPlayPause.setText(R.string.boton_pause);
            }
        });
        // onCompletion → la pista ha llegado al final (estado Completed).
        reproductor.setOnCompletionListener(mp -> {
            Registro.d("Pista terminada: " + pista.getTitulo());
            animacionDisco.pause();
            cambiarPista(+1);
        });
        // onError → archivo dañado o formato no admitido. what y extra son los códigos
        // del error (salen en Logcat).
        reproductor.setOnErrorListener((mp, what, extra) -> {
            Registro.e("Error en " + pista.getTitulo() + " (what=" + what + ", extra=" + extra + ")");
            Toast.makeText(this, getString(R.string.error_pista, pista.getTitulo()), Toast.LENGTH_SHORT).show();
            // Devolver true indica que el error queda gestionado aquí: el framework
            // NO llamará además a onCompletion, así que saltamos nosotros a la
            // siguiente pista de forma explícita sin cerrar la app.
            handler.post(() -> cambiarPista(+1));
            return true;
        });

        // try-with-resources: lo que se abre entre paréntesis se cierra solo al salir.
        // setDataSource → estado Initialized. prepareAsync → Preparing en SEGUNDO PLANO
        // (no congela la pantalla); cuando acaba, llega onPrepared.
        try (AssetFileDescriptor afd = getResources().openRawResourceFd(pista.getResId())) {
            reproductor.setDataSource(afd.getFileDescriptor(), afd.getStartOffset(), afd.getLength());
            reproductor.prepareAsync();
        } catch (IOException e) {
            Registro.e("No se pudo abrir el archivo de " + pista.getTitulo(), e);
            Toast.makeText(this, getString(R.string.error_pista, pista.getTitulo()), Toast.LENGTH_SHORT).show();
            handler.post(() -> cambiarPista(+1));
        }
    }

    /**
     * Libera el MediaPlayer actual antes de crear otro. El reset() va en un
     * try porque puede fallar si el reproductor quedó en estado de error,
     * y aun así hay que llegar al release().
     */
    private void liberarReproductor() {
        if (reproductor != null) {
            try {
                reproductor.reset();
            } catch (Exception ignored) {
            }
            reproductor.release();
            reproductor = null;
        }
    }

    // ---------------------------------------------------------------
    // Controles
    // ---------------------------------------------------------------

    /**
     * Avanza o retrocede en la lista y carga la pista reproduciéndola. El
     * doble módulo hace la lista circular también hacia atrás: desde la
     * primera pista, -1 lleva a la última en vez de dar un índice negativo.
     *
     * @param paso +1 para la siguiente, -1 para la anterior
     */
    private void cambiarPista(int paso) {
        int tam = listaPistas.size();
        // Ejemplo con 4 pistas: índice 0 y paso -1 → ((-1 % 4) + 4) % 4 = 3 (la última).
        indiceActual = ((indiceActual + paso) % tam + tam) % tam; // lista circular
        cargarPista(indiceActual, true);
    }

    /**
     * Play/Pausa de la pista actual. Mantiene el disco sincronizado: se pausa
     * con la música y se reanuda desde el mismo ángulo en vez de empezar de 0.
     */
    private void alternarReproduccion() {
        if (reproductor == null || !estaPreparado) {
            return;
        }
        if (reproductor.isPlaying()) {
            reproductor.pause();
            animacionDisco.pause();
            btnPlayPause.setText(R.string.boton_play);
        } else {
            reproductor.start();
            if (animacionDisco.isPaused()) {
                animacionDisco.resume();
            } else {
                animacionDisco.start();
            }
            btnPlayPause.setText(R.string.boton_pause);
        }
    }

    /**
     * Muestra el número de pista, el total y el título de la pista actual.
     */
    private void actualizarTextoPista() {
        Pista pista = listaPistas.get(indiceActual);
        txtPista.setText(getString(R.string.pista_formato, indiceActual + 1, listaPistas.size(), pista.getTitulo()));
    }

    /**
     * Convierte milisegundos a texto m:ss (por ejemplo 83000 → "1:23").
     *
     * @param ms tiempo en milisegundos
     * @return tiempo formateado como minutos:segundos
     */
    private static String mmss(int ms) {
        return String.format(Locale.getDefault(), "%d:%02d", ms / 60000, ms / 1000 % 60);
    }
}
