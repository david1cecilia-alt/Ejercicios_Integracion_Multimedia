# E3 · Reproductor de vídeo

Aquí hice un reproductor de vídeo, parecido a un mini YouTube: reproduce un vídeo en cuanto abres la app, tiene subtítulos, puedes pasar a otro vídeo, y si algo va mal (por ejemplo, se va internet) te avisa en vez de quedarse pillado.

## Qué hice en cada nivel

- **Nivel 1** — En cuanto abres la app, se pone a reproducir un vídeo que llevo guardado dentro del propio proyecto.
- **Nivel 2** — Añadí una lista con ese vídeo y otro más que viene de internet, botones para ir al Anterior/Siguiente, el título del vídeo que estás viendo y un texto que te dice en qué momento está ("Cargando…", "Listo", "Terminado"), para que nunca te quedes mirando una pantalla en blanco sin saber qué pasa.
- **Reto** — Puse subtítulos en español sobre el vídeo local, y si algo falla (por ejemplo, pruébalo poniendo el móvil en modo avión), aparece un mensaje que se entiende (tipo "sin conexión a internet") y un botón de **Reintentar**. También hice que, si giras la pantalla, el vídeo siga justo por donde iba, sin reiniciarse.

## Lo que se ve en el registro (Logcat) cuando lo pruebo

Si filtras por `tag:E3`, verías algo así, en este orden:

```
Estado del reproductor: Inactivo     (todavía no ha empezado)
Estado del reproductor: Cargando…    (está preparando el vídeo)
Estado del reproductor: Listo        (ya se ve y se oye)
Estado del reproductor: Terminado    (se acabó el vídeo local, y pasa al siguiente)
```

Y si provocas un error (por ejemplo cortando internet mientras ve el vídeo de la red), sale el aviso del error con su motivo, y hasta que no pulsas Reintentar, no vuelve a intentarlo.

## Sobre los vídeos que uso

El vídeo "local" es uno cortito que generé yo mismo (un patrón de color con un pitido), solo para poder probar la app sin tener que buscar un vídeo real; se puede cambiar por cualquier `.mp4` sin tocar nada de código. El vídeo "en red" es un vídeo de muestra público que se usa muchísimo para hacer pruebas de reproductores de vídeo.

## Antes de entregar, he comprobado que...

- [x] El vídeo local se ve nada más abrir la app.
- [x] La lista, los botones y el texto de estado funcionan bien.
- [x] Dejo apuntada aquí arriba la secuencia de estados que se ve en Logcat.
- [x] (Reto) Los subtítulos se ven y el botón Reintentar funciona tras un error.
- [x] Captura del vídeo local con subtítulos.
- [ ] Captura del aviso de error en el vídeo en red — **pendiente de repetir**: arreglé un bug donde el cambio de estado a "Inactivo" pisaba el mensaje de error, así que la foto antigua ya no representa el comportamiento actual.

## Captura

![Vídeo local con subtítulos en español](capturas/captura_video_local.png)

## Cómo abrirlo

1. Abre la carpeta `UD3/E3` directamente en Android Studio.
2. Ejecútalo en un emulador con conexión a internet (para que funcione el vídeo que viene de la red).
3. Si quieres curiosear qué pasa por dentro, filtra Logcat por `tag:E3`.
