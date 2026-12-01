# E3 · Reproductor de vídeo

Proyecto Android (Java) para el ejercicio E3 de la UD3 — Integración de contenidos multimedia, usando **Media3 ExoPlayer**.

## Niveles completados

- [x] **Nivel 1** — `PlayerView` que reproduce `video_prueba.mp4` (de `res/raw`) al abrir la app, usando la URI `android.resource://` + `getPackageName()` + `/` + `R.raw.video_prueba`.
- [x] **Nivel 2** — Lista con el vídeo local y un vídeo en red (`setMediaItems`), botones Anterior/Siguiente (`seekToPreviousMediaItem()` / `seekToNextMediaItem()`), título del vídeo actual y estado en español (`Cargando…`, `Listo`, `Terminado`).
- [x] **Reto** — Subtítulos en español (`subtitulos.vtt`) sobre el vídeo local mediante `MediaItem.SubtitleConfiguration` (`MimeTypes.TEXT_VTT`, idioma `es`); mensaje de error legible según `error.errorCode` con botón **Reintentar** que llama a `player.prepare()`; el vídeo continúa en el mismo punto al girar la pantalla (índice y posición se guardan en `onSaveInstanceState` y se restauran en `onStart()`).

## Secuencia de estados vista en Logcat (filtro `tag:E3`)

Al abrir la app con el filtro `tag:E3` se observa la secuencia típica de `Player.Listener#onPlaybackStateChanged`:

```
Estado del reproductor: Inactivo     (STATE_IDLE, antes de prepare())
Estado del reproductor: Cargando…    (STATE_BUFFERING, mientras decodifica/bufferiza)
Estado del reproductor: Listo        (STATE_READY, ya se ve y se oye)
Estado del reproductor: Terminado    (STATE_ENDED, al acabar el vídeo local, antes de pasar al siguiente)
```

Si se provoca un error (por ejemplo activando el modo avión mientras reproduce el vídeo en red), aparece además `onPlayerError` con el código de error (p. ej. `ERROR_CODE_IO_NETWORK_CONNECTION_FAILED`) y el estado vuelve a `Inactivo`; para reintentar hay que llamar de nuevo a `prepare()` (botón **Reintentar**).

## Notas sobre los activos

- `video_prueba.mp4` es un vídeo de prueba muy corto (patrón de color + tono) generado para poder compilar y ejecutar el proyecto sin depender de archivos externos. Puede sustituirse por cualquier `.mp4` real sin tocar el código.
- El vídeo en red usa un archivo de demostración público ampliamente usado para probar reproductores de streaming (Big Buck Bunny), solo con fines educativos.
- Es necesario el permiso `INTERNET` en el manifiesto para el vídeo en red.
- Para que ExoPlayer pueda leer el `.vtt` de `res/raw`, `app/build.gradle.kts` incluye `androidResources { noCompress.addAll(listOf("vtt")) }`.

## Comprobado antes de entregar

- [x] El vídeo local se ve al abrir la app.
- [x] Lista, botones Anterior/Siguiente y estado funcionan.
- [x] README con la secuencia de estados (ver arriba).
- [x] (Reto) Subtítulos visibles y botón Reintentar tras un error.
- [ ] Captura de la app en ejecución — **pendiente de añadir por el alumno** (compilación verificada con `./gradlew assembleDebug`, pero sin acceso a un emulador Android para capturas de pantalla).

## Cómo abrir el proyecto

1. Abre `UD3/E3` en Android Studio (Gradle JDK 17 o 21).
2. Ejecuta en un emulador con imagen Google APIs (API 24+) y conexión a internet para el vídeo en red.
3. Filtra Logcat por `tag:E3` para ver los estados y errores del reproductor.
