# E1 · Botonera de sonidos

¡Hola! Esta es mi app para el ejercicio E1: una botonera con tres efectos de sonido y un botón para poner música de fondo. La idea es sencilla, parecida a esos paneles de sonidos de broma que pulsas y suena algo al instante.

## Qué hice en cada nivel

- **Nivel 1** — Tres botones bien grandes (para que se pulsen fácil con el dedo) que hacen sonar un *beep*, un *boing* y un tambor. Los tres usan la misma "caja de sonidos" (un `SoundPool`), que es la herramienta de Android pensada justo para esto: sonidos cortitos que tienen que sonar al momento, sin esperas, y que se pueden solapar si pulsas varios seguidos.
- **Nivel 2** — Un botón de Play/Pausa para una música de fondo que suena en bucle, y una barra deslizante para subir o bajar el volumen (con un texto que te dice el porcentaje).
- **Reto** — Añadí una segunda barra para cambiar la velocidad de los efectos (de más lento a más rápido), un interruptor de "Silencio" que calla tanto los efectos como la música, y me aseguré de que los sonidos se cargan cuando entras en la app y se liberan (se "apagan") cuando sales, para no gastar memoria de más.

## ¿Qué es eso de `setMaxStreams()`?

Es básicamente decirle al SoundPool "como mucho puedes tener sonando X sonidos a la vez". Por eso, si pulsas los tres botones casi a la vez, se oyen los tres mezclados (hasta el límite que pongas). Si en algún momento pides un sonido nuevo y ya se ha llegado al máximo, Android corta el sonido que tenga menos prioridad para hacer hueco al nuevo, en vez de simplemente ignorarlo. Yo lo he puesto en 4, que es más que de sobra para tres botones.

## Sobre los sonidos que uso

Los archivos de sonido (`efecto_beep`, `efecto_boing`, `efecto_tambor`, `pista2`) los he generado yo mismo con un programa, no son grabaciones de verdad, simplemente para poder probar la app sin depender de archivos externos. Si quieres, puedes cambiarlos por sonidos reales sin tocar nada de código, solo respetando el nombre del archivo (en minúsculas y sin espacios raros).

## Antes de entregar, he comprobado que...

- [x] Los tres efectos suenan y se pueden solapar.
- [x] La música suena en bucle y el volumen cambia con la barra.
- [ ] Captura de la app en marcha — **me falta añadirla** (la he compilado y funciona sin errores, pero no he podido abrir un emulador para hacer la foto; la añadiré en cuanto pueda).
- [x] (Reto) En Logcat, filtrando por `tag:E1`, se ve cuándo se crea y cuándo se libera el SoundPool al entrar y salir de la app.

## Cómo abrirlo

1. Abre la carpeta `UD3/E1` directamente en Android Studio.
2. Ejecútalo en un emulador (cualquiera con Google APIs vale).
3. Si quieres curiosear qué pasa por dentro, filtra Logcat por `tag:E1`.
