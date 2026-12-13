# Arquitectura

El módulo app organiza el código por funcionalidad bajo app.rep.gym. MainActivity aloja Compose y obtiene el ViewModel por Hilt. RepApp inicializa Hilt.

- **core/design** contiene el tema y los componentes reutilizables.
- **core/data** contiene Room y el módulo de inyección. La tabla routine_items guarda cada aparición de un ejercicio con id, rutina, nombre, máquina, series, repeticiones y posición.
- **feature/routines** contiene la pantalla, su estado y la transformación pura de la cola. La lista usa la identidad de la fila como clave.

RoutineViewModel carga el ejemplo de Pierna si la tabla está vacía. Durante el arrastre actualiza el orden en memoria. Al soltar o usar el menú envía una instantánea a una cola de escritura que conserva la versión más reciente. Room aplica el upsert de la lista como una operación transaccional.

El modelo actual cubre una rutina. Antes de admitir eliminaciones y nombres editables, separar rutinas, ejercicios y máquinas por ID y manejar bajas en una transacción. Crear una capa de repositorio cuando haya que coordinar estas entidades y guardar instantáneas de cada sesión para proteger el historial.

Navigation Compose y DataStore están disponibles para las siguientes pantallas. El catálogo de versiones unifica dependencias y Gradle Wrapper permite reproducir la compilación.
