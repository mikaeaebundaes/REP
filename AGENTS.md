# Desarrollo de REP.

- Conversa en español y mantén la interfaz de REP en español. Lee README.md, docs/ARCHITECTURE.md y docs/DESIGN_SYSTEM.md.
- Escribe todo el código en inglés, incluidos nombres de archivos, paquetes, clases, funciones, variables, recursos, pruebas, comentarios, KDoc, mensajes de diagnóstico y scripts. Los textos visibles y de accesibilidad en español van en `app/src/main/res/values/strings.xml`, con claves en inglés. Usa esos recursos en Compose, en los ejemplos y en las pruebas de interfaz. Conserva el texto introducido por el usuario.
- Revisa `git status --short` y conserva cambios ajenos. Si ambos asistentes trabajan en paralelo, usa directorios de trabajo independientes con ramas separadas.
- El proyecto usa Kotlin integrado en AGP, Jetpack Compose, Material 3 y Gradle Kotlin DSL. Centraliza versiones en gradle/libs.versions.toml.
- Mantén los componentes visuales independientes de Room y del ViewModel. Los eventos suben y el estado inmutable baja. Usa identificadores estables y conserva los datos del ejercicio al mover una fila.
- Cuando cambie el esquema de Room, agrega una migración, sus pruebas y el esquema exportado en app/schemas. Evita borrar datos para migrar.
- En Windows usa `.\rep.cmd` para compilar y probar. Para cambios de interfaz ejecuta además `.\rep.cmd assembleDebugAndroidTest` y, cuando haya dispositivo, `.\rep.cmd connectedDebugAndroidTest`. Revisa `.\rep.cmd lintDebug`.
- Informa qué se ejecutó y qué quedó pendiente. Mantén fuera de Git las claves de firma, los secretos y las rutas locales.
