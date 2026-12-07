# 🎯 Luna Fetch — Roadmap

Plan de trabajo, objetivos de producto y hoja de ruta estratégica del proyecto.

> **Regla del roadmap:** El Roadmap reúne la visión general del producto y las ideas por estado. Las tareas activas de compilación, pruebas y fases técnicas se gestionan en [TASKS.md](file:///d:/Proyectos/biglexj/Luna---Fetch/TASKS.md). Una vez validada y completada una tarea en TASKS.md, pasa a ROADMAP.md dentro de la sección **Completado** (`- [x] **vX.X.X**`).

---

## 🔴 Pendientes activos

- [ ] **Selección Fina de Colecciones**: Interfaz para seleccionar elementos específicos individuales dentro de una playlist de YouTube o TikTok antes de descargar.
- [ ] **Gestión de yt-dlp y FFmpeg**: Panel visual de actualización y control de canal (Stable/Nightly) en Ajustes.
- [ ] **Cola de Descargas Simultáneas**: Gestión de descargas en paralelo con límite configurable en la interfaz. *(La cola secuencial de enlaces ya está implementada: los envíos de la extensión, Synapse y el historial se procesan de uno en uno, con estado visible en la interfaz.)*
- [ ] **Verificación de Integridad Profunda**: Comprobar la cabecera del contenedor y el tamaño esperado por duración para distinguir corrupción real de una descarga simplemente vacía. *(La regla básica ya está implementada: el archivo se considera dañado si existe pero tiene cero bytes, y se rehace y reemplaza en el mismo sitio.)*
- [x] **Extractor Nativo Suno AI**: Descarga directa de audio/video de canciones de Suno AI con metadatos ID3 y letras sincronizadas (.lyrics.txt).
- [x] **Importador de Listas de Suno**: La extensión publica en lote la lista abierta de Suno, captura el enlace público de cada canción sin copiarlo a mano y la envía a Luna Fetch en un solo envío, con cookies de sesión para leer también la ficha de las canciones privadas.
- [x] **Carpetas por Tipo de Medio**: Cada descarga se ordena en la subcarpeta `Música` o `Videos` de la carpeta elegida, en escritorio y Android, con aviso en la interfaz del destino que se usará. Los nombres son los de la biblioteca del usuario, de modo que el material de la aplicación queda junto al que ya tenía.
- [x] **Soporte Suno Actualizado**: La ficha de Suno se lee del payload real de la página, de modo que el título, el autor, el alias, el estilo, la letra y la portada son los auténticos, y la carátula queda incrustada en el archivo de audio.
- [x] **Hover con Radio en las Tarjetas**: La indicación de hover y de presión de las tarjetas pulsables respeta el radio de sus esquinas.
- [ ] **Transcodificación de Audio de Suno en Android**: El motor de Android no expone un ejecutable de FFmpeg, por lo que el audio de Suno se conserva en MP4 original en lugar de convertirse a MP3/M4A/FLAC/WAV.
- [x] **Diagnósticos y Logs Persistentes (48 Horas)**: Almacenamiento local de errores e incidentes técnicos con TTL de 48h y botón de exportación en un clic en la interfaz.
- [x] **Resiliencia en Extracción de TikTok**: Mitigación de bloqueos de impersonación y status code 0 mediante fallback de endpoints API y cookies de navegador.
- [x] **Pruebas Físicas Android**: Validación de descargas reales en dispositivos Android físicos por ABI (ARM64, ARM32, x86_64).
- [ ] **Empaquetado Linux**: Pruebas de instalación y ejecución en paquetes DEB/RPM.
- [x] **Comprobación del Importador de Suno en la Sesión Real**: Ejecutar el importador sobre la lista «Espacio Vtuber» con la extensión cargada en el navegador y confirmar la llegada de los MP3 a `<destino>/Música/` con portada y letra.
- [ ] **Liberación de Ranuras en Suno**: Endpoint opcional que borra la canción en Suno una vez verificado que el archivo local existe y pesa lo esperado. *Destructivo e irreversible en el servicio: solo se implementa si Biglex lo pide de forma explícita.*

---

## 🟡 Intermedio (Prioridad Media/Baja)

- [ ] **Estrategia de Agrupación de Versiones**: Mantener publicaciones estables y evitar incrementar versiones menores de parche por correcciones diminutas individuales.

---

## ⚪ Descartado / En Pausa

- ⏸️ **Filtros e Historial persistente avanzado**: Búsqueda por nombre y ordenación en historial descartados por baja utilidad práctica.
- ⏸️ **Sincronización LAN**: Sincronización entre dispositivos en red local puesta en pausa por complejidad/utilidad no prioritaria.
- ⏸️ **Licenciamiento GPL 3.0 / Tiendas**: Eliminado en favor de distribución libre open-source sin requisitos de tiendas oficiales.
- ⏸️ **Empaquetado MSIX y Microsoft Store**: Descartado en favor de la distribución directa en EXE/MSI con manifiesto Winget.
- ⏸️ **APK Universal Android y AAB**: Descartado en favor de APKs optimizados y firmados por ABI.

---

## 🟢 Completado

- [x] **v1.3.1** — 2026-12-06
  - Navegación móvil optimizada: barra inferior de 3 pestañas (Descargas, Cola, Historial) y menú superior derecho (`⋮`) con accesos separados a Ajustes, Synapse y Acerca de.
  - Carga instantánea del historial mediante comprobación asíncrona de archivos en segundo plano, caché por sesión y consultas SAF ligeras en Android.
  - Selector de tema **Aurora** y **Clásico**, mejoras de restauración de ventana en escritorio y renovación visual de la pantalla de aplicaciones abiertas del instalador Windows.
  - Ajustes visuales en tarjetas móviles y placeholder general en el campo de enlace.

- [x] **v1.3.0** — 2026-11-08
  - Rediseño de navegación con NavigationRail adaptable conforme a Material 3 Expressive y diálogo de Ajustes integrado en pantalla completa (General, Sincronización Synapse y Acerca de).
  - Empaquetado nativo para Windows con instalador Inno Setup (Biglex Modern UI 2.0), instalación por usuario sin requerir elevación en `%LOCALAPPDATA%\Programs\LunaFetch` y soporte de esquinas redondeadas y temas claro/oscuro.
  - Integración nativa con Suno AI: importador de listas abiertas desde la extensión del navegador, extracción de metadatos auténticos con carátula incrustada, soporte de cookies de sesión para pistas privadas y control opcional de descarga de letras con omisión para instrumentales.
  - Descarga robusta de colecciones y playlists con selección individual de máxima resolución y continuidad ante elementos eliminados o privados (`--ignore-errors`).
  - Clasificación automática de archivos por tipo de medio en carpetas estándar `Música` y `Videos` en escritorio y Android.
  - Paginación dinámica en las pantallas de Cola e Historial adaptada a la altura de la ventana sin scroll vertical innecesario.
  - Servidor local HTTP de la extensión robustecido mediante lectura de bytes UTF-8 con Content-Length y endpoint de diagnóstico de conectividad.

- [x] **v1.2.0**
  - Compatibilidad universal de extracción en más de 1,000 plataformas y sitios web sin listas restrictivas de dominios.
  - Soporte de audio lossless de ultra alta definición (FLAC y WAV) sumado a MP3, M4A y OPUS, y selector robusto de pistas de video pre-ensambladas en máxima resolución.
  - Flujo Invertido de Descarga Rápida ("A la inversa") con pestañas instantáneas de Video y Música con auto-selección de mejor calidad sin esperar análisis técnicos previos.
  - Integración nativa con Super Galería (`com.biglexj.lienzo`) en Android para reproducción y exploración directa de carpetas descargadas.
  - Blindaje anti-hotlinking en miniaturas protegidas mediante inyección de cabeceras seguras (`Referer` y User-Agent de escritorio) en Coil 3.
  - Corrección de descargas de video adulto priorizando streams progresivos directos MP4 en lugar de fragmentos HLS volátiles.
  - Extracción y paridad arquitectónica estilo Seal (`extractNativeLibs="true"` en Android).
  - Sistema de notificaciones nativas en el sistema operativo (Windows Desktop & Android Foreground Service) al concluir descargas en segundo plano o ante errores.
  - Interacción al clic en la notificación nativa para abrir el archivo descargado o la carpeta de destino.
  - Modo de un solo uso para la extensión de navegador Chromium con auto-cierre instantáneo del popup (`window.close()`) tras despachar la descarga.
  - Ajuste de control de notificaciones en la sección "Sistema y Ventana" del diálogo de Configuración.
  - Diagnóstico visible de enlace de puertos en el servidor local de la extensión.
- [x] **v1.1.9**
  - Extensión de navegador con popup nativo (auto-relleno de URL, selector MP4/MP3 y envío directo al escritorio).
  - Sincronización de cookies reales de navegador para yt-dlp contra restricciones anti-bot y errores HTTP 403.
  - Propagación de avisos de actualización entre nodos Wi-Fi mediante Aurora Synapse LAN.
- [x] **v1.1.7**
  - Protocolo de interconexión local Aurora Synapse LAN Link con descubrimiento automático UDP y handshake HTTP bidireccional (`/api/v1/synapse/ping`).
  - Envío remoto de descargas entre PC y dispositivos móviles con un solo clic.
  - Sincronización automática de historial multi-dispositivo con deduplicación por `${url}_${formatLabel}` y límite a 10 elementos.
  - Identificación de origen por nombre real de máquina e iconografía representativa por sistema operativo (🐧 Linux, 🍎 Mac, 📱 Android y 💻 Windows).
  - Botón de descarga directa local `[ ⬇️ Descargar en este equipo ]` para archivos descargados en otros nodos del ecosistema.
  - Cuadrícula responsiva de selección de dispositivo (2 columnas en móvil, 3 en estándar Windows y 4 en ventana maximizada).
  - Auto-pegado inteligente de enlaces válidos desde el portapapeles y placeholder reactivo al foco.
  - Ocultación limpia a la bandeja del sistema (System Tray) al cerrar y protección total contra excepciones de sockets en segundo plano en Android.
- [x] **v1.1.6**
  - Flujo de actualización in-app de fricción cero: liberación de socket lock (`SingleInstanceLock`), ejecución pasiva de instalador y auto-reinicio automático de Luna Fetch.
- [x] **v1.1.5**
  - Centralización dinámica de versión mediante `AppConfig.APP_VERSION`, corrección del bug de string hardcodeado "1.1.3" en la modal de Ajustes y en el comprobador de actualizaciones, y automatización síncrona en `build-release.ps1`.
- [x] **v1.1.4**
  - Adopción de estándares de escritorio (`desktop_app_standards.md`), Garantía de Instancia Única (Single-Instance Lock) con bypass `isDev`, memoria persistente del estado de ventana (ancho, alto, posición, `isMaximized`), Toast de 4s y centro de feedback.

- [x] **v1.1.3**
  - Corrección del lanzador del instalador en PC (`ProcessBuilder`), unificación de Ajustes y Acerca de responsivo al 80% en móvil, refactorización por dominio y guía `browser-extension/README.md`.
- [x] **v1.1.2**
  - Unificación del modal de Ajustes/Acerca de, engranaje mecánico de 6 dientes, temporizador de 3s para comprobador de versiones y extensión web para Chromium.
- [x] **v1.1.1**
  - Modal central de actualización al 80% de ancho en móvil, descarga HTTP resiliente 302/307, transición limpia entre modales y corrección de tema oscuro en Android.
- [x] **v1.1.0**
  - Modal Central de Actualización e Instalación Nativa In-App con progreso 0-100% y visualización de notas de versión en Compose.
- [x] **v1.0.9**
  - Estabilidad en TikTok (canal NIGHTLY auto-reintento), historial de descargas persistente en tiempo real, modal de historial al 88% en móvil y tema del sistema en tiempo real en Windows vía JNA.
- [x] **v1.0.8**
  - Diseño híbrido del panel "Acerca de Luna Fetch" para PC y móvil con píldoras de donación y enlace directo a comprobación de actualizaciones.
- [x] **v1.0.7**
  - Auto-actualización nativa para Windows con descarga ejecutable directa y reglas estrictas de sanitización de notas de lanzamiento.
- [x] **v1.0.6**
  - Descargas de TikTok sin marca de agua, desinfección de URL, adopción del sistema de diseño Material 3 Expressive y auto-actualizador desde GitHub Releases.
- [x] **v1.0.5**
  - Refactorización modular de UI (`LunaFetchApp.kt` dividida en 9 sub-componentes atomizados), eliminación de deuda técnica activa y estandarización de estructura.
- [x] **v1.0.4**
  - Extensión de navegador Chrome/Edge con descarga silenciosa, historial unificado y miniaturas 16:9.
- [x] **v1.0.0 – v1.0.3**
  - Migración de WPF/.NET a Kotlin Multiplatform, interfaz Compose Material 3, soporte Windows/Linux/Android, motor local SAF y empaquetado multisistema.
