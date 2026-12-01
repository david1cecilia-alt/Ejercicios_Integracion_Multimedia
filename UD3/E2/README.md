# E2 · Lista de reproducción

Para este ejercicio hice un reproductor de música sencillo con varias canciones, con su barra de progreso, sus botones de Anterior/Siguiente y un disco que gira mientras suena, como un tocadiscos.

## Qué hice en cada nivel

- **Nivel 1** — Una barra que avanza sola mientras suena la canción (se actualiza cada poco tiempo), y si la arrastras con el dedo, la canción salta directamente a ese punto. Debajo se ve el tiempo tipo `0:12 / 0:20`.
- **Nivel 2** — Una lista de tres canciones que funciona en bucle: si estás en la última y pulsas Siguiente, vuelve a la primera. Arriba se ve algo como "2/3 · Pista 2". Y cuando una canción termina, empieza sola la siguiente, sin que tengas que tocar nada.
- **Reto** — Metí a propósito una canción "rota" (un archivo que no es audio de verdad) para comprobar que, si algo falla, la app no se cierra ni se queda colgada: simplemente avisa y pasa a la siguiente. También hice que el disco solo gire mientras la música suena de verdad (se para si pausas), y que si giras el móvil, la app se acuerde de qué canción estaba sonando.

## ¿Qué pasaría si no avisara del error?

Cuando algo falla al reproducir un audio, Android te pregunta "oye, ¿te encargas tú de este error o lo trato yo como si la canción hubiera terminado normal?". Si le dices que no te encargas tú, Android se lía: piensa que la canción acabó bien y dispara también el aviso de "canción terminada", así que acabarías saltando de canción dos veces por el mismo fallo, y encima el reproductor se queda en un estado raro del que cuesta recuperarse. Por eso, en mi código, cuando detecto un error le digo a Android "tranquilo, ya me encargo yo", y soy yo quien decide pasar a la siguiente canción con calma.

## Sobre las canciones que uso

`pista1`, `pista2` y `pista3` son tonos generados por mí, no canciones de verdad, solo para poder probar la app sin depender de archivos externos. `pista_rota` directamente no es un audio válido, la metí a propósito para forzar el error y comprobar que todo sigue funcionando bien.

## Antes de entregar, he comprobado que...

- [x] La barra y el tiempo van sincronizados con la música.
- [x] La lista es circular y pasa sola de canción.
- [x] Dejo explicado aquí arriba qué pasa si no se gestiona el error.
- [x] (Reto) La canción rota se salta sin que la app se cierre; el disco gira solo cuando toca; y si giras la pantalla, sigue sonando la misma canción.
- [ ] Captura de la app en marcha — **me falta añadirla** (la he compilado y funciona sin errores, pero no he podido abrir un emulador para hacer la foto; la añadiré en cuanto pueda).

## Cómo abrirlo

1. Abre la carpeta `UD3/E2` directamente en Android Studio.
2. Ejecútalo en un emulador (cualquiera con Google APIs vale).
3. Si quieres ver por dentro qué va pasando, filtra Logcat por `tag:E2`.
