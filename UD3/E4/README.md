# E4 · Grabadora de notas de voz

Esta app graba una notita de voz, como las que mandas por WhatsApp, y luego te deja escucharla. Lo interesante aquí es todo el cuidado que hay que tener con el permiso del micrófono y con no liarla si algo sale mal mientras grabas.

## Qué hice en cada nivel

- **Nivel 1** — Pedí el permiso del micrófono de la forma "educada": si ya lo tienes concedido, graba directamente; si lo rechazaste una vez, antes de volver a pedirlo te explico un diálogo con el motivo (para que no parezca que te lo pido porque sí); y si ya es la primera vez, te lo pido sin rodeos. Y pase lo que pase, si dices que no, la app no se cierra ni se rompe, simplemente te avisa.
- **Nivel 2** — Al grabar, el archivo se guarda con un nombre que incluye la fecha y la hora (para que no se te pisen las notas de distintos días). El mismo botón cambia de "Grabar" a "Parar". Cuando terminas, te digo el nombre del archivo y cuánto pesa, y hay un botón para escuchar la última nota grabada.
- **Reto** — Añadí un cronómetro que cuenta mientras grabas y una barra que sube y baja según lo fuerte que hablas (el "nivel" del micrófono), para que veas que de verdad está captando sonido. Si paras la grabación demasiado rápido (menos de un segundo), la descarto y te aviso de que ha sido muy cortita. Y si sales de la app mientras grabas, la grabación se para sola, no se queda grabando a lo tonto en segundo plano.

## ¿Dónde se guarda la nota?

Se guarda en una carpeta propia de la app, así que no hace falta pedir ningún permiso extra de almacenamiento, y cuando desinstalas la app, esas notas desaparecen con ella. Si quieres verla con tus propios ojos desde Android Studio (pestaña Device Explorer), la ruta es más o menos:

```
/storage/emulated/0/Android/data/edu.pmdm.ud3.e4/files/Music/nota_AAAAMMDD_HHMMSS.m4a
```

## Antes de entregar, he comprobado que...

- [x] El permiso se pide al pulsar Grabar, y se gestionan los tres casos (directo / con explicación / denegado).
- [x] Se puede grabar y luego escuchar la nota.
- [x] Dejo apuntada aquí arriba la ruta donde se guarda el archivo.
- [x] (Reto) Se ve el medidor de nivel mientras grabas, y las grabaciones demasiado cortas se descartan solas.
- [x] Captura de la app en marcha.

## Capturas

| Permiso de micrófono | Grabando (cronómetro + nivel) | Nota grabada |
|---|---|---|
| ![Permiso de audio](capturas/captura_permiso_audio.png) | ![Grabando](capturas/captura_grabando.png) | ![Nota grabada](capturas/captura_nota_grabada.png) |

## Cómo abrirlo

1. Abre la carpeta `UD3/E4` directamente en Android Studio.
2. En el emulador, activa *Extended controls › Microphone › "Virtual microphone uses host audio input"* (si no, no te va a "oír" nada).
3. Ejecuta la app y dale permiso al micrófono cuando te lo pida.
4. Si quieres curiosear qué pasa por dentro, filtra Logcat por `tag:E4`.
