# Ejercicios UD3 · Integración de contenidos multimedia

Repositorio de módulo con los ejercicios de la UD3 (PMDM, DAM 2.º) siguiendo la *Guía de ejercicios del alumnado*. Cada carpeta `UD3/E1`–`UD3/E6` es un proyecto Android Studio independiente en Java.

| Carpeta | Ejercicio | Qué construye |
|---|---|---|
| [`UD3/E1`](UD3/E1) | Botonera de sonidos | SoundPool + MediaPlayer, música de fondo con volumen |
| [`UD3/E2`](UD3/E2) | Lista de reproducción | Máquina de estados de MediaPlayer, lista circular, animación del disco |
| [`UD3/E3`](UD3/E3) | Reproductor de vídeo | Media3 ExoPlayer, subtítulos, manejo de errores |
| [`UD3/E4`](UD3/E4) | Grabadora de notas de voz | Permisos en tiempo de ejecución, MediaRecorder |
| [`UD3/E5`](UD3/E5) | Editor de fotos | Carga eficiente de bitmaps, ColorMatrix, exportación a WebP |
| [`UD3/E6`](UD3/E6) | Diario multimedia (práctica) | Combina E2–E5 en una app con menú animado |

Cada carpeta incluye su propio `README.md` con los niveles completados, las respuestas pedidas en el enunciado y las instrucciones para abrirlo.

## Cómo abrir cualquier ejercicio

1. Abre la subcarpeta correspondiente (por ejemplo `UD3/E1`) directamente como proyecto en Android Studio — **no** la raíz del repositorio, ya que cada ejercicio es un proyecto Gradle independiente.
2. Android Studio detectará automáticamente el SDK y, si falta, ofrecerá instalar la plataforma/Gradle necesarios en el primer sync.
3. Ejecuta en un emulador con imagen **Google APIs** (API 24 o superior).

## Estado de verificación

El código de los seis proyectos se ha compilado y empaquetado correctamente (`./gradlew assembleDebug`) con Android Gradle Plugin 9.5.1 / Gradle 9.6.0 / compileSdk 36. No se ha podido ejecutar en un emulador real durante la generación de este repositorio, así que las capturas de pantalla y el `logcat.txt` real de E6 quedan pendientes de añadir por el alumno (ver el checklist de cada README).
