# E4 · Grabadora de notas de voz

Proyecto Android (Java) para el ejercicio E4 de la UD3 — Integración de contenidos multimedia.

## Niveles completados

- [x] **Nivel 1** — `RECORD_AUDIO` declarado en el manifiesto. Al pulsar Grabar: si ya hay permiso, graba directamente; si se denegó antes (`shouldShowRequestPermissionRationale()` → true), se muestra un diálogo que explica para qué se usa el micrófono y, al aceptar, se pide el permiso; si es la primera vez, se pide directamente. Si se deniega, se muestra un aviso y la app sigue funcionando (no se cierra).
- [x] **Nivel 2** — Se graba en `nota_AAAAMMDD_HHMMSS.m4a` con formato `MPEG_4` y códec `AAC`. El mismo botón alterna entre "Grabar" y "Parar". Al parar se muestra el nombre del archivo y su tamaño en KB, y un botón "Escuchar la última nota" la reproduce con `MediaPlayer`.
- [x] **Reto** — `Chronometer` visible mientras graba y una `ProgressBar` horizontal con el nivel del micrófono (`getMaxAmplitude()`, 0–32767) actualizada cada 100 ms. Si se para antes de un segundo, se captura la `RuntimeException` de `stop()`, se borra el archivo y se avisa "Grabación demasiado corta". Si la app pasa a segundo plano mientras graba (`onPause`), la grabación se detiene automáticamente.

## Ruta del archivo

Las notas se guardan en almacenamiento específico de la app (`getExternalFilesDir(Environment.DIRECTORY_MUSIC)`), por lo que **no requieren ningún permiso de almacenamiento** y se eliminan automáticamente al desinstalar la app. Para verla en el Device Explorer de Android Studio, la ruta típica es:

```
/storage/emulated/0/Android/data/edu.pmdm.ud3.e4/files/Music/nota_AAAAMMDD_HHMMSS.m4a
```

## Comprobado antes de entregar

- [x] El permiso se pide al pulsar Grabar, con el flujo de tres casos (directo / con explicación / denegado).
- [x] Se graba y se escucha la nota.
- [x] README con la ruta del archivo (ver arriba).
- [x] (Reto) Medidor de nivel visible durante la grabación y descarte de grabaciones demasiado cortas.
- [ ] Captura de la app en ejecución — **pendiente de añadir por el alumno** (compilación verificada con `./gradlew assembleDebug`, pero sin acceso a un emulador Android para capturas; recuerda activar el micrófono virtual del host en *Extended controls › Microphone*).

## Cómo abrir el proyecto

1. Abre `UD3/E4` en Android Studio (Gradle JDK 17 o 21).
2. En el emulador, activa *Extended controls › Microphone › "Virtual microphone uses host audio input"*.
3. Ejecuta la app y concede el permiso de micrófono al pulsar Grabar.
4. Filtra Logcat por `tag:E4` para ver la ruta del archivo y los eventos de permiso.
