# E6 · Práctica evaluable: Diario multimedia

Proyecto Android (Java) para la práctica evaluable de la UD3 — Integración de contenidos multimedia.

## Descripción

Una app con un **menú** de tres tarjetas grandes que entran con una animación escalonada (deslizar + aparecer) y tres pantallas, cada una reutilizando lo construido en E2-E5:

| Pantalla | Qué hace | Reutiliza |
|---|---|---|
| Menú (`MenuActivity`) | Tres tarjetas animadas que navegan a cada pantalla | Animación de E2 (`ObjectAnimator`/`ViewPropertyAnimator`) |
| Nota de voz (`NotaVozActivity`) | Pide permiso, graba la nota del día (nombre con fecha) y la reproduce con barra de progreso y estados | E4 (MediaRecorder) + E2 (barra de progreso) |
| Foto del día (`FotoDiaActivity`) | Elige foto, la carga reducida, aplica dos filtros (brillo y escala de grises) y la guarda en WebP mostrando su tamaño, con transición animada | E5 |
| Vídeo (`VideoActivity`) | Reproduce el vídeo local con subtítulos en español activos por defecto, estado visible y errores controlados | E3 |

## Capturas

**Pendiente de añadir por el alumno.** Este proyecto se ha generado sin acceso a un emulador Android real, así que no hay capturas de pantalla reales de las cuatro pantallas. Antes de la entrega, añade aquí (o en una carpeta `capturas/`) una captura de: el menú animado, la nota de voz grabada/reproduciéndose, la foto con filtros aplicados y el vídeo con subtítulos.

## Tabla de formatos usados

| Contenido | Contenedor | Códec | Notas |
|---|---|---|---|
| Nota de voz | MP4 (`.m4a`) | AAC | `MediaRecorder.OutputFormat.MPEG_4` + `MediaRecorder.AudioEncoder.AAC` |
| Foto del día (guardada) | WebP | WebP con pérdida (`WEBP_LOSSY` en Android 11+, `WEBP` como alias en versiones anteriores) | Calidad fija de 85 al guardar |
| Vídeo | MP4 | Vídeo H.264 (AVC) + audio AAC | Generado con `libx264`/`aac`, perfil *baseline* para máxima compatibilidad |
| Subtítulos | WebVTT (`.vtt`) | Texto plano con marcas de tiempo | `MimeTypes.TEXT_VTT`, idioma `es`, `SELECTION_FLAG_DEFAULT` |

## Permisos y por qué

| Permiso | Para qué | Cuándo se pide |
|---|---|---|
| `RECORD_AUDIO` | Grabar la nota de voz del día con `MediaRecorder` | En tiempo de ejecución, al pulsar "Grabar", con el patrón de tres casos (directo / con explicación si ya se denegó / mensaje si se deniega, sin cerrar la app) |

No se piden permisos de almacenamiento: la nota se guarda en `getExternalFilesDir()` (específico de la app) y la foto se guarda vía `MediaStore` (almacenamiento con ámbito, sin `WRITE_EXTERNAL_STORAGE`). El selector de fotos (`PickVisualMedia`) tampoco requiere permisos.

## Errores controlados

- **Nota de voz:** si `MediaRecorder.stop()` lanza `RuntimeException` (grabación de menos de un segundo), se captura, se borra el archivo y se avisa "Grabación demasiado corta"; si la app pasa a segundo plano mientras graba (`onPause`), la grabación se detiene; si se deniega el permiso de micrófono, se avisa y la app sigue funcionando; errores de `MediaPlayer` al reproducir se gestionan con `setOnErrorListener` devolviendo `true` (ver explicación en el README de E2).
- **Foto del día:** si `BitmapFactory` no puede decodificar la imagen elegida, se captura la `IOException` y se avisa sin cerrar la app; si el dispositivo es anterior a Android 10, se avisa de que el guardado en galería requiere una versión más reciente en lugar de fallar.
- **Vídeo:** los errores de `ExoPlayer` (`Player.Listener#onPlayerError`) se traducen a un mensaje legible según `error.errorCode` (red, formato no compatible, u otro) y se ofrece un botón **Reintentar** que llama a `player.prepare()`.

## Etiqueta de depuración y Javadoc (CE h)

Todas las trazas usan la etiqueta única `DIARIO` a través de la clase `Registro` (`Registro.d()` / `Registro.e()`), filtrable en Logcat con `tag:DIARIO`. Cada clase (`MenuActivity`, `NotaVozActivity`, `FotoDiaActivity`, `VideoActivity`, `Registro`) tiene un comentario Javadoc explicando qué hace y qué criterios de evaluación trabaja. Ver [`logcat.txt`](logcat.txt) para un ejemplo del formato de las trazas (sustitúyelo por el logcat real de una prueba completa antes de entregar).

## Accesibilidad

- `contentDescription` en las tarjetas del menú y en el `ImageView` de la foto.
- Las tarjetas del menú y los botones principales miden 48 dp o más de alto.
- Los textos de estado (`txtEstado` en nota de voz y vídeo) usan `android:accessibilityLiveRegion="polite"` para que un lector de pantalla anuncie los cambios.
- Los subtítulos del vídeo están activos por defecto (`SELECTION_FLAG_DEFAULT`).

## Fuentes oficiales

- Android Developers · MediaRecorder overview
- Android Developers · Selector de fotos (Photo Picker)
- Android Developers · ColorMatrix (referencia)
- Android Developers · Bitmap.CompressFormat (referencia)
- Android Developers · Media3 ExoPlayer: media items y subtítulos
- Android Developers · Animación de propiedades
- Android Developers · Hacer apps más accesibles
- Android Developers · Logcat

## Cómo abrir el proyecto

1. Abre `UD3/E6` en Android Studio (Gradle JDK 17 o 21).
2. Ejecuta en un emulador con imagen Google APIs (API 24+; API 29+ para guardar en galería); activa el micrófono virtual en *Extended controls › Microphone*.
3. Filtra Logcat por `tag:DIARIO` durante una prueba completa (grabar, escuchar, foto, vídeo) y vuelca esa traza a `logcat.txt` antes de entregar.

## Autoevaluación (checklist de la rúbrica)

- [x] 1 · Proyecto limpio con menú animado.
- [x] 2 · Nota de voz: permiso con explicación, nombre por fecha, errores controlados.
- [x] 3 · Nota de voz: reproducción con barra de progreso y estados.
- [x] 4 · Foto: carga reducida y dos filtros con `ColorMatrix`.
- [x] 5 · Foto: guardado en WebP con tamaño y transición animada.
- [x] 6 · Vídeo: subtítulos, estado, errores y ciclo de vida (`onStart`/`onStop`).
- [x] 7 · Depuración y documentación: etiqueta propia, Javadoc, README, `logcat.txt` (de ejemplo, pendiente de sustituir por uno real).
- [ ] Capturas de las cuatro pantallas — **pendientes de añadir por el alumno** (compilación verificada con `./gradlew assembleDebug`, pero sin acceso a un emulador Android para capturas ni para el `logcat.txt` real).
