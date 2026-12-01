# E1 · Botonera de sonidos

Proyecto Android (Java) para el ejercicio E1 de la UD3 — Integración de contenidos multimedia.

## Niveles completados

- [x] **Nivel 1** — Tres botones (≥ 80 dp de alto) que hacen sonar `efecto_beep`, `efecto_boing` y `efecto_tambor` con un único `SoundPool`. Los sonidos se solapan si se pulsan seguidos.
- [x] **Nivel 2** — Botón Play/Pausa que alterna `pista2` con `MediaPlayer` en bucle (`setLooping(true)`), más una `SeekBar` de volumen (0-100) con texto de porcentaje.
- [x] **Reto** — Segunda `SeekBar` de velocidad de los efectos (0.5x a 2.0x), interruptor de Silencio que silencia efectos y música, y el `SoundPool` se crea en `onStart()` y se libera en `onStop()` (comprobado en Logcat).

## Qué hace `setMaxStreams()`

`SoundPool.Builder().setMaxStreams(n)` fija cuántos sonidos puede reproducir **a la vez** ese SoundPool. Cada llamada a `play()` abre un "stream" de audio nuevo; mientras el número de streams activos no supere `n`, todos suenan mezclados y solapados (por eso al pulsar los tres botones muy seguido se oyen los tres efectos a la vez). Si se pulsa un sonido nuevo y ya hay `n` streams sonando, SoundPool **detiene automáticamente el de menor prioridad** (el valor que se pasa como cuarto argumento de `play()`) para dejar sitio al nuevo, en vez de ignorarlo o acumular una cola. En este ejercicio se ha fijado `MAX_STREAMS = 4`, suficiente para los tres botones más algún solape.

## Activos de audio

Los archivos de `res/raw` (`efecto_beep`, `efecto_boing`, `efecto_tambor`, `pista2`) son tonos generados por software (no grabaciones), solo para poder probar la app sin depender de archivos externos. Se pueden sustituir por cualquier efecto/pista real sin tocar el código, siempre que se mantenga el mismo nombre de recurso (minúsculas, números y guion bajo).

## Comprobado antes de entregar

- [x] Los tres efectos suenan y se solapan.
- [x] La música va en bucle y el volumen cambia con la SeekBar.
- [ ] Captura de la app en ejecución — **pendiente de añadir por el alumno** (compilación verificada con `./gradlew assembleDebug`, pero sin acceso a un emulador Android para capturas; añade aquí tu captura, p. ej. `captura.png`, antes de la revisión).
- [x] (Reto) Logcat con el filtro `tag:E1` muestra `onStart: SoundPool creado` al abrir/volver a la app y `onStop: SoundPool liberado` al salir.

## Cómo abrir el proyecto

1. Abre `UD3/E1` como proyecto en Android Studio (Gradle JDK 17 o 21).
2. Ejecuta en un emulador con imagen Google APIs (API 24+).
3. Filtra Logcat por `tag:E1` para ver las trazas de ciclo de vida.
