# REP.

Aplicación nativa para Android enfocada en el seguimiento de entrenamientos. Este primer corte muestra una rutina de pierna de ejemplo. Arrastra el asa de una fila o tócala para subir y bajar el ejercicio. Toca el nombre para cambiar la máquina, las series y las repeticiones. Room conserva el orden y los cambios en el dispositivo. Los datos de los prototipos del chat no se importan.

## Empezar en Windows

Abre esta carpeta en Android Studio, busca **Android Studio - REP** en Inicio o usa PowerShell desde la raíz del repositorio.

| Comando | Resultado |
| --- | --- |
| `.\rep.cmd studio` | Abre este proyecto en Android Studio |
| `.\rep.cmd doctor` | Muestra las versiones y dispositivos virtuales disponibles |
| `.\rep.cmd` | Compila el APK de depuración y ejecuta las pruebas unitarias |
| `.\rep.cmd lintDebug` | Ejecuta Android Lint |
| `.\rep.cmd emulator` | Inicia el dispositivo REP_API_36 |
| `.\rep.cmd installDebug` | Instala el APK en el dispositivo conectado |
| `.\rep.cmd connectedDebugAndroidTest` | Ejecuta las pruebas de interfaz con un dispositivo conectado |
| `.\rep.cmd claude` | Inicia Claude Code en la raíz |
| `.\rep.cmd codex` | Inicia Codex CLI en la raíz |

El APK se genera en `app/build/outputs/apk/debug/app-debug.apk`. Esta compilación está firmada con la clave local de depuración. La publicación requiere una configuración de firma independiente.

El lanzador configura Java y el SDK solo para su proceso. Usa el JDK 21 de `%USERPROFILE%\AppData\Local\Programs\REP-JDK-21` y el SDK de `%USERPROFILE%\AppData\Local\Android\Sdk` en este equipo. En otros equipos se puede configurar JAVA_HOME y ANDROID_HOME o usar el JDK de Android Studio. Gradle Wrapper fija Gradle 9.4.1. Compila con el SDK 36.1 y admite Android 8.0 en adelante.

El AVD de este equipo se llama REP_API_36. Si el emulador informa que falta aceleración, verifica [Windows Hypervisor Platform](https://developer.android.com/studio/run/emulator-acceleration#vm-windows) en Windows. Otra opción es usar un [teléfono de desarrollo por USB](https://developer.android.com/studio/run/device).

## Trabajar con los asistentes

Abre la carpeta REP en la aplicación de Codex. Para Claude Code usa `.\rep.cmd claude`. Ambos comparten [AGENTS.md](AGENTS.md) mediante la importación en [CLAUDE.md](CLAUDE.md). Para trabajo simultáneo usa ramas en directorios de trabajo distintos. Revisa los cambios con `git status` y `git diff` antes de integrarlos.

## Siguientes incrementos

1. Crear y editar varias rutinas con identificadores estables y un catálogo de ejercicios y máquinas.
2. Registrar series, peso, repeticiones y descanso. Separar las sesiones terminadas de la plantilla editable.
3. Añadir navegación, historial, progreso y preferencias. Validar las migraciones de Room y las pruebas de interfaz en dispositivo.

Consulta [Arquitectura](docs/ARCHITECTURE.md) y [Diseño](docs/DESIGN_SYSTEM.md).
