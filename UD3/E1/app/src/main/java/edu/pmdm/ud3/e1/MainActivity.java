package edu.pmdm.ud3.e1;

import android.media.AudioAttributes;
import android.media.MediaPlayer;
import android.media.SoundPool;
import android.os.Bundle;
import android.widget.Button;
import android.widget.CompoundButton;
import android.widget.SeekBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.switchmaterial.SwitchMaterial;

/**
 * E1 · Botonera de sonidos.
 * <p>
 * Nivel 1: tres efectos cortos con un único {@link SoundPool} que se pueden
 * solapar. Nivel 2: música de fondo en bucle con {@link MediaPlayer} y una
 * SeekBar de volumen. Reto: segunda SeekBar de velocidad de los efectos,
 * interruptor de silencio y ciclo de vida del SoundPool atado a
 * onStart()/onStop().
 */
public class MainActivity extends AppCompatActivity {

    private static final int MAX_STREAMS = 4;

    private SoundPool soundPool;
    private int idBeep = 0;
    private int idBoing = 0;
    private int idTambor = 0;
    private boolean sonidosCargados = false;
    private int sonidosPendientes = 0;

    private MediaPlayer musica;
    private boolean musicaSonando = false;

    private float volumenMusica = 0.7f;
    private float velocidadEfectos = 1.0f;
    private boolean enSilencio = false;

    private Button btnBeep, btnBoing, btnTambor, btnPlayPause;
    private TextView txtEstadoCarga, txtVolumen, txtVelocidad;
    private SeekBar seekVolumen, seekVelocidad;
    private SwitchMaterial switchSilencio;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        btnBeep = findViewById(R.id.btnBeep);
        btnBoing = findViewById(R.id.btnBoing);
        btnTambor = findViewById(R.id.btnTambor);
        btnPlayPause = findViewById(R.id.btnPlayPause);
        txtEstadoCarga = findViewById(R.id.txtEstadoCarga);
        txtVolumen = findViewById(R.id.txtVolumen);
        txtVelocidad = findViewById(R.id.txtVelocidad);
        seekVolumen = findViewById(R.id.seekVolumen);
        seekVelocidad = findViewById(R.id.seekVelocidad);
        switchSilencio = findViewById(R.id.switchSilencio);

        btnBeep.setOnClickListener(v -> reproducirEfecto(idBeep));
        btnBoing.setOnClickListener(v -> reproducirEfecto(idBoing));
        btnTambor.setOnClickListener(v -> reproducirEfecto(idTambor));
        btnPlayPause.setOnClickListener(v -> alternarMusica());

        seekVolumen.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progreso, boolean fromUser) {
                volumenMusica = progreso / 100f;
                txtVolumen.setText(getString(R.string.volumen_formato, progreso));
                aplicarVolumenMusica();
            }

            @Override
            public void onStartTrackingTouch(SeekBar seekBar) {
            }

            @Override
            public void onStopTrackingTouch(SeekBar seekBar) {
            }
        });

        seekVelocidad.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progreso, boolean fromUser) {
                // Rango 0 a 150 en la barra equivale a 0.5x a 2.0x de velocidad.
                velocidadEfectos = 0.5f + progreso / 100f;
                txtVelocidad.setText(getString(R.string.velocidad_formato, velocidadEfectos));
            }

            @Override
            public void onStartTrackingTouch(SeekBar seekBar) {
            }

            @Override
            public void onStopTrackingTouch(SeekBar seekBar) {
            }
        });

        switchSilencio.setOnCheckedChangeListener((CompoundButton buttonView, boolean isChecked) -> {
            enSilencio = isChecked;
            aplicarVolumenMusica();
            Registro.d("Silencio = " + enSilencio);
        });

        txtVolumen.setText(getString(R.string.volumen_formato, 70));
        txtVelocidad.setText(getString(R.string.velocidad_formato, 1.0f));

        crearMediaPlayer();
    }

    @Override
    protected void onStart() {
        super.onStart();
        inicializarSoundPool();
        Registro.d("onStart: SoundPool creado");
    }

    @Override
    protected void onStop() {
        super.onStop();
        liberarSoundPool();
        if (musica != null && musicaSonando) {
            musica.pause();
            musicaSonando = false;
            btnPlayPause.setText(R.string.boton_play);
        }
        Registro.d("onStop: SoundPool liberado");
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (musica != null) {
            musica.release();
            musica = null;
        }
    }

    // ---------------------------------------------------------------
    // SoundPool: efectos cortos
    // ---------------------------------------------------------------

    /**
     * Crea el SoundPool y empieza a cargar los tres efectos. La carga es
     * asíncrona: hasta que no terminan los tres (onLoadComplete) no se marcan
     * como listos y los botones avisan de que aún se están cargando.
     */
    private void inicializarSoundPool() {
        sonidosCargados = false;
        sonidosPendientes = 3;
        txtEstadoCarga.setText(R.string.cargando_sonidos);

        AudioAttributes attrs = new AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_GAME)
                .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                .build();

        // setMaxStreams(4) permite hasta 4 sonidos simultáneos: si pulsas los tres
        // botones muy seguido, SoundPool no corta el anterior, los mezcla y los
        // deja sonar solapados hasta ese límite. Si se supera, se detiene el de
        // menor prioridad para dejar sitio al nuevo.
        soundPool = new SoundPool.Builder()
                .setMaxStreams(MAX_STREAMS)
                .setAudioAttributes(attrs)
                .build();

        soundPool.setOnLoadCompleteListener((pool, sampleId, status) -> {
            sonidosPendientes--;
            if (status != 0) {
                Registro.e("Error al cargar el sonido " + sampleId);
            }
            if (sonidosPendientes <= 0) {
                sonidosCargados = true;
                txtEstadoCarga.setText(R.string.sonidos_listos);
                Registro.d("Todos los efectos cargados");
            }
        });

        idBeep = soundPool.load(this, R.raw.efecto_beep, 1);
        idBoing = soundPool.load(this, R.raw.efecto_boing, 1);
        idTambor = soundPool.load(this, R.raw.efecto_tambor, 1);
    }

    /**
     * Libera el SoundPool y la memoria de los efectos. Se llama en onStop()
     * para no ocupar recursos de audio mientras la app no está visible.
     */
    private void liberarSoundPool() {
        if (soundPool != null) {
            soundPool.release();
            soundPool = null;
        }
        sonidosCargados = false;
    }

    /**
     * Reproduce un efecto con la velocidad elegida en la barra. Si el modo
     * silencio está activo se reproduce con volumen 0 en vez de no llamar a
     * play(), así el comportamiento del resto de la app no cambia.
     *
     * @param idSonido identificador devuelto por {@link SoundPool#load}
     */
    private void reproducirEfecto(int idSonido) {
        if (soundPool == null || !sonidosCargados) {
            Toast.makeText(this, R.string.cargando_sonidos, Toast.LENGTH_SHORT).show();
            return;
        }
        float volumen = enSilencio ? 0f : 1f;
        // play(id, volumenIzq, volumenDer, prioridad, repeticiones, velocidad)
        soundPool.play(idSonido, volumen, volumen, 1, 0, velocidadEfectos);
    }

    // ---------------------------------------------------------------
    // MediaPlayer: música de fondo
    // ---------------------------------------------------------------

    /**
     * Crea el MediaPlayer de la música de fondo en bucle.
     * MediaPlayer.create() devuelve null si no puede abrir el recurso; en ese
     * caso setLooping() lanza NullPointerException, se captura y se registra
     * en Logcat, y la música queda desactivada sin cerrar la app.
     */
    private void crearMediaPlayer() {
        try {
            musica = MediaPlayer.create(this, R.raw.pista2);
            musica.setLooping(true);
            aplicarVolumenMusica();
        } catch (Exception e) {
            Registro.e("No se pudo crear el MediaPlayer de música", e);
        }
    }

    /**
     * Alterna entre reproducir y pausar la música de fondo y actualiza el
     * texto del botón.
     */
    private void alternarMusica() {
        if (musica == null) {
            return;
        }
        if (musicaSonando) {
            musica.pause();
            btnPlayPause.setText(R.string.boton_play);
        } else {
            musica.start();
            btnPlayPause.setText(R.string.boton_pause);
        }
        musicaSonando = !musicaSonando;
    }

    /**
     * Aplica a la música el volumen de la barra, o 0 si está en silencio.
     */
    private void aplicarVolumenMusica() {
        if (musica == null) {
            return;
        }
        float v = enSilencio ? 0f : volumenMusica;
        musica.setVolume(v, v);
    }
}
