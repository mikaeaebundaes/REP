# Arquitectura

El módulo app organiza el código por funcionalidad bajo app.rep.gym. MainActivity aloja Compose y obtiene el ViewModel por Hilt. RepApp inicializa Hilt.

- **core/design** contiene `RepTheme` y los componentes reutilizables `RepButton` y `RepTextField`.
- **core/data** contiene Room y el módulo de inyección. La tabla routine_items guarda cada aparición de un ejercicio con id, rutina, nombre, máquina, series, repeticiones y posición.
- **feature/routines** contiene la pantalla, su estado, la fila `ExerciseQueueItem`, el panel `ExerciseEditor`, la validación del borrador y la transformación pura de la cola. La lista usa la identidad de la fila como clave.

RoutineViewModel carga el ejemplo de Pierna si la tabla está vacía. Durante el arrastre actualiza el orden en memoria. Al soltar o usar el menú pide guardar el orden; las peticiones pendientes se combinan. El editor trabaja sobre un borrador separado de las filas confirmadas y localiza la fila por id. Al guardar, escribe la lista completa con la fila editada, de modo que la rutina de ejemplo se persiste entera en la primera edición. Un mutex serializa las escrituras y cada una lee el orden más reciente al ejecutarse. Room aplica el upsert de la lista como una operación transaccional. Si la escritura falla, el panel sigue abierto con el borrador y ofrece reintentar. Se consideran recuperables los errores de almacenamiento (`SQLException` e `IOException`) al cargar, al guardar el orden y al guardar el editor: la pantalla muestra el aviso y las escrituras siguientes continúan. La cancelación de corrutinas y los errores de programación no se capturan.

El modelo actual cubre una rutina. Antes de admitir eliminaciones y nombres editables, separar rutinas, ejercicios y máquinas por ID y manejar bajas en una transacción. Crear una capa de repositorio cuando haya que coordinar estas entidades y guardar instantáneas de cada sesión para proteger el historial.

Navigation Compose y DataStore están disponibles para las siguientes pantallas. El catálogo de versiones unifica dependencias y Gradle Wrapper permite reproducir la compilación.
