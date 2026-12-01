package edu.pmdm.ud3.practica;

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
import androidx.media3.common.MimeTypes;
import androidx.media3.common.PlaybackException;
import androidx.media3.common.Player;
import androidx.media3.common.util.UnstableApi;
import androidx.media3.exoplayer.ExoPlayer;
import androidx.media3.ui.PlayerView;

import java.util.Collections;

/**
 * Pantalla "Vídeo" del Diario multimedia (CE e, g).
 * <p>
 * Reutiliza E3: reproduce el vídeo local con subtítulos en español activos
 * por defecto, muestra el estado en español, controla los errores con un
 * botón Reintentar, y crea/libera el {@link ExoPlayer} en onStart()/onStop().
 */
@OptIn(markerClass = UnstableApi.class)
public class VideoActivity extends AppCompatActivity {

    private PlayerView playerView;
    private TextView txtEstado;
    private Button btnReintentar;

    @Nullable
    private ExoPlayer player;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_video);

        playerView = findViewById(R.id.playerView);
        txtEstado = findViewById(R.id.txtEstado);
        btnReintentar = findViewById(R.id.btnReintentar);

        findViewById(R.id.btnVolver).setOnClickListener(v -> finish());
        btnReintentar.setOnClickListener(v -> {
            btnReintentar.setVisibility(android.view.View.GONE);
            if (player != null) {
                player.prepare();
            }
        });
    }

    @Override
    protected void onStart() {
        super.onStart();
        inicializarPlayer();
    }

    @Override
    protected void onStop() {
        super.onStop();
        liberarPlayer();
    }

    private void inicializarPlayer() {
        player = new ExoPlayer.Builder(this).build();
        playerView.setPlayer(player);

        player.addListener(new Player.Listener() {
            @Override
            public void onPlaybackStateChanged(int playbackState) {
                String texto = textoEstado(playbackState);
                txtEstado.setText(getString(R.string.estado_formato, texto));
                Registro.d("Vídeo del diario: " + texto);
            }

            @Override
            public void onPlayerError(@NonNull PlaybackException error) {
                Registro.e("Error al reproducir el vídeo del diario (código " + error.errorCode + ")", error);
                txtEstado.setText(mensajeDeError(error));
                btnReintentar.setVisibility(android.view.View.VISIBLE);
            }
        });

        Uri uriLocal = Uri.parse("android.resource://" + getPackageName() + "/" + R.raw.video_prueba);
        Uri uriSubtitulos = Uri.parse("android.resource://" + getPackageName() + "/" + R.raw.subtitulos);

        MediaItem.SubtitleConfiguration subs = new MediaItem.SubtitleConfiguration.Builder(uriSubtitulos)
                .setMimeType(MimeTypes.TEXT_VTT)
                .setLanguage("es")
                // Subtítulos activos por defecto.
                .setSelectionFlags(C.SELECTION_FLAG_DEFAULT)
                .build();

        MediaItem item = new MediaItem.Builder()
                .setUri(uriLocal)
                .setSubtitleConfigurations(Collections.singletonList(subs))
                .build();

        player.setMediaItem(item);
        player.setPlayWhenReady(true);
        player.prepare();
    }

    private void liberarPlayer() {
        if (player != null) {
            playerView.setPlayer(null);
            player.release();
            player = null;
        }
    }

    private String textoEstado(int estado) {
        switch (estado) {
            case Player.STATE_BUFFERING:
                return getString(R.string.estado_cargando);
            case Player.STATE_READY:
                return getString(R.string.estado_listo);
            case Player.STATE_ENDED:
                return getString(R.string.estado_terminado_video);
            case Player.STATE_IDLE:
            default:
                return getString(R.string.estado_inactivo);
        }
    }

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
