# Croto Cleaner — proyecto Android inicial

Este es un proyecto Android nativo en Kotlin, preparado como punto de partida para abrir en un IDE Android compatible.

## Qué incluye
- Pantalla principal azul con las cuatro opciones acordadas.
- Asistente secuencial de siete etapas.
- Explicaciones desplegables de aplicaciones.
- Selector de archivos del sistema (no borra nada).
- Acceso a ajustes oficiales de almacenamiento y aplicaciones.
- Lectura real del nivel/estado de batería.
- Lectura aproximada de RAM total, usada y disponible.

## Limitaciones importantes
Android no permite a una app normal deshabilitar otras apps del sistema, borrar la caché privada de otras apps, cerrar procesos ajenos de forma fiable ni reiniciar el teléfono silenciosamente. Por eso el proyecto usa pantallas oficiales del sistema y no realiza cambios destructivos.

## Compilación
El proyecto usa Android Gradle Plugin 8.6.1, Kotlin 2.0.21, compileSdk 35 y minSdk 23. La primera compilación necesitará descargar Gradle/Android SDK/dependencias; conviene hacerlo con Wi-Fi. No incluye Gradle Wrapper ni SDK para evitar añadir cientos de MB al ZIP.

Este proyecto es un primer esqueleto funcional, no un APK ya compilado. Puede requerir ajustar la versión del plugin/SDK según el entorno móvil utilizado.
