package edu.pmdm.ud3.practica;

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
import android.widget.SeekBar;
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
 * Pantalla "Nota de voz" del Diario multimedia (CE b, e, g).
 * <p>
 * Pide el permiso de micrófono con el patrón de tres casos (directo / con
 * explicación / denegado sin cerrar la app), graba la nota del día con
 * {@link MediaRecorder} usando un nombre de archivo con la fecha, y permite
 * escucharla con un {@link MediaPlayer} controlado por barra de progreso y
 * textos de estado (reutiliza las ideas de E4 y E2).
 */
public class NotaVozActivity extends AppCompatActivity {

    private static final long DURACION_MINIMA_MS = 1000L;
    private static final int INTERVALO_MS = 250;

    private TextView txtEstado, txtInfoArchivo, txtTiempo;
    private Button btnGrabar, btnReproducir;
    private SeekBar seekProgreso;

    @Nullable
    private MediaRecorder grabador;
    private boolean grabando = false;
    private long inicioGrabacionMs = 0L;

    @Nullable
    private File ultimaNota;

    @Nullable
    private MediaPlayer reproductor;
    private boolean reproduciendo = false;
    private boolean usuarioArrastrando = false;

    private final Handler handler = new Handler(Looper.getMainLooper());
    private final Runnable actualizarProgreso = new Runnable() {
        @Override
        public void run() {
            if (reproductor != null && reproduciendo && !usuarioArrastrando) {
                int actual = reproductor.getCurrentPosition();
                seekProgreso.setProgress(actual);
                txtTiempo.setText(getString(R.string.tiempo_formato, mmss(actual), mmss(reproductor.getDuration())));
                handler.postDelayed(this, INTERVALO_MS);
            }
        }
    };

    private final ActivityResultLauncher<String> solicitarPermiso =
            registerForActivityResult(new ActivityResultContracts.RequestPermission(), concedido -> {
                if (concedido) {
                    iniciarGrabacion();
                } else {
                    Toast.makeText(this, R.string.permiso_denegado, Toast.LENGTH_LONG).show();
                }
            });

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_nota_voz);

        txtEstado = findViewById(R.id.txtEstado);
        txtInfoArchivo = findViewById(R.id.txtInfoArchivo);
        txtTiempo = findViewById(R.id.txtTiempo);
        btnGrabar = findViewById(R.id.btnGrabar);
        btnReproducir = findViewById(R.id.btnReproducir);
        seekProgreso = findViewById(R.id.seekProgreso);

        findViewById(R.id.btnVolver).setOnClickListener(v -> finish());

        btnGrabar.setOnClickListener(v -> {
            if (grabando) {
                detenerGrabacion();
            } else {
                pedirPermisoYGrabar();
            }
        });

        btnReproducir.setOnClickListener(v -> alternarReproduccion());

        seekProgreso.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progreso, boolean fromUser) {
            }

            @Override
            public void onStartTrackingTouch(SeekBar seekBar) {
                usuarioArrastrando = true;
            }

            @Override
            public void onStopTrackingTouch(SeekBar seekBar) {
                usuarioArrastrando = false;
                if (reproductor != null) {
                    reproductor.seekTo(seekBar.getProgress());
                }
            }
        });
    }

    @Override
    protected void onPause() {
        super.onPause();
        if (grabando) {
            detenerGrabacion();
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        handler.removeCallbacks(actualizarProgreso);
        if (reproductor != null) {
            reproductor.release();
            reproductor = null;
        }
    }

    // ---------------------------------------------------------------
    // Permiso de micrófono (CE b)
    // ---------------------------------------------------------------

    private void pedirPermisoYGrabar() {
        String permiso = Manifest.permission.RECORD_AUDIO;
        if (ContextCompat.checkSelfPermission(this, permiso) == PackageManager.PERMISSION_GRANTED) {
            iniciarGrabacion();
        } else if (shouldShowRequestPermissionRationale(permiso)) {
            new AlertDialog.Builder(this)
                    .setTitle(R.string.permiso_titulo)
                    .setMessage(R.string.permiso_explicacion)
                    .setPositiveButton(R.string.permiso_entendido, (d, w) -> solicitarPermiso.launch(permiso))
                    .setNegativeButton(R.string.permiso_cancelar, null)
                    .show();
        } else {
            solicitarPermiso.launch(permiso);
        }
    }

    // ---------------------------------------------------------------
    // Grabación (CE e)
    // ---------------------------------------------------------------

    private void iniciarGrabacion() {
        File archivo = crearArchivoDeNota();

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
            g.release();
            return;
        }

        grabador = g;
        grabando = true;
        inicioGrabacionMs = SystemClock.elapsedRealtime();
        ultimaNota = archivo;

        txtEstado.setText(R.string.estado_grabando);
        btnGrabar.setText(R.string.boton_parar);
        btnReproducir.setEnabled(false);

        Registro.d("Grabando nota en " + archivo.getAbsolutePath());
    }

    private void detenerGrabacion() {
        if (grabador == null) {
            return;
        }
        long duracionMs = SystemClock.elapsedRealtime() - inicioGrabacionMs;
        boolean demasiadoCorta = duracionMs < DURACION_MINIMA_MS;

        try {
            grabador.stop();
        } catch (RuntimeException e) {
            Registro.e("stop() lanzó RuntimeException: grabación descartada", e);
            demasiadoCorta = true;
        } finally {
            grabador.release();
            grabador = null;
        }

        grabando = false;
        btnGrabar.setText(R.string.boton_grabar);
        txtEstado.setText(R.string.estado_inicial_voz);

        if (demasiadoCorta) {
            if (ultimaNota != null && ultimaNota.exists()) {
                ultimaNota.delete();
            }
            ultimaNota = null;
            Toast.makeText(this, R.string.grabacion_corta, Toast.LENGTH_SHORT).show();
            return;
        }

        long kb = ultimaNota.length() / 1024;
        txtInfoArchivo.setText(getString(R.string.info_archivo_formato, ultimaNota.getName(), kb));
        btnReproducir.setEnabled(true);
        Registro.d("Nota del día guardada: " + ultimaNota.getAbsolutePath() + " (" + kb + " KB)");
    }

    private File crearArchivoDeNota() {
        String marca = new SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(new Date());
        String nombre = "nota_" + marca + ".m4a";
        File carpeta = getExternalFilesDir(Environment.DIRECTORY_MUSIC);
        if (carpeta != null && !carpeta.exists()) {
            carpeta.mkdirs();
        }
        return new File(carpeta, nombre);
    }

    // ---------------------------------------------------------------
    // Reproducción con barra de progreso y estados (CE g)
    // ---------------------------------------------------------------

    private void alternarReproduccion() {
        if (ultimaNota == null || !ultimaNota.exists()) {
            return;
        }
        if (reproductor == null) {
            try {
                reproductor = new MediaPlayer();
                reproductor.setDataSource(ultimaNota.getAbsolutePath());
                reproductor.setOnPreparedListener(mp -> {
                    seekProgreso.setMax(mp.getDuration());
                    mp.start();
                    reproduciendo = true;
                    txtEstado.setText(R.string.estado_reproduciendo);
                    btnReproducir.setText(R.string.boton_pausa);
                    handler.post(actualizarProgreso);
                    Registro.d("(reproducción) estado -> Reproduciendo…");
                });
                reproductor.setOnCompletionListener(mp -> {
                    reproduciendo = false;
                    txtEstado.setText(R.string.estado_terminado_audio);
                    btnReproducir.setText(R.string.boton_reproducir);
                    seekProgreso.setProgress(0);
                    Registro.d("(reproducción) estado -> Terminado");
                });
                reproductor.setOnErrorListener((mp, what, extra) -> {
                    Registro.e("Error al reproducir la nota (what=" + what + ")");
                    return true;
                });
                reproductor.prepareAsync();
            } catch (IOException e) {
                Registro.e("No se pudo abrir la nota para reproducir", e);
            }
            return;
        }

        if (reproduciendo) {
            reproductor.pause();
            reproduciendo = false;
            txtEstado.setText(R.string.estado_pausado);
            btnReproducir.setText(R.string.boton_reproducir);
        } else {
            reproductor.start();
            reproduciendo = true;
            txtEstado.setText(R.string.estado_reproduciendo);
            btnReproducir.setText(R.string.boton_pausa);
            handler.post(actualizarProgreso);
        }
    }

    private static String mmss(int ms) {
        return String.format(Locale.getDefault(), "%d:%02d", ms / 60000, ms / 1000 % 60);
    }
}
