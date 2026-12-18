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

    // SoundPool = para efectos cortos. Guarda los sonidos en memoria ya decodificados
    // (listos para sonar), por eso suenan al instante y se pueden solapar.
    private SoundPool soundPool;
    // load() devuelve un ID por cada sonido: es el que se pasa después a play().
    private int idBeep = 0;
    private int idBoing = 0;
    private int idTambor = 0;
    // load() es asíncrono (carga en segundo plano). Con estas dos variables sabemos
    // cuándo han terminado de cargar los tres sonidos.
    private boolean sonidosCargados = false;
    private int sonidosPendientes = 0;

    // MediaPlayer = para audio largo. No mete todo el archivo en memoria: lo va
    // leyendo mientras suena (streaming).
    private MediaPlayer musica;
    private boolean musicaSonando = false;

    // Estado de los controles: volumen (0 a 1), velocidad (0.5 a 2.0) y silencio.
    private float volumenMusica = 0.7f;
    private float velocidadEfectos = 1.0f;
    private boolean enSilencio = false;

    // Vistas de la pantalla.
    private Button btnBeep, btnBoing, btnTambor, btnPlayPause;
    private TextView txtEstadoCarga, txtVolumen, txtVelocidad;
    private SeekBar seekVolumen, seekVelocidad;
    private SwitchMaterial switchSilencio;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // 1) Enlazar cada variable con su vista del XML. R.id.x viene de la clase R,
        //    que Android genera sola con un ID para cada recurso.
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

        // 2) Qué pasa al pulsar cada botón. "v -> ..." es una lambda: una función
        //    corta sin nombre que se ejecuta al hacer clic.
        btnBeep.setOnClickListener(v -> reproducirEfecto(idBeep));
        btnBoing.setOnClickListener(v -> reproducirEfecto(idBoing));
        btnTambor.setOnClickListener(v -> reproducirEfecto(idTambor));
        btnPlayPause.setOnClickListener(v -> alternarMusica());

        // 3) Barra de volumen: va de 0 a 100 y MediaPlayer espera de 0 a 1, por eso / 100.
        //    onStartTrackingTouch y onStopTrackingTouch hay que escribirlos (los exige la
        //    interfaz) aunque aquí no hagan nada.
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

        // 4) Barra de velocidad: 0..150 se convierte en 0.5x..2.0x.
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

        // 5) Interruptor de silencio: isChecked es true cuando está encendido.
        switchSilencio.setOnCheckedChangeListener((CompoundButton buttonView, boolean isChecked) -> {
            enSilencio = isChecked;
            aplicarVolumenMusica();
            Registro.d("Silencio = " + enSilencio);
        });

        // Textos iniciales. getString(R.string.x, valor) rellena el %d o %.1f que hay
        // en strings.xml.
        txtVolumen.setText(getString(R.string.volumen_formato, 70));
        txtVelocidad.setText(getString(R.string.velocidad_formato, 1.0f));

        // La música se crea una sola vez (en onCreate); los efectos, en onStart.
        crearMediaPlayer();
    }

    // ---------------------------------------------------------------
    // Ciclo de vida
    // onStart = la pantalla se hace visible → se crea el SoundPool.
    // onStop  = deja de verse (sales, cambias de app) → se libera.
    // Así no ocupamos memoria de audio mientras la app está en segundo plano.
    // ---------------------------------------------------------------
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

    // onDestroy = la Activity se destruye del todo → liberamos también la música.
    // release() suelta la memoria nativa del reproductor; después ya no sirve.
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

        // AudioAttributes le dice al sistema qué tipo de sonido es (efecto de juego),
        // para que lo trate como tal (volumen que usa, prioridad...).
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

        // Este listener se llama UNA VEZ POR CADA SONIDO cuando termina de cargar.
        // status == 0 significa que ha cargado bien.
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

        // load(contexto, recurso, prioridad): empieza la carga en segundo plano y
        // devuelve el ID al momento, sin esperar a que termine.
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
            // create() hace de golpe setDataSource + prepare(): devuelve el reproductor ya
            // preparado para sonar (o null si no puede abrir el archivo).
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
