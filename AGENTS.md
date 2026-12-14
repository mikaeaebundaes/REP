# Desarrollo de REP.

## Reparto de trabajo

Por defecto, el usuario decide las prioridades y el diseño final. Codex prepara el plan y la propuesta de interfaz, revisa el código de Claude Code y verifica el resultado. Claude Code implementa los cambios, escribe pruebas y corrige los hallazgos. Sigue las indicaciones específicas del usuario cuando cambie el reparto.

- La referencia visual aprobada es [REP UI 0.1](docs/DESIGN_SYSTEM.md). La primera tarea de implementación es [REP-001](docs/REP-001.md). Para cada tarea, acuerda el comportamiento observable y qué queda fuera.
- Al entregar una implementación, indica qué cambió, cómo probarlo, qué pruebas pasaron y qué falta verificar. Identifica el commit base o la rama para la revisión.
- Al revisar, comprueba primero los riesgos de pérdida de datos, las regresiones y la accesibilidad. Prioriza los hallazgos por impacto, señala el archivo y la línea, explica cómo reproducirlos y propone una prueba. Si no hay hallazgos, indica las limitaciones de la verificación.

## Convenciones comunes

- Conversa en español y mantén la interfaz de REP en español. Lee README.md, docs/ARCHITECTURE.md y docs/DESIGN_SYSTEM.md.
- Escribe todo el código en inglés, incluidos nombres de archivos, paquetes, clases, funciones, variables, recursos, pruebas, comentarios, KDoc, mensajes de diagnóstico y scripts. Los textos visibles y de accesibilidad en español van en `app/src/main/res/values/strings.xml`, con claves en inglés. Usa esos recursos en Compose, en los ejemplos y en las pruebas de interfaz. Conserva el texto introducido por el usuario.
- Revisa `git status --short` y conserva cambios ajenos. Si ambos asistentes trabajan en paralelo, usa directorios de trabajo independientes con ramas separadas.
- El proyecto usa Kotlin integrado en AGP, Jetpack Compose, Material 3 y Gradle Kotlin DSL. Centraliza versiones en gradle/libs.versions.toml.
- Mantén los componentes visuales independientes de Room y del ViewModel. Los eventos suben y el estado inmutable baja. Usa identificadores estables y conserva los datos del ejercicio al mover una fila.
- Cuando cambie el esquema de Room, agrega una migración, sus pruebas y el esquema exportado en app/schemas. Evita borrar datos para migrar.
- En Windows usa `.\rep.cmd` para compilar y probar. Para cambios de interfaz ejecuta además `.\rep.cmd assembleDebugAndroidTest` y, cuando haya dispositivo, `.\rep.cmd connectedDebugAndroidTest`. Revisa `.\rep.cmd lintDebug`.
- Informa qué se ejecutó y qué quedó pendiente. Mantén fuera de Git las claves de firma, los secretos y las rutas locales.
