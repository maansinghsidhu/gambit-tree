# GambitTree — Árbol de repertorio de ajedrez offline, entrenamiento SM-2 y cuaderno de novedades

**GambitTree** (`com.northfield.gambittree`) es un estudio de repertorio de aperturas de ajedrez offline, diseñado con Kotlin nativo, Jetpack Compose, Material 3, Room y gráficos personalizados `Canvas` de Compose.

## Características principales
- **Tablero y árbol de variantes colapsable de doble panel**: Tablero de ajedrez vectorial interactivo vinculado a un gráfico de árbol PGN colapsable con zoom por pellizco (`VariationTreeCanvas`).
- **Motor de ajedrez y PGN en Kotlin puro**: Validación completa de movimientos legales, análisis FEN, importación/exportación PGN con variantes anidadas RAV `( ... )`, anotaciones NAG (`!`, `?`, `!!`, `!?`), dibujo de flechas tácticas y detección determinista de transposiciones Zobrist de 64 bits.
- **Entrenador de líneas con repetición espaciada SM-2**: Entrena líneas de blancas o negras pendientes con respuestas automáticas del oponente, pistas, seguimiento de rachas y programación de intervalos.
- **Android Share Target y widget Glance**: Recibe archivos `.pgn` o texto PGN directamente desde cualquier app mediante la hoja de compartir de Android, además de un widget de pantalla de inicio Jetpack Glance para entrenamientos diarios con un solo toque.
- **Funciones Pro (Google Play Billing v8)**:
  - Libros de repertorio ilimitados y matriz completa de transposición y mapa de calor de precisión por variación.
  - **Gemini 2.5 Flash** (`com.google.firebase:firebase-ai`) anotador estratégico de rupturas de peones y advertencias de celadas (con respaldo heurístico posicional offline determinista).
  - Folleto de estudio de aperturas en PDF personalizado y exportación ZIP de múltiples capítulos PGN/CSV.
  - Copia de seguridad en la nube opcional multidispositivo mediante Google Credential Manager + Firebase Auth con ámbito de inquilino + Cloud Firestore con nombre.

## Compilar desde el código fuente
```bash
./gradlew spotlessCheck detekt lintDebug testDebugUnitTest
./gradlew assembleDebug
```

## Privacidad
La edición de repertorios, el análisis PGN y el entrenamiento SM-2 se ejecutan 100 % offline en el dispositivo, sin anuncios y sin inicio de sesión obligatorio. Consulta [PRIVACY_POLICY.es.md](PRIVACY_POLICY.es.md).
