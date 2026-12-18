package edu.pmdm.ud3.e4;

import android.Manifest;
import android.content.pm.PackageManager;
import android.media.MediaPlayer;
import android.media.MediaRecorder;
import android.os.Build;
import android.os.Bundle;
import android.os.Environment;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.widget.Button;
import android.widget.Chronometer;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import java.io.File;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

/**
 * E4 · Grabadora de notas de voz.
 * <p>
 * Nivel 1: pide el permiso RECORD_AUDIO siguiendo el patrón recomendado
 * (directo la primera vez, con explicación si ya se denegó una vez, y sin
 * cerrar la app si se deniega). Nivel 2: graba con {@link MediaRecorder} en
 * un archivo {@code nota_AAAAMMDD_HHMMSS.m4a} y permite escuchar la última
 * nota. Reto: cronómetro y medidor de nivel mientras graba, descarta
 * grabaciones de menos de un segundo, y para la grabación si la app pasa a
 * segundo plano.
 */
public class MainActivity extends AppCompatActivity {

    // Duración mínima válida y cada cuánto se actualiza el medidor.
    // La L de 1000L indica que el número es un long.
    private static final long DURACION_MINIMA_MS = 1000L;
    private static final int INTERVALO_NIVEL_MS = 100;

    private TextView txtEstado, txtInfoArchivo;
    private Button btnGrabar, btnEscuchar;
    private Chronometer cronometro;
    private ProgressBar barraNivel;

    // MediaRecorder graba audio. También es una máquina de estados y el orden de
    // configuración es obligatorio (lo verás en iniciarGrabacion).
    @Nullable
    private MediaRecorder grabador;
    private boolean grabando = false;
    private long inicioGrabacionMs = 0L;

    // File apunta al archivo de la última nota, para escucharla o borrarla.
    @Nullable
    private File ultimaNota;

    @Nullable
    private MediaPlayer reproductor;

    // Bucle con Handler: cada 100 ms lee el nivel del micrófono
    // (getMaxAmplitude(), de 0 a 32767) y lo pone en la barra.
    private final Handler handler = new Handler(Looper.getMainLooper());
    private final Runnable actualizarNivel = new Runnable() {
        @Override
        public void run() {
            if (grabando && grabador != null) {
                try {
                    barraNivel.setProgress(grabador.getMaxAmplitude());
                } catch (IllegalStateException ignored) {
                    // El grabador pudo detenerse justo entre comprobaciones.
                }
                handler.postDelayed(this, INTERVALO_NIVEL_MS);
            }
        }
    };

    // Forma moderna de pedir permisos: se registra un "lanzador" y la respuesta
    // (concedido = true/false) llega a la lambda. Se registra como atributo porque
    // debe hacerse antes de que la Activity arranque.
    private final ActivityResultLauncher<String> solicitarPermiso =
            registerForActivityResult(new ActivityResultContracts.RequestPermission(), concedido -> {
                if (concedido) {
                    Registro.d("Permiso RECORD_AUDIO concedido");
                    iniciarGrabacion();
                } else {
                    Registro.d("Permiso RECORD_AUDIO denegado");
                    Toast.makeText(this, R.string.permiso_denegado, Toast.LENGTH_LONG).show();
                }
            });

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        txtEstado = findViewById(R.id.txtEstado);
        txtInfoArchivo = findViewById(R.id.txtInfoArchivo);
        btnGrabar = findViewById(R.id.btnGrabar);
        btnEscuchar = findViewById(R.id.btnEscuchar);
        cronometro = findViewById(R.id.cronometro);
        barraNivel = findViewById(R.id.barraNivel);

        // El mismo botón empieza y para, según el valor de grabando.
        btnGrabar.setOnClickListener(v -> {
            if (grabando) {
                detenerGrabacion();
            } else {
                pedirPermisoYGrabar();
            }
        });

        btnEscuchar.setOnClickListener(v -> escucharUltimaNota());
    }

    // onPause = la app deja el primer plano (llamada, cambiar de app...).
    // Paramos la grabación para no seguir grabando sin que el usuario lo vea.
    @Override
    protected void onPause() {
        super.onPause();
        if (grabando) {
            Registro.d("App en segundo plano: deteniendo grabación en curso");
            Toast.makeText(this, R.string.grabacion_fondo, Toast.LENGTH_SHORT).show();
            detenerGrabacion();
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        handler.removeCallbacks(actualizarNivel);
        if (reproductor != null) {
            reproductor.release();
            reproductor = null;
        }
    }

    // ---------------------------------------------------------------
    // Permiso de micrófono: ya concedido / explicar y volver a pedir / pedir
    // ---------------------------------------------------------------

    /**
     * Comprueba el permiso RECORD_AUDIO y actúa según el caso:
     * 1. Ya concedido: graba directamente.
     * 2. Denegado antes: muestra un diálogo explicando para qué se usa el
     *    micrófono y, si el usuario acepta, lo vuelve a pedir.
     * 3. Primera vez (o denegado con "no volver a preguntar"): lo pide
     *    directamente; en este último caso Android no muestra el diálogo y
     *    llega denegado al callback, que avisa con un Toast sin cerrar la app.
     */
    private void pedirPermisoYGrabar() {
        String permiso = Manifest.permission.RECORD_AUDIO;
        if (ContextCompat.checkSelfPermission(this, permiso) == PackageManager.PERMISSION_GRANTED) {
            iniciarGrabacion();
        } else if (shouldShowRequestPermissionRationale(permiso)) {
            // Ya se denegó una vez: explicamos para qué lo necesitamos antes de
            // volver a pedirlo.
            new AlertDialog.Builder(this)
                    .setTitle(R.string.permiso_titulo)
                    .setMessage(R.string.permiso_explicacion)
                    .setPositiveButton(R.string.permiso_entendido, (dialog, which) -> solicitarPermiso.launch(permiso))
                    .setNegativeButton(R.string.permiso_cancelar, null)
                    .show();
        } else {
            // Primera vez: se pide directamente.
            solicitarPermiso.launch(permiso);
        }
    }

    // ---------------------------------------------------------------
    // MediaRecorder: fuente > formato > códec > archivo > prepare() > start()
    // ---------------------------------------------------------------

    /**
     * Configura el MediaRecorder en el orden que exige su máquina de estados
     * (fuente, formato, códec, archivo, prepare, start) y arranca el
     * cronómetro y el medidor de nivel. Si algo falla, libera el grabador y
     * avisa sin cerrar la app.
     */
    private void iniciarGrabacion() {
        File archivo = crearArchivoDeNota();

        // Desde Android 12 (API 31, "S") se usa el constructor con contexto; antes, el vacío.
        MediaRecorder g = Build.VERSION.SDK_INT >= Build.VERSION_CODES.S
                ? new MediaRecorder(this) : new MediaRecorder();
        g.setAudioSource(MediaRecorder.AudioSource.MIC);
        g.setOutputFormat(MediaRecorder.OutputFormat.MPEG_4);
        g.setAudioEncoder(MediaRecorder.AudioEncoder.AAC);
        g.setOutputFile(archivo.getAbsolutePath());

        try {
            g.prepare();
            g.start();
        } catch (IOException | IllegalStateException e) {
            Registro.e("No se pudo iniciar la grabación", e);
            Toast.makeText(this, R.string.error_grabacion, Toast.LENGTH_SHORT).show();
            g.release();
            return;
        }

        grabador = g;
        grabando = true;
        inicioGrabacionMs = SystemClock.elapsedRealtime();
        ultimaNota = archivo;

        txtEstado.setText(R.string.estado_grabando);
        btnGrabar.setText(R.string.boton_parar);
        btnEscuchar.setEnabled(false);

        // Chronometer cuenta desde "base". elapsedRealtime() = milisegundos desde que
        // se encendió el móvil (no cambia si cambias la hora).
        cronometro.setBase(inicioGrabacionMs);
        cronometro.setVisibility(android.view.View.VISIBLE);
        cronometro.start();

        barraNivel.setVisibility(android.view.View.VISIBLE);
        barraNivel.setProgress(0);
        handler.post(actualizarNivel);

        Registro.d("Grabando en " + archivo.getAbsolutePath());
    }

    /**
     * Para la grabación, libera el MediaRecorder y decide si la nota se
     * conserva. Si duró menos de {@link #DURACION_MINIMA_MS} o stop() falló,
     * se borra el archivo porque estaría vacío o corrupto.
     */
    private void detenerGrabacion() {
        if (grabador == null) {
            return;
        }
        cronometro.stop();
        cronometro.setVisibility(android.view.View.INVISIBLE);
        barraNivel.setVisibility(android.view.View.INVISIBLE);
        handler.removeCallbacks(actualizarNivel);

        long duracionMs = SystemClock.elapsedRealtime() - inicioGrabacionMs;
        boolean demasiadoCorta = duracionMs < DURACION_MINIMA_MS;

        try {
            grabador.stop();
        } catch (RuntimeException e) {
            // stop() lanza RuntimeException si no hubo datos válidos que grabar
            // (grabaciones de menos de un segundo, interrupción del micrófono…).
            Registro.e("stop() lanzó RuntimeException: grabación descartada", e);
            demasiadoCorta = true;
        } finally {
            grabador.release();
            grabador = null;
        }

        grabando = false;
        btnGrabar.setText(R.string.boton_grabar);
        txtEstado.setText(R.string.estado_inicial);

        if (demasiadoCorta) {
            if (ultimaNota != null && ultimaNota.exists()) {
                ultimaNota.delete();
            }
            ultimaNota = null;
            Toast.makeText(this, R.string.grabacion_corta, Toast.LENGTH_SHORT).show();
            txtInfoArchivo.setText(R.string.sin_notas);
            btnEscuchar.setEnabled(false);
            return;
        }

        if (ultimaNota != null) {
            long kb = ultimaNota.length() / 1024;
            txtInfoArchivo.setText(getString(R.string.info_archivo_formato, ultimaNota.getName(), kb));
            btnEscuchar.setEnabled(true);
            Registro.d("Nota guardada: " + ultimaNota.getAbsolutePath() + " (" + kb + " KB)");
        }
    }

    /**
     * Crea el archivo de la nota con el nombre nota_AAAAMMDD_HHMMSS.m4a en la
     * carpeta Music privada de la app (getExternalFilesDir), que no necesita
     * permisos de almacenamiento.
     *
     * @return archivo de destino (todavía vacío)
     */
    private File crearArchivoDeNota() {
        // SimpleDateFormat convierte la fecha actual en texto, por ejemplo 20261218_135200.
        String marca = new SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(new Date());
        String nombre = "nota_" + marca + ".m4a";
        File carpeta = getExternalFilesDir(Environment.DIRECTORY_MUSIC);
        if (carpeta != null && !carpeta.exists()) {
            carpeta.mkdirs();
        }
        return new File(carpeta, nombre);
    }

    // ---------------------------------------------------------------
    // Reproducción de la última nota
    // ---------------------------------------------------------------

    /**
     * Reproduce la última nota grabada. Libera el reproductor anterior antes
     * de crear uno nuevo para no acumular MediaPlayer si se pulsa varias veces.
     * Usa prepare() síncrono porque es un archivo local y corto.
     */
    private void escucharUltimaNota() {
        if (ultimaNota == null || !ultimaNota.exists()) {
            Toast.makeText(this, R.string.sin_notas, Toast.LENGTH_SHORT).show();
            return;
        }
        if (reproductor != null) {
            reproductor.release();
            reproductor = null;
        }
        try {
            reproductor = new MediaPlayer();
            reproductor.setDataSource(ultimaNota.getAbsolutePath());
            reproductor.setOnCompletionListener(mp -> Registro.d("Reproducción de la nota terminada"));
            // prepare() síncrono (bloquea un instante): aceptable porque es un archivo
            // local y corto. Para red o archivos grandes sería prepareAsync().
            reproductor.prepare();
            reproductor.start();
            Registro.d("Reproduciendo " + ultimaNota.getAbsolutePath());
        } catch (IOException e) {
            Registro.e("No se pudo reproducir la nota", e);
            Toast.makeText(this, R.string.error_reproduccion, Toast.LENGTH_SHORT).show();
        }
    }
}
