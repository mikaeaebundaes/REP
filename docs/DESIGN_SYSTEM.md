# REP UI 0.1 · Diseño aprobado

La referencia aprobada es el catálogo interactivo REP UI 0.1, con el tema oscuro, el acento violeta y los valores iniciales. El catálogo documenta cómo debe verse y responder cada componente. Los controles Probar, Ficha, Favorito y Siguiente pertenecen al catálogo y quedan fuera de la app.

La primera entrega es [REP-001](REP-001.md). Construir los componentes que necesita el editor y reutilizarlos después en el resto de la app. El tema existente vive en `app/src/main/java/app/rep/gym/core/design/RepTheme.kt`.

## Paleta

| Rol Material | Color |
| --- | --- |
| background | #060606 |
| surface | #1B1B1C |
| primary | #BC99FF |
| onPrimary | #190D29 |
| primaryContainer | #392B50 |
| onSurface | #FAFAFA |
| onSurfaceVariant | #C6C2CC |

## Tipografía y geometría

| Elemento | Referencia para Compose |
| --- | --- |
| Título de rutina o de ejercicio en el editor | 32 sp, ExtraBold, `headlineLarge` |
| Nombre del ejercicio en la cola | 16 sp, ExtraBold, `titleMedium` |
| Resumen de máquina, series y repeticiones | 13 sp, Medium, `onSurfaceVariant` |
| Posición en la cola | 15 sp, Bold, monoespaciada, dos dígitos en violeta |
| Fila | Altura mínima de 78 dp, radio de 24 dp, separación de 8 dp |
| Asa | Zona táctil de 48 × 60 dp, a la derecha |
| Campo | Altura mínima de 52 dp, radio de 15 dp, fondo `#242426`, valor de 16 sp |
| Acción principal | Altura mínima de 54 dp, texto de 16 sp ExtraBold, forma de píldora |

Las alturas son mínimas para permitir que el texto crezca. Mantener objetivos táctiles de al menos 48 dp, etiquetas de accesibilidad y una alternativa por toque para los gestos. La matriz de puntos es decorativa y no sustituye texto legible. Usar recursos de Android para todo el texto de interfaz.

## Catálogo y alcance

| Componente | Interacción a conservar | Entrega |
| --- | --- | --- |
| `RepTheme` | Centralizar color, forma y tipografía | REP-001, ajustar el tema actual |
| `RepButton` | Guardar, indicar que se está guardando, desactivar y cancelar | REP-001 |
| `RepTextField` | Etiqueta persistente, entrada de texto o numérica y error junto al campo | REP-001 |
| `ExerciseQueueItem` | Tocar para editar, arrastrar para mover, tocar el asa para subir o bajar | REP-001 |
| `ExerciseEditor` | Elegir una máquina o escribir otra, ajustar series y repeticiones | REP-001 |
| `RepChip` | Selección única con marca visible | Posterior, al elegir rutinas |
| `WorkoutSetRow` | Registrar kilos y repeticiones, confirmar y volver a editar | Posterior, entrenamiento |
| `RestTimer` | Iniciar, pausar, reanudar y ajustar en intervalos de 15 segundos | Posterior, entrenamiento |
| `RepNavigationBar` | Identificar la sección activa con icono y texto | Posterior, navegación |

Los componentes compartidos pertenecen a `core/design`. Mantener la fila, el editor y sus reglas específicas en `feature/routines`. En la primera entrega, el selector de máquina es un desplegable. Reservar los chips para listas cortas de opciones.

## Revisión visual

Usar `RoutinePreview` en Android Studio como punto de partida. Comparar la cola, el editor abierto y un formulario con errores en 320 y 390 dp de ancho. Comprobar también texto ampliado al 150 %, nombres largos, teclado visible y que el asa siga siendo independiente del área de edición.
