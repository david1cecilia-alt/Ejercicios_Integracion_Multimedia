package edu.pmdm.ud3.e5;

import android.content.ContentValues;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.ColorMatrix;
import android.graphics.ColorMatrixColorFilter;
import android.graphics.Matrix;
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
 * E5 · Editor de fotos.
 * <p>
 * Nivel 1: selector de fotos del sistema, carga reducida (dos pasadas con
 * {@code inJustDecodeBounds}/{@code inSampleSize}) e interruptor de escala de
 * grises. Nivel 2: brillo y contraste con una {@link ColorMatrix} y rotación
 * de 90°. Reto: comparación de tamaño/tiempo entre JPEG, PNG y WebP, y
 * guardado en la galería (carpeta Pictures/UD3) en Android 10+.
 */
public class MainActivity extends AppCompatActivity {

    private static final int LADO_MAXIMO_PX = 1080;

    private ImageView imgFoto;
    private TextView txtInfoCarga, txtBrillo, txtContraste, txtCalidad, txtComparacion, txtGuardado;
    private SwitchMaterial switchGris;
    private SeekBar seekBrillo, seekContraste, seekCalidad;
    private Button btnElegir, btnRotar, btnComparar, btnGuardar;

    // Bitmap = la imagen en memoria, píxel a píxel. En ARGB_8888 son 4 bytes por
    // píxel (alfa, rojo, verde, azul): 1080x810 ≈ 3,5 MB.
    @Nullable
    private Bitmap bitmapActual; // bitmap reducido, con las rotaciones ya aplicadas
    private boolean gris = false;
    private int brillo = 0; // -100 a 100
    private float contraste = 1.0f; // 0.5 a 2.0

    // Photo Picker del sistema: el usuario elige una foto y recibimos su Uri
    // (su "dirección"). No necesita permisos: solo vemos la foto elegida.
    private final ActivityResultLauncher<PickVisualMediaRequest> seleccionarFoto =
            registerForActivityResult(new ActivityResultContracts.PickVisualMedia(), uri -> {
                if (uri != null) {
                    cargarFotoReducida(uri);
                }
            });

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        imgFoto = findViewById(R.id.imgFoto);
        txtInfoCarga = findViewById(R.id.txtInfoCarga);
        txtBrillo = findViewById(R.id.txtBrillo);
        txtContraste = findViewById(R.id.txtContraste);
        txtCalidad = findViewById(R.id.txtCalidad);
        txtComparacion = findViewById(R.id.txtComparacion);
        txtGuardado = findViewById(R.id.txtGuardado);
        switchGris = findViewById(R.id.switchGris);
        seekBrillo = findViewById(R.id.seekBrillo);
        seekContraste = findViewById(R.id.seekContraste);
        seekCalidad = findViewById(R.id.seekCalidad);
        btnElegir = findViewById(R.id.btnElegir);
        btnRotar = findViewById(R.id.btnRotar);
        btnComparar = findViewById(R.id.btnComparar);
        btnGuardar = findViewById(R.id.btnGuardar);

        // ImageOnly = el selector solo muestra imágenes (no vídeos).
        btnElegir.setOnClickListener(v -> seleccionarFoto.launch(new PickVisualMediaRequest.Builder()
                .setMediaType(ActivityResultContracts.PickVisualMedia.ImageOnly.INSTANCE)
                .build()));

        switchGris.setOnCheckedChangeListener((CompoundButton b, boolean checked) -> {
            gris = checked;
            aplicarFiltroEnVivo();
        });

        seekBrillo.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progreso, boolean fromUser) {
                brillo = progreso - 100; // rango -100 a 100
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

        seekContraste.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progreso, boolean fromUser) {
                contraste = 0.5f + progreso / 100f; // rango 0.5x a 2.0x
                txtContraste.setText(getString(R.string.contraste_formato, contraste));
                aplicarFiltroEnVivo();
            }

            @Override
            public void onStartTrackingTouch(SeekBar seekBar) {
            }

            @Override
            public void onStopTrackingTouch(SeekBar seekBar) {
            }
        });

        // Calidad: la barra va de 0 a 95 y se le suma 5 → 5..100 (evita calidad 0).
        seekCalidad.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progreso, boolean fromUser) {
                txtCalidad.setText(getString(R.string.calidad_formato, progreso + 5));
            }

            @Override
            public void onStartTrackingTouch(SeekBar seekBar) {
            }

            @Override
            public void onStopTrackingTouch(SeekBar seekBar) {
            }
        });

        btnRotar.setOnClickListener(v -> rotar90());
        btnComparar.setOnClickListener(v -> compararFormatos());
        btnGuardar.setOnClickListener(v -> guardarEnGaleria());

        txtBrillo.setText(getString(R.string.brillo_formato, 0));
        txtContraste.setText(getString(R.string.contraste_formato, 1.0f));
        txtCalidad.setText(getString(R.string.calidad_formato, 85));
    }

    // ---------------------------------------------------------------
    // Carga reducida en dos pasadas
    // ---------------------------------------------------------------

    /**
     * Carga la foto elegida reduciéndola para no agotar la memoria.
     * Primera pasada (inJustDecodeBounds): solo lee el ancho y el alto sin
     * cargar píxeles. Segunda pasada: decodifica con el inSampleSize calculado,
     * que reduce la imagen al decodificarla.
     *
     * @param uri foto devuelta por el selector del sistema
     */
    private void cargarFotoReducida(Uri uri) {
        try {
            BitmapFactory.Options opciones = new BitmapFactory.Options();
            opciones.inJustDecodeBounds = true;
            // openInputStream(uri) abre la foto a partir de su Uri (no conocemos su ruta real).
            try (InputStream medir = getContentResolver().openInputStream(uri)) {
                BitmapFactory.decodeStream(medir, null, opciones);
            }

            int inSampleSize = calcularInSampleSize(opciones, LADO_MAXIMO_PX);
            Registro.d("Imagen " + opciones.outWidth + "x" + opciones.outHeight
                    + " → inSampleSize=" + inSampleSize);

            opciones.inJustDecodeBounds = false;
            opciones.inSampleSize = inSampleSize;
            Bitmap decodificado;
            // Se abre el stream otra vez porque el primero ya se ha leído hasta el final.
            try (InputStream completo = getContentResolver().openInputStream(uri)) {
                decodificado = BitmapFactory.decodeStream(completo, null, opciones);
            }

            if (decodificado == null) {
                throw new IOException("BitmapFactory devolvió null");
            }

            bitmapActual = decodificado;
            txtInfoCarga.setText(getString(R.string.info_carga_formato,
                    decodificado.getWidth(), decodificado.getHeight(), inSampleSize));
            aplicarFiltroEnVivo();
        } catch (IOException e) {
            Registro.e("No se pudo cargar la imagen", e);
            Toast.makeText(this, R.string.error_cargar_imagen, Toast.LENGTH_SHORT).show();
        }
    }

    /**
     * Calcula el factor de reducción: la potencia de 2 más pequeña que deja el
     * lado mayor por debajo de ladoMaximo. Potencia de 2 porque el decodificador
     * la aplica de forma más eficiente (con 2 se lee 1 de cada 2 píxeles por
     * lado, es decir, una cuarta parte de la memoria).
     *
     * @param opciones   opciones con outWidth/outHeight ya rellenos
     * @param ladoMaximo tamaño máximo en píxeles del lado mayor
     * @return factor inSampleSize (1, 2, 4, 8...)
     */
    private static int calcularInSampleSize(BitmapFactory.Options opciones, int ladoMaximo) {
        int ladoMayor = Math.max(opciones.outWidth, opciones.outHeight);
        int inSampleSize = 1;
        while (ladoMayor / inSampleSize > ladoMaximo) {
            inSampleSize *= 2;
        }
        return inSampleSize;
    }

    // ---------------------------------------------------------------
    // Filtro en vivo (ColorMatrix como ColorFilter, no toca los píxeles)
    // ---------------------------------------------------------------

    /**
     * Construye la matriz de color con el contraste, el brillo y, si está
     * activada, la escala de grises (saturación 0) aplicada después.
     *
     * @return matriz 4x5 lista para usar en un ColorMatrixColorFilter
     */
    private ColorMatrix construirMatriz() {
        // Cada canal se calcula como R' = R * contraste + t.
        // Multiplicar solo por el contraste oscurecería o aclararía toda la
        // imagen; (1 - contraste) * 128 recoloca el resultado para que el gris
        // medio (128) no cambie y el contraste se estire alrededor de él.
        // Después se suma el brillo, que desplaza todos los canales por igual.
        float t = (1f - contraste) * 128f + brillo;
        ColorMatrix m = new ColorMatrix(new float[]{
                contraste, 0f, 0f, 0f, t,
                0f, contraste, 0f, 0f, t,
                0f, 0f, contraste, 0f, t,
                0f, 0f, 0f, 1f, 0f});
        if (gris) {
            ColorMatrix g = new ColorMatrix();
            g.setSaturation(0f);
            m.postConcat(g);
        }
        return m;
    }

    /**
     * Muestra la foto con el filtro actual. Usa un ColorFilter sobre el
     * ImageView, que solo cambia cómo se dibuja: es instantáneo al mover las
     * barras porque no recalcula los píxeles del bitmap.
     */
    private void aplicarFiltroEnVivo() {
        if (bitmapActual == null) {
            return;
        }
        imgFoto.setImageBitmap(bitmapActual);
        imgFoto.setColorFilter(new ColorMatrixColorFilter(construirMatriz()));
    }

    /**
     * Genera un bitmap nuevo con el brillo, contraste y escala de grises ya
     * "horneados" en los píxeles (el ColorFilter del ImageView es solo visual
     * y no afecta a los datos reales del bitmap).
     */
    private Bitmap hornearFiltro() {
        Bitmap origen = bitmapActual;
        Bitmap resultado = Bitmap.createBitmap(origen.getWidth(), origen.getHeight(), Bitmap.Config.ARGB_8888);
        // Canvas = "lienzo" para dibujar sobre el bitmap nuevo; Paint = "pincel" que
        // lleva el filtro de color. Al dibujar, el filtro queda en los píxeles.
        Canvas canvas = new Canvas(resultado);
        Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        paint.setColorFilter(new ColorMatrixColorFilter(construirMatriz()));
        canvas.drawBitmap(origen, 0f, 0f, paint);
        return resultado;
    }

    // ---------------------------------------------------------------
    // Rotación
    // ---------------------------------------------------------------

    /**
     * Gira la foto 90° en sentido horario. A diferencia de los filtros, la
     * rotación sí crea un bitmap nuevo, porque cambia el ancho y el alto.
     */
    private void rotar90() {
        if (bitmapActual == null) {
            return;
        }
        // Ojo: Matrix (geometría: rotar, escalar) no es lo mismo que ColorMatrix (color).
        Matrix matriz = new Matrix();
        matriz.postRotate(90f);
        bitmapActual = Bitmap.createBitmap(bitmapActual, 0, 0,
                bitmapActual.getWidth(), bitmapActual.getHeight(), matriz, true);
        aplicarFiltroEnVivo();
    }

    // ---------------------------------------------------------------
    // Reto: comparar formatos y guardar en la galería
    // ---------------------------------------------------------------

    /**
     * Comprime la foto con el filtro aplicado en JPEG, PNG y WebP con la calidad
     * elegida y muestra el tamaño y el tiempo de cada uno. Desde Android 11 se
     * usa WEBP_LOSSY porque WEBP a secas está obsoleto.
     */
    private void compararFormatos() {
        if (bitmapActual == null) {
            Toast.makeText(this, R.string.sin_foto, Toast.LENGTH_SHORT).show();
            return;
        }
        int calidad = seekCalidad.getProgress() + 5;
        Bitmap bitmapFinal = hornearFiltro();

        StringBuilder sb = new StringBuilder();
        sb.append(medir("JPEG", bitmapFinal, Bitmap.CompressFormat.JPEG, calidad)).append('\n');
        // PNG es sin pérdida: Android ignora el parámetro de calidad, así que su
        // tamaño no cambia aunque se mueva la barra.
        sb.append(medir("PNG", bitmapFinal, Bitmap.CompressFormat.PNG, calidad)).append('\n');
        Bitmap.CompressFormat formatoWebp = Build.VERSION.SDK_INT >= Build.VERSION_CODES.R
                ? Bitmap.CompressFormat.WEBP_LOSSY : Bitmap.CompressFormat.WEBP;
        sb.append(medir("WebP", bitmapFinal, formatoWebp, calidad));

        txtComparacion.setText(sb.toString());
    }

    /**
     * Comprime el bitmap en memoria y mide el tamaño resultante y el tiempo.
     *
     * @param nombre  nombre del formato para mostrar
     * @param bitmap  imagen a comprimir
     * @param formato formato de compresión
     * @param calidad calidad de 5 a 100 (PNG la ignora)
     * @return línea con formato, KB y milisegundos
     */
    private String medir(String nombre, Bitmap bitmap, Bitmap.CompressFormat formato, int calidad) {
        // Se comprime en memoria (no en un archivo) solo para medir cuánto ocuparía.
        // System.nanoTime() sirve para medir el tiempo que tarda.
        ByteArrayOutputStream salida = new ByteArrayOutputStream();
        long inicio = System.nanoTime();
        bitmap.compress(formato, calidad, salida);
        long ms = (System.nanoTime() - inicio) / 1_000_000;
        long kb = salida.size() / 1024;
        String linea = String.format(Locale.getDefault(), "%-5s %6d KB   %4d ms", nombre, kb, ms);
        Registro.d(linea);
        return linea;
    }

    /**
     * Guarda la foto editada en WebP en Pictures/UD3 mediante MediaStore.
     * Solo en Android 10+, donde MediaStore permite indicar la carpeta
     * (RELATIVE_PATH) sin pedir permiso de almacenamiento. Si falla, avisa al
     * usuario y borra la entrada vacía que se hubiera creado.
     */
    private void guardarEnGaleria() {
        if (bitmapActual == null) {
            Toast.makeText(this, R.string.sin_foto, Toast.LENGTH_SHORT).show();
            return;
        }
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.Q) {
            Toast.makeText(this, R.string.guardado_requiere_android10, Toast.LENGTH_SHORT).show();
            return;
        }

        int calidad = seekCalidad.getProgress() + 5;
        Bitmap.CompressFormat formatoWebp = Build.VERSION.SDK_INT >= Build.VERSION_CODES.R
                ? Bitmap.CompressFormat.WEBP_LOSSY : Bitmap.CompressFormat.WEBP;
        Bitmap bitmapFinal = hornearFiltro();

        ByteArrayOutputStream buffer = new ByteArrayOutputStream();
        bitmapFinal.compress(formatoWebp, calidad, buffer);
        byte[] datos = buffer.toByteArray();

        String nombre = "foto_" + new SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(new Date()) + ".webp";

        // MediaStore es la "base de datos" de la galería del móvil. ContentValues son
        // los datos de la nueva fila: nombre, tipo de archivo y carpeta.
        ContentValues valores = new ContentValues();
        valores.put(MediaStore.Images.Media.DISPLAY_NAME, nombre);
        valores.put(MediaStore.Images.Media.MIME_TYPE, "image/webp");
        valores.put(MediaStore.Images.Media.RELATIVE_PATH, Environment.DIRECTORY_PICTURES + "/UD3");

        // insert() crea la entrada (vacía) y devuelve su Uri; luego se escriben los
        // bytes con openOutputStream().
        Uri destino = getContentResolver().insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, valores);
        if (destino == null) {
            Registro.e("No se pudo crear la entrada en MediaStore");
            Toast.makeText(this, R.string.error_guardar, Toast.LENGTH_SHORT).show();
            return;
        }
        try (OutputStream os = getContentResolver().openOutputStream(destino)) {
            if (os == null) {
                throw new IOException("openOutputStream devolvió null");
            }
            os.write(datos);
            long kb = datos.length / 1024;
            txtGuardado.setText(getString(R.string.guardado_formato, nombre, kb));
            Registro.d("Guardada en galería: " + nombre + " (" + kb + " KB)");
        } catch (IOException e) {
            Registro.e("No se pudo escribir en MediaStore", e);
            // Si la escritura falla, la entrada creada con insert() quedaría en la
            // galería como una foto vacía: se borra.
            getContentResolver().delete(destino, null, null);
            Toast.makeText(this, R.string.error_guardar, Toast.LENGTH_SHORT).show();
        }
    }
}
