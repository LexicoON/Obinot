# Obinot v3.2.2

**Version 3.2.2 · versionCode 8 · Android + iOS**

Release de fixes y pulimento: nuevo logo, más movimiento, mejor UI y caché offline real.

### ✨ Nuevo branding
- **Nuevo logo**: concha de nautilo/ammonite en estilo 3D arcilla (marfil cálido sobre fondo tinta), simplificada, sin la perla central.
- Aplicado en **icono Android** (clásico, adaptativo en capas —fondo, foreground y monocromo para iconos temáticos— y todas las densidades), **splash** e **iOS** (normal, dark y tinted).

### 🎬 Movimiento y UI
- **Pantallas de carga/pensamiento rediseñadas** como una sola familia ("Ink & Spark"): anillos, barras cápsula, núcleo con chispas en órbita y puntos en cascada. Reemplazan los spinners genéricos en Grabar, MySpace y el "pensando" del editor; respetan Reducir movimiento y no asignan memoria por frame.
- **Microinteracciones**: pop con spring del ícono en la barra de navegación, transiciones suaves al abrir editor/lector, haptics al reproducir/scrubear audio, grabar/pausar/detener, toggles de Ajustes y "Siguiente" del onboarding.
- **Más fluido**: cambio Audio ↔ MySpace con fade corto y liviano; fondos ambientales y animaciones (onda de audio, shimmer, barrido del onboarding) optimizados para no recomponer ni asignar por frame.
- **Pulido visual**: tipografía secundaria más legible, bordes finos consistentes en tarjetas, Ajustes con íconos en degradado, estados vacíos ilustrados, mejor jerarquía en chips de metadata y overlay de drag & drop renovado.

### 🤖 IA, onboarding y MySpace
- **Onboarding Dinámico** ahora pide y verifica las dos claves (Gemini + Groq).
- **IA local**: catálogo renovado —se retira LFM2.5 1.2B— quedan **Qwen3.5 2B** (gama media/alta con poca RAM) y **LFM2.5 2.6B** (8 GB+); la IA local puede crear títulos.
- **Whisper local offline**: si la transcripción en la nube falla por conexión, se ofrece una vez por nota re-transcribir localmente.
- **MySpace**: `set_image_queries` también al mover notas, portada aleatoria/emoji para notas nuevas, merge/chat/crear nota enriquecidos; `update_note` y `update_note_title` solo se aplican con confirmación por botón.
- **Texto en vivo (alpha)** desactivado mediante migración única.

### 📴 Offline y fixes
- **Imágenes y diagramas offline de verdad**: las imágenes de Wikipedia, los SVG de Mermaid y la caché de imágenes ahora viven en almacenamiento persistente (Android `filesDir`, iOS `Documents`); sus metadatos también se guardan, así el carrusel y los diagramas siguen disponibles sin internet tras reiniciar.
- Almacenamiento refleja estas rutas y "Borrar caché" las limpia correctamente; en iOS las cachés de imágenes/diagramas antes no guardaban nada.
- **Huevo de Smarky** arreglado: el campo acepta la palabra completa.

### 📦 Download
- **Android:** `Obinot-v3.2.2.apk`
- **iOS:** `Obinot-v3.2.2-ios-unsigned.ipa` — install with AltStore or SideStore.
