package edu.pmdm.ud3.e3;

import android.net.Uri;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.annotation.OptIn;
import androidx.appcompat.app.AppCompatActivity;
import androidx.media3.common.C;
import androidx.media3.common.MediaItem;
import androidx.media3.common.MediaMetadata;
import androidx.media3.common.MimeTypes;
import androidx.media3.common.PlaybackException;
import androidx.media3.common.Player;
import androidx.media3.common.util.UnstableApi;
import androidx.media3.exoplayer.ExoPlayer;
import androidx.media3.ui.PlayerView;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/**
 * E3 · Reproductor de vídeo con Media3 ExoPlayer.
 * <p>
 * Nivel 1: reproduce el vídeo local al abrir la app. Nivel 2: lista con el
 * vídeo local y uno en red, botones Anterior/Siguiente y estado en español.
 * Reto: subtítulos en español sobre el vídeo local, mensaje de error
 * comprensible con botón Reintentar, y el vídeo continúa en el mismo punto
 * al girar la pantalla.
 */
// @OptIn: algunas partes de Media3 están marcadas como "inestables" (pueden
// cambiar en versiones futuras); con esta anotación aceptamos usarlas.
@OptIn(markerClass = UnstableApi.class)
public class MainActivity extends AppCompatActivity {

    // Claves para guardar en el Bundle: qué vídeo, en qué punto y si estaba sonando.
    private static final String CLAVE_INDICE = "indice_video";
    private static final String CLAVE_POSICION = "posicion_video";
    private static final String CLAVE_REPRODUCIENDO = "reproduciendo_video";

    // Vídeo público de demostración (Big Buck Bunny), usado habitualmente como
    // contenido de prueba para reproductores de streaming.
    private static final String URL_VIDEO_RED =
            "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/BigBuckBunny.mp4";

    // Media3 separa 3 piezas: ExoPlayer = el motor (no se ve), PlayerView = lo que
    // se ve (imagen, controles, subtítulos) y MediaItem = el contenido.
    private PlayerView playerView;
    private TextView txtEstado, txtTitulo;
    private Button btnAnterior, btnSiguiente, btnReintentar;

    @Nullable
    private ExoPlayer player;

    // Copia del estado del reproductor para restaurarlo después de liberarlo.
    // C.TIME_UNSET significa "no hay posición guardada".
    private int indiceGuardado = 0;
    private long posicionGuardada = C.TIME_UNSET;
    private boolean reproduciendoGuardado = true; // true: Nivel 1 reproduce al abrir la app
    // Mientras se muestra un error, no dejamos que el texto de estado lo tape.
    private boolean mostrandoError = false;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        playerView = findViewById(R.id.playerView);
        txtEstado = findViewById(R.id.txtEstado);
        txtTitulo = findViewById(R.id.txtTitulo);
        btnAnterior = findViewById(R.id.btnAnterior);
        btnSiguiente = findViewById(R.id.btnSiguiente);
        btnReintentar = findViewById(R.id.btnReintentar);

        // Si venimos de girar la pantalla, recuperamos el estado guardado.
        if (savedInstanceState != null) {
            indiceGuardado = savedInstanceState.getInt(CLAVE_INDICE, 0);
            posicionGuardada = savedInstanceState.getLong(CLAVE_POSICION, C.TIME_UNSET);
            reproduciendoGuardado = savedInstanceState.getBoolean(CLAVE_REPRODUCIENDO, true);
        }

        btnAnterior.setOnClickListener(v -> {
            if (player != null) player.seekToPreviousMediaItem();
        });
        btnSiguiente.setOnClickListener(v -> {
            if (player != null) player.seekToNextMediaItem();
        });
        // Tras un error ExoPlayer queda en IDLE: prepare() lo vuelve a intentar.
        btnReintentar.setOnClickListener(v -> {
            mostrandoError = false;
            btnReintentar.setVisibility(android.view.View.GONE);
            if (player != null) {
                Registro.d("Reintentando reproducción");
                player.prepare();
            }
        });
    }

    // Se crea en onStart y se libera en onStop: el decodificador de vídeo y la red
    // solo se ocupan mientras el vídeo se ve.
    @Override
    protected void onStart() {
        super.onStart();
        inicializarPlayer();
    }

    @Override
    protected void onStop() {
        super.onStop();
        guardarEstadoReproductor();
        liberarPlayer();
    }

    @Override
    protected void onSaveInstanceState(@NonNull Bundle outState) {
        super.onSaveInstanceState(outState);
        guardarEstadoReproductor();
        outState.putInt(CLAVE_INDICE, indiceGuardado);
        outState.putLong(CLAVE_POSICION, posicionGuardada);
        outState.putBoolean(CLAVE_REPRODUCIENDO, reproduciendoGuardado);
    }

    /**
     * Copia en variables el vídeo actual, la posición y si estaba sonando.
     * Se llama antes de liberar el reproductor (onStop) y al guardar el
     * estado (onSaveInstanceState), para continuar en el mismo punto al
     * girar la pantalla o volver a la app.
     */
    private void guardarEstadoReproductor() {
        if (player != null) {
            indiceGuardado = player.getCurrentMediaItemIndex();
            posicionGuardada = player.getCurrentPosition();
            reproduciendoGuardado = player.isPlaying() || player.getPlayWhenReady();
        }
    }

    // ---------------------------------------------------------------
    // Ciclo de vida de ExoPlayer: se crea en onStart() y se libera en onStop()
    // ---------------------------------------------------------------

    /**
     * Crea el ExoPlayer, lo conecta al PlayerView y registra los listeners de
     * estado, cambio de vídeo y errores. Carga la lista empezando en el vídeo
     * y la posición guardados (o desde el principio si no hay nada guardado).
     */
    private void inicializarPlayer() {
        // Patrón Builder: se configura el objeto paso a paso y se crea con build().
        player = new ExoPlayer.Builder(this).build();
        playerView.setPlayer(player);

        // Player.Listener: aquí llegan los EVENTOS del reproductor (cambio de estado,
        // cambio de vídeo y errores). Estados: IDLE, BUFFERING, READY, ENDED.
        player.addListener(new Player.Listener() {
            @Override
            public void onPlaybackStateChanged(int playbackState) {
                // Tras un error, ExoPlayer pasa solo a STATE_IDLE: si no ignoramos
                // ese cambio aquí, pisaría el mensaje de error con "Inactivo"
                // mientras el botón Reintentar sigue visible.
                if (mostrandoError) {
                    return;
                }
                txtEstado.setText(getString(R.string.estado_formato, textoEstado(playbackState)));
                Registro.d("Estado del reproductor: " + textoEstado(playbackState));
            }

            @Override
            public void onMediaItemTransition(@Nullable MediaItem mediaItem, int reason) {
                if (mediaItem != null && mediaItem.mediaMetadata.title != null) {
                    txtTitulo.setText(mediaItem.mediaMetadata.title);
                }
                mostrandoError = false;
                btnReintentar.setVisibility(android.view.View.GONE);
            }

            @Override
            public void onPlayerError(@NonNull PlaybackException error) {
                Registro.e("Error de reproducción (código " + error.errorCode + ")", error);
                mostrandoError = true;
                txtEstado.setText(mensajeDeError(error));
                btnReintentar.setVisibility(android.view.View.VISIBLE);
            }
        });

        // Carga la lista empezando en el vídeo y la posición guardados.
        // setPlayWhenReady(true) = "reproduce en cuanto esté READY".
        // prepare() empieza a cargar (pasa a BUFFERING).
        player.setMediaItems(construirListaVideos(), indiceGuardado,
                posicionGuardada == C.TIME_UNSET ? 0 : posicionGuardada);
        player.setPlayWhenReady(reproduciendoGuardado);
        player.prepare();
    }

    /**
     * Desconecta el PlayerView y libera el ExoPlayer para soltar el decodificador
     * y la conexión de red mientras la app no está visible.
     */
    private void liberarPlayer() {
        if (player != null) {
            playerView.setPlayer(null);
            player.release();
            player = null;
        }
    }

    /**
     * Construye la lista de reproducción: el vídeo local de res/raw con sus
     * subtítulos en español (WebVTT, activados por defecto) y el vídeo en red.
     *
     * @return lista con el vídeo local y el vídeo en red, en ese orden
     */
    private List<MediaItem> construirListaVideos() {
        // Un recurso de res/raw se convierte en URI con el esquema android.resource://
        Uri uriLocal = Uri.parse("android.resource://" + getPackageName() + "/" + R.raw.video_prueba);
        Uri uriSubtitulos = Uri.parse("android.resource://" + getPackageName() + "/" + R.raw.subtitulos);

        // Pista de subtítulos: archivo WebVTT (.vtt), idioma español y activada por
        // defecto. Para leerla desde res/raw, el .vtt no se comprime (build.gradle.kts).
        MediaItem.SubtitleConfiguration subs = new MediaItem.SubtitleConfiguration.Builder(uriSubtitulos)
                .setMimeType(MimeTypes.TEXT_VTT)
                .setLanguage("es")
                .setSelectionFlags(C.SELECTION_FLAG_DEFAULT)
                .build();

        // MediaItem = un elemento de la lista: URI, un id, metadatos (título) y
        // subtítulos si tiene.
        MediaItem itemLocal = new MediaItem.Builder()
                .setUri(uriLocal)
                .setMediaId("local")
                .setMediaMetadata(new MediaMetadata.Builder().setTitle(getString(R.string.video_local)).build())
                .setSubtitleConfigurations(Collections.singletonList(subs))
                .build();

        MediaItem itemRed = new MediaItem.Builder()
                .setUri(Uri.parse(URL_VIDEO_RED))
                .setMediaId("red")
                .setMediaMetadata(new MediaMetadata.Builder().setTitle(getString(R.string.video_red)).build())
                .build();

        return Arrays.asList(itemLocal, itemRed);
    }

    /**
     * Traduce el estado de ExoPlayer a un texto en español para la interfaz.
     *
     * @param estado una de las constantes Player.STATE_*
     * @return texto del estado
     */
    private String textoEstado(int estado) {
        switch (estado) {
            case Player.STATE_BUFFERING:
                return getString(R.string.estado_cargando);
            case Player.STATE_READY:
                return getString(R.string.estado_listo);
            case Player.STATE_ENDED:
                return getString(R.string.estado_terminado);
            case Player.STATE_IDLE:
            default:
                return getString(R.string.estado_inactivo);
        }
    }

    /**
     * Convierte el código de error de ExoPlayer en un mensaje que entienda
     * el usuario: problema de red, formato no soportado o error genérico.
     *
     * @param error excepción recibida en onPlayerError
     * @return mensaje para mostrar en pantalla
     */
    private String mensajeDeError(PlaybackException error) {
        switch (error.errorCode) {
            case PlaybackException.ERROR_CODE_IO_NETWORK_CONNECTION_FAILED:
            case PlaybackException.ERROR_CODE_IO_NETWORK_CONNECTION_TIMEOUT:
                return getString(R.string.error_red);
            case PlaybackException.ERROR_CODE_PARSING_CONTAINER_MALFORMED:
            case PlaybackException.ERROR_CODE_DECODER_INIT_FAILED:
            case PlaybackException.ERROR_CODE_DECODING_FORMAT_UNSUPPORTED:
                return getString(R.string.error_formato);
            default:
                return getString(R.string.error_generico);
        }
    }
}
