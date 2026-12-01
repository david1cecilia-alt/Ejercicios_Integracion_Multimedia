# E2 · Lista de reproducción

Proyecto Android (Java) para el ejercicio E2 de la UD3 — Integración de contenidos multimedia.

## Niveles completados

- [x] **Nivel 1** — Barra de progreso sincronizada con la reproducción (actualizada cada 250 ms con un `Handler`); al arrastrarla (`fromUser == true`) la música salta a ese punto al soltar. Tiempo mostrado como `0:12 / 0:20`.
- [x] **Nivel 2** — Lista circular con `Pista 1`, `Pista 2` y `Pista 3` (clase `Pista` con `titulo` y `resId`). Botones Anterior/Siguiente, cabecera `2/4 · Título`, y paso automático a la siguiente pista al terminar.
- [x] **Reto** — Se añade `pista_rota` a la lista: al llegar a ella se muestra un aviso y se salta a la siguiente sin cerrar la app. El disco (`ObjectAnimator` sobre `View.ROTATION`) solo gira mientras suena, y se pausa/reanuda junto con el audio. La pista actual se conserva al girar la pantalla gracias a `onSaveInstanceState`.

## ¿Qué pasa si `onError` devuelve `false`?

Si el `OnErrorListener` devuelve `false`, el propio framework interpreta que el error **no se ha gestionado** y, como comportamiento por defecto, invoca a continuación el `OnCompletionListener` como si la pista hubiera terminado con normalidad. Esto es un problema en este ejercicio: nuestro `OnCompletionListener` también pasa a la siguiente pista, así que se duplicaría el avance (o se avanzaría dos veces) y además el `MediaPlayer` queda en estado *Error*, donde cualquier llamada que no sea `reset()` lanza `IllegalStateException`. Por eso el listener de error de este proyecto devuelve **`true`**: así le decimos al framework "ya me encargo yo", `onCompletion` no se llama, y somos nosotros quienes decidimos explícitamente saltar a la siguiente pista tras liberar y recrear el `MediaPlayer`.

## Activos de audio

`pista1`, `pista2` y `pista3` son tonos generados por software para poder probar la lista sin depender de archivos externos. `pista_rota` es un archivo con bytes aleatorios (no es un audio válido): se usa deliberadamente para comprobar que `setOnErrorListener` evita que la app se cierre.

## Comprobado antes de entregar

- [x] Barra y tiempo sincronizados.
- [x] Lista circular y paso automático.
- [x] README con la respuesta sobre `onError` (ver arriba).
- [x] (Reto) La pista rota se salta sin cerrar la app; el disco gira solo mientras suena; la pista actual se mantiene al girar la pantalla.
- [ ] Captura de la app en ejecución — **pendiente de añadir por el alumno** (compilación verificada con `./gradlew assembleDebug`, pero sin acceso a un emulador Android para capturas de pantalla).

## Cómo abrir el proyecto

1. Abre `UD3/E2` en Android Studio (Gradle JDK 17 o 21).
2. Ejecuta en un emulador con imagen Google APIs (API 24+).
3. Filtra Logcat por `tag:E2` para ver la máquina de estados del MediaPlayer.
