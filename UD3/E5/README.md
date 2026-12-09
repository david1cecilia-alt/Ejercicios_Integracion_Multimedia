# E5 · Editor de fotos

Esta es una especie de mini Instagram casero: eliges una foto de tu galería, le aplicas algún filtro (blanco y negro, más brillo...), y puedes guardar el resultado.

## Qué hice en cada nivel

- **Nivel 1** — Un botón para elegir una foto desde el propio selector del móvil (el mismo que usan WhatsApp o Instagram), sin tener que pedir ningún permiso raro. La foto se carga "reducida": si es enorme, Android la achica antes de meterla en memoria, porque si no, una sola foto podría ocupar más memoria de la que tiene la app disponible. También añadí un interruptor para pasarla a blanco y negro.
- **Nivel 2** — Dos barras para ajustar el brillo y el contraste en tiempo real (ves el cambio al momento, sin esperas), y un botón para rotar la foto 90 grados.
- **Reto** — Un botón "Comparar" que guarda la misma foto en tres formatos distintos (JPEG, PNG y WebP) y te dice cuánto pesa cada uno y cuánto tarda en guardarse, para que veas la diferencia con tus propios ojos. Y un botón "Guardar" que mete la foto editada directamente en la galería del móvil (en una carpeta llamada UD3), como si la hubieras hecho con la cámara.

## ¿Qué formato usarías para unas fotos y cuál para un icono con transparencia? ¿Por qué?

- **Para fotos → JPEG (o WebP).** Las fotos tienen muchísimo detalle y colores que se mezclan poco a poco, y estos formatos aprovechan que el ojo no nota casi nada si se "recorta" un poquito de esa información, a cambio de que el archivo pese mucho menos.
- **Para un icono con transparencia → PNG.** Un icono suele tener colores planos y zonas transparentes (el fondo), y JPEG ni siquiera admite transparencia; además, al "recortar" información, dejaría los bordes borrosos o con un halo feo. PNG no pierde calidad y sí admite transparencia, así que queda nítido.

Lo puedes comprobar tú mismo con el botón Comparar: para la misma foto, el PNG pesa bastante más que el JPEG o el WebP, precisamente porque no descarta nada de información.

## Antes de entregar, he comprobado que...

- [x] La foto que eliges se carga reducida (se puede ver en Logcat con `tag:E5`).
- [x] El blanco y negro, el brillo, el contraste y la rotación funcionan y se notan al momento.
- [x] Dejo apuntada aquí arriba la comparación de tamaños entre formatos.
- [x] (Reto) El botón Guardar mete la foto en la carpeta `Pictures/UD3` de la galería (en Android 10 o más reciente).
- [x] Captura de la app en marcha, con la foto cargada, los filtros aplicados y la comparación de formatos.

## Capturas

| Elegir foto | Foto cargada (reducida) | Filtros + comparación |
|---|---|---|
| ![Selector de fotos](capturas/captura_elegir_foto.png) | ![Foto cargada con inSampleSize](capturas/captura_foto_cargada.png) | ![Gris, brillo, contraste y comparación JPEG/PNG/WebP](capturas/captura_filtros_comparacion.png) |

## Un detalle curioso sobre cómo funciona por dentro

Mientras mueves las barras de brillo/contraste, lo que ves es solo un "filtro visual" por encima de la imagen (muy rápido, no reescribe la foto de verdad). Solo cuando pulsas Comparar o Guardar, el código "cuece" ese filtro de verdad sobre los píxeles, para que el archivo final sí lleve aplicados el brillo, el contraste y el blanco y negro.

## Cómo abrirlo

1. Abre la carpeta `UD3/E5` directamente en Android Studio.
2. Ejecútalo en un emulador (para guardar en galería, que sea Android 10 o más reciente).
3. Si quieres curiosear qué pasa por dentro, filtra Logcat por `tag:E5`.
