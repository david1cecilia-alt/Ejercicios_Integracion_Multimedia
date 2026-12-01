package edu.pmdm.ud3.practica;

import android.content.ContentValues;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.ColorMatrix;
import android.graphics.ColorMatrixColorFilter;
import android.graphics.Paint;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Environment;
import android.provider.MediaStore;
import android.widget.Button;
import android.widget.CompoundButton;
import android.widget.ImageView;
import android.widget.SeekBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.PickVisualMediaRequest;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.switchmaterial.SwitchMaterial;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

/**
 * Pantalla "Foto del día" del Diario multimedia (CE c, d).
 * <p>
 * Reutiliza el editor de fotos de E5: selector de fotos del sistema, carga
 * reducida en dos pasadas, dos filtros con {@link ColorMatrix} (brillo y
 * escala de grises) y guardado en WebP mostrando el tamaño del archivo, con
 * una pequeña transición animada al confirmar el guardado.
 */
public class FotoDiaActivity extends AppCompatActivity {

    private static final int LADO_MAXIMO_PX = 1080;

    private ImageView imgFoto;
    private TextView txtInfoCarga, txtBrillo, txtGuardado;
    private SwitchMaterial switchGris;
    private SeekBar seekBrillo;

    @Nullable
    private Bitmap bitmapActual;
    private boolean gris = false;
    private int brillo = 0;

    private final ActivityResultLauncher<PickVisualMediaRequest> seleccionarFoto =
            registerForActivityResult(new ActivityResultContracts.PickVisualMedia(), uri -> {
                if (uri != null) {
                    cargarFotoReducida(uri);
                }
            });

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_foto_dia);

        imgFoto = findViewById(R.id.imgFoto);
        txtInfoCarga = findViewById(R.id.txtInfoCarga);
        txtBrillo = findViewById(R.id.txtBrillo);
        txtGuardado = findViewById(R.id.txtGuardado);
        switchGris = findViewById(R.id.switchGris);
        seekBrillo = findViewById(R.id.seekBrillo);

        findViewById(R.id.btnVolver).setOnClickListener(v -> finish());

        findViewById(R.id.btnElegir).setOnClickListener(v -> seleccionarFoto.launch(
                new PickVisualMediaRequest.Builder()
                        .setMediaType(ActivityResultContracts.PickVisualMedia.ImageOnly.INSTANCE)
                        .build()));

        switchGris.setOnCheckedChangeListener((CompoundButton b, boolean checked) -> {
            gris = checked;
            aplicarFiltroEnVivo();
        });

        seekBrillo.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progreso, boolean fromUser) {
                brillo = progreso - 100;
                txtBrillo.setText(getString(R.string.brillo_formato, brillo));
                aplicarFiltroEnVivo();
            }

            @Override
            public void onStartTrackingTouch(SeekBar seekBar) {
            }

            @Override
            public void onStopTrackingTouch(SeekBar seekBar) {
            }
        });

        findViewById(R.id.btnGuardar).setOnClickListener(v -> guardarEnGaleria());
    }

    private void cargarFotoReducida(Uri uri) {
        try {
            BitmapFactory.Options opciones = new BitmapFactory.Options();
            opciones.inJustDecodeBounds = true;
            try (InputStream medir = getContentResolver().openInputStream(uri)) {
                BitmapFactory.decodeStream(medir, null, opciones);
            }

            int inSampleSize = calcularInSampleSize(opciones, LADO_MAXIMO_PX);
            Registro.d("Foto del día " + opciones.outWidth + "x" + opciones.outHeight
                    + " → inSampleSize=" + inSampleSize);

            opciones.inJustDecodeBounds = false;
            opciones.inSampleSize = inSampleSize;
            Bitmap decodificado;
            try (InputStream completo = getContentResolver().openInputStream(uri)) {
                decodificado = BitmapFactory.decodeStream(completo, null, opciones);
            }
            if (decodificado == null) {
                throw new IOException("BitmapFactory devolvió null");
            }

            bitmapActual = decodificado;
            txtInfoCarga.setText(getString(R.string.info_carga_formato,
                    decodificado.getWidth(), decodificado.getHeight(), inSampleSize));
            txtGuardado.setAlpha(0f);
            aplicarFiltroEnVivo();
        } catch (IOException e) {
            Registro.e("No se pudo cargar la foto del día", e);
            Toast.makeText(this, R.string.error_cargar_imagen, Toast.LENGTH_SHORT).show();
        }
    }

    private static int calcularInSampleSize(BitmapFactory.Options opciones, int ladoMaximo) {
        int ladoMayor = Math.max(opciones.outWidth, opciones.outHeight);
        int inSampleSize = 1;
        while (ladoMayor / inSampleSize > ladoMaximo) {
            inSampleSize *= 2;
        }
        return inSampleSize;
    }

    private ColorMatrix construirMatriz() {
        // Brillo puro (contraste fijo a 1): t = brillo.
        ColorMatrix m = new ColorMatrix(new float[]{
                1f, 0f, 0f, 0f, brillo,
                0f, 1f, 0f, 0f, brillo,
                0f, 0f, 1f, 0f, brillo,
                0f, 0f, 0f, 1f, 0f});
        if (gris) {
            ColorMatrix g = new ColorMatrix();
            g.setSaturation(0f);
            m.postConcat(g);
        }
        return m;
    }

    private void aplicarFiltroEnVivo() {
        if (bitmapActual == null) {
            return;
        }
        imgFoto.setImageBitmap(bitmapActual);
        imgFoto.setColorFilter(new ColorMatrixColorFilter(construirMatriz()));
    }

    private Bitmap hornearFiltro() {
        Bitmap resultado = Bitmap.createBitmap(bitmapActual.getWidth(), bitmapActual.getHeight(), Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(resultado);
        Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        paint.setColorFilter(new ColorMatrixColorFilter(construirMatriz()));
        canvas.drawBitmap(bitmapActual, 0f, 0f, paint);
        return resultado;
    }

    private void guardarEnGaleria() {
        if (bitmapActual == null) {
            Toast.makeText(this, R.string.sin_foto, Toast.LENGTH_SHORT).show();
            return;
        }
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.Q) {
            Toast.makeText(this, R.string.guardado_requiere_android10, Toast.LENGTH_SHORT).show();
            return;
        }

        Bitmap.CompressFormat formatoWebp = Build.VERSION.SDK_INT >= Build.VERSION_CODES.R
                ? Bitmap.CompressFormat.WEBP_LOSSY : Bitmap.CompressFormat.WEBP;
        Bitmap bitmapFinal = hornearFiltro();

        ByteArrayOutputStream buffer = new ByteArrayOutputStream();
        bitmapFinal.compress(formatoWebp, 85, buffer);
        byte[] datos = buffer.toByteArray();

        String nombre = "diario_" + new SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(new Date()) + ".webp";

        ContentValues valores = new ContentValues();
        valores.put(MediaStore.Images.Media.DISPLAY_NAME, nombre);
        valores.put(MediaStore.Images.Media.MIME_TYPE, "image/webp");
        valores.put(MediaStore.Images.Media.RELATIVE_PATH, Environment.DIRECTORY_PICTURES + "/UD3");

        Uri destino = getContentResolver().insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, valores);
        if (destino == null) {
            Registro.e("No se pudo crear la entrada en MediaStore");
            return;
        }
        try (OutputStream os = getContentResolver().openOutputStream(destino)) {
            if (os != null) {
                os.write(datos);
            }
            long kb = datos.length / 1024;
            txtGuardado.setText(getString(R.string.guardado_formato, nombre, kb));
            // Transición animada de confirmación.
            txtGuardado.setAlpha(0f);
            txtGuardado.animate().alpha(1f).setDuration(400).start();
            Registro.d("Foto del día guardada: " + nombre + " (" + kb + " KB)");
        } catch (IOException e) {
            Registro.e("No se pudo escribir la foto del día", e);
        }
    }
}
