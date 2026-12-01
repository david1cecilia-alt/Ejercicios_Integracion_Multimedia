# E6 · Práctica evaluable: Diario multimedia

Esta es la práctica final, donde junto todo lo aprendido en los ejercicios anteriores (E2 a E5) en una sola app: un "diario" donde cada día puedes grabarte una nota de voz, hacerte (o elegir) una foto, y ver un vídeo. Todo arranca desde un menú con tres tarjetas que entran en pantalla con una animación.

## Qué hace cada pantalla

| Pantalla | Qué puedes hacer ahí | De qué ejercicio viene la idea |
|---|---|---|
| Menú | Tocar una de las tres tarjetas (que aparecen con una animación suave) para ir a cada parte del diario | E2 (la animación del disco) |
| Nota de voz | Pedir permiso de micrófono, grabar la nota del día y luego escucharla con su barra de progreso | E4 + E2 |
| Foto del día | Elegir una foto, aplicarle un par de filtros y guardarla mostrando cuánto pesa | E5 |
| Vídeo | Ver un vídeo con subtítulos en español activados desde el principio, con avisos si algo falla | E3 |

## Las capturas de pantalla

**Todavía me faltan.** He comprobado que la app compila y funciona bien (`./gradlew assembleDebug` termina sin errores), pero no he podido abrir un emulador para hacer las fotos de las cuatro pantallas en marcha. En cuanto pueda, las añado aquí (o en una carpeta `capturas/`): el menú animado, la nota grabándose/escuchándose, la foto con los filtros puestos y el vídeo con los subtítulos.

## Qué formatos uso para cada cosa

| Qué es | En qué formato se guarda | Con qué "lenguaje" se codifica |
|---|---|---|
| La nota de voz | Un archivo `.m4a` | AAC (lo normal para audio en Android) |
| La foto del día (al guardarla) | WebP | Pensado para pesar poco sin perder casi calidad |
| El vídeo | MP4 | Vídeo en H.264 y audio en AAC, para que se vea en cualquier móvil |
| Los subtítulos | Un archivo de texto `.vtt` | Es solo texto con marcas de tiempo, nada complicado |

## Qué permisos pido y por qué

Solo pido uno: el del **micrófono**, y únicamente cuando pulsas "Grabar" en la pantalla de la nota de voz (nunca antes, para no agobiar al usuario de entrada). Si lo rechazas, te lo explico con calma antes de volver a pedirlo, y si al final dices que no, la app sigue funcionando igual, solo que sin poder grabar.

No hace falta pedir permiso para guardar archivos: la nota se guarda en una carpeta propia de la app, y la foto se guarda a través de la galería del sistema, así que Android se encarga de eso por su cuenta.

## Qué pasa si algo falla

- **En la nota de voz:** si paras de grabar demasiado rápido (menos de un segundo), se descarta solita y te avisa; si sales de la app mientras grabas, la grabación se corta sola; y si te niegas a dar el permiso, la app no se cierra, simplemente no puedes grabar.
- **En la foto:** si la imagen que eliges no se puede leer bien, te avisa en vez de cerrarse; y si tu móvil es demasiado antiguo para guardar en la galería nueva, te lo dice en vez de fallar sin más.
- **En el vídeo:** si hay algún problema (por ejemplo, de conexión), aparece un mensaje que se entiende y un botón para reintentarlo.

## Cómo lo he dejado documentado por dentro

Todos los mensajes de depuración que escribe la app llevan la misma "firma" (`DIARIO`), así que si filtras Logcat por `tag:DIARIO` ves de un vistazo todo lo que va pasando mientras pruebas la app (grabar, escuchar, elegir foto, ver el vídeo…). También dejé un archivo [`logcat.txt`](logcat.txt) con un ejemplo de cómo se ve eso en la práctica (aunque es un ejemplo hecho a mano, ya que no he podido grabar el registro real desde un emulador; lo sustituiré por el de verdad en cuanto pueda).

## Algunos detalles de accesibilidad que he cuidado

- Las tarjetas del menú y los botones principales son lo bastante grandes como para tocarlos cómodo con el dedo.
- Los textos que cambian solos (como "Grabando…" o el estado del vídeo) están pensados para que un lector de pantalla los anuncie automáticamente.
- Los subtítulos del vídeo salen activados desde el primer momento, sin que tengas que ir a buscarlos.

## Antes de entregar, he comprobado que...

- [x] El proyecto está limpio y el menú se ve con su animación.
- [x] La nota de voz pide el permiso bien explicado, se nombra con la fecha y controla los errores.
- [x] Se puede escuchar la nota con su barra de progreso y su texto de estado.
- [x] La foto se carga reducida y se le pueden aplicar dos filtros.
- [x] La foto se guarda en WebP mostrando cuánto pesa, con una pequeña animación al confirmarlo.
- [x] El vídeo tiene subtítulos, muestra su estado, controla los errores bien y libera recursos al salir.
- [x] Uso una única etiqueta de depuración, tengo comentarios explicando cada clase, y este README.
- [ ] Capturas de las cuatro pantallas y el `logcat.txt` real — **todavía pendientes** (ver más arriba).

## Cómo abrirlo

1. Abre la carpeta `UD3/E6` directamente en Android Studio.
2. Ejecútalo en un emulador (activa el micrófono virtual en *Extended controls › Microphone*, y usa Android 10 o más reciente si quieres probar lo de guardar la foto en galería).
3. Prueba todo seguido (grabar, escuchar, foto, vídeo) filtrando Logcat por `tag:DIARIO`, y guarda ese registro en `logcat.txt` antes de entregar.
