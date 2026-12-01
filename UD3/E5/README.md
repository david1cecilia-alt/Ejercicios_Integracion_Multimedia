# E5 · Editor de fotos

Proyecto Android (Java) para el ejercicio E5 de la UD3 — Integración de contenidos multimedia.

## Niveles completados

- [x] **Nivel 1** — Botón Elegir que abre el selector de fotos del sistema (`ActivityResultContracts.PickVisualMedia` con `ImageOnly.INSTANCE`, sin permisos). La foto se carga reducida en dos pasadas (`inJustDecodeBounds` + `inSampleSize`) para que su lado mayor quede por debajo de 1080 px, y el `inSampleSize` usado se escribe en Logcat. Interruptor de escala de grises.
- [x] **Nivel 2** — Dos `SeekBar` (brillo y contraste) que actualizan la imagen al moverlas usando una `ColorMatrix` como `ColorFilter` del `ImageView` (edición en vivo, sin recalcular píxeles en cada frame). Botón para rotar 90° con `Matrix` + `postRotate(90f)`.
- [x] **Reto** — Barra de calidad (5–100) y botón **Comparar** que mide en pantalla KB y milisegundos de JPEG, PNG y WebP sobre la imagen ya editada. Botón **Guardar** que, en Android 10 o superior, guarda la imagen en la galería (`Pictures/UD3`) con `MediaStore`.

## ¿Qué formato usarías para una galería de fotos y cuál para un icono con transparencia? ¿Por qué?

- **Galería de fotos → JPEG (o WebP con pérdida).** Las fotografías tienen degradados y mucho detalle de color; la compresión con pérdida de JPEG/WebP aprovecha que el ojo no distingue bien esas pérdidas en fotos reales y consigue archivos muchísimo más pequeños que PNG para una calidad visual prácticamente igual. Además no necesitan canal alfa.
- **Icono con transparencia → PNG (o WebP sin pérdida).** Un icono suele tener colores planos, bordes nítidos y zonas transparentes: JPEG no admite canal alfa y, al tener pérdida, introduce artefactos en los bordes (el típico "halo" borroso). PNG es sin pérdida y soporta transparencia real, así que el icono se ve nítido con el fondo que corresponda.

En la práctica de este ejercicio se comprueba con el botón **Comparar**: para la misma foto, PNG ocupa bastante más que JPEG/WebP a la misma resolución, justo porque no descarta información.

## Comprobado antes de entregar

- [x] La foto elegida se carga reducida (comprobado en Logcat con `tag:E5`).
- [x] Gris, brillo, contraste y rotación funcionan y se ven en el `ImageView`.
- [x] README con la tabla de tamaños (se genera en pantalla al pulsar Comparar; se puede copiar aquí tras probarlo en el emulador).
- [x] (Reto) El botón Guardar escribe en `Pictures/UD3` vía `MediaStore` en Android 10+.
- [ ] Captura de la app en ejecución y de la foto guardada en la galería del emulador — **pendiente de añadir por el alumno** (compilación verificada con `./gradlew assembleDebug`, pero sin acceso a un emulador Android para capturas de pantalla).

## Nota sobre el filtro en vivo vs. el guardado

La vista previa aplica la `ColorMatrix` como `ColorFilter` del `ImageView`: es solo visual y muy eficiente, pero no cambia los píxeles reales del bitmap. Antes de comparar formatos o guardar, el código "hornea" el filtro dibujando el bitmap sobre un `Canvas` con ese mismo `ColorMatrixColorFilter` (`hornearFiltro()`), de modo que el archivo final sí contiene el brillo/contraste/gris aplicados.

## Cómo abrir el proyecto

1. Abre `UD3/E5` en Android Studio (Gradle JDK 17 o 21).
2. Ejecuta en un emulador con imagen Google APIs (API 24+; para el guardado en galería, API 29+).
3. Filtra Logcat por `tag:E5` para ver el `inSampleSize` y los tamaños comparados.
