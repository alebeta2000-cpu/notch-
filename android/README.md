# Nothing Notch — Isla Dinámica para Nothing Phone (3) (Android)

Aplicación nativa ultraligera en **Kotlin + Jetpack Compose** que lleva el **Notch Dinámico estilo iPhone** al **Nothing Phone (3)** con estética **Nothing OS**, sin usar el Glyph trasero, sin tapar la hora ni los iconos de estado, y con privacidad total sin conexión a Internet.

## Características principales

- **Ajuste exacto al punch-hole (`DisplayCutout`):** Mide los márgenes seguros de la barra de estado para centrarse alrededor de la cámara frontal sin cubrir jamás la hora (izquierda) ni la batería/señal (derecha).
- **Todas tus apps y llamadas:** Compatible con **WhatsApp**, **Instagram**, **Telegram**, **Llamadas entrantes/en curso**, **Spotify / YouTube Music**, **Temporizadores** y cualquier app del sistema mediante `NotificationListenerService`.
- **Ligero y fluido:** Basado en eventos del sistema (sin sondeo en segundo plano ni sensores Glyph), transiciones suaves a 120 Hz.
- **Seguro y privado por diseño:**
  - Sin permiso `INTERNET`: ningún mensaje, llamada o notificación sale de tu teléfono.
  - Sin almacenamiento en disco de notificaciones: todo vive únicamente en memoria temporal mientras está en pantalla.
  - **Modo privacidad en pantalla de bloqueo:** oculta el texto de WhatsApp/Instagram cuando el teléfono está bloqueado (`KeyguardManager`).

## Cómo compilar

1. Abre la carpeta `/android` en Android Studio.
2. Conecta tu **Nothing Phone (3)** por USB.
3. Ejecuta `./gradlew assembleDebug` o pulsa **Run 'app'**.
