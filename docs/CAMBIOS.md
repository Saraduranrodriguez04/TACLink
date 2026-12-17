# Cambios respecto al proyecto de GSTI

Punto de partida: la versión que estaba dentro del archivo `TackLink/TRABAJOGSTI`
(carpeta `FibroAppPrueba`, 30/12/2025). La carpeta exterior `TackLink/` era una versión
antigua que no compilaba y se ha descartado entera.

## Eliminado (no se usaba o venía de otra app)

| Qué | Por qué |
| --- | --- |
| Carpeta exterior `TackLink/` (con `build/`, `build2/`, `.git` roto) | Versión antigua; el código no compilaba (`lauch`, `bd`, imports que faltaban) |
| `MainScreen.kt` (FirstScreen "Bienvenido a FibroApp") | No estaba en la navegación |
| `UrgenciaRepositorio.kt` (lista en memoria) | Sustituido por Firestore y no se usaba |
| `RoleRepository.kt`, colección `Medicos`, lista de correos en `AuthViewModel` | Tres formas distintas de saber el rol; ahora solo `usuarios/{uid}.rol` |
| `PacienteViewModel.kt` y colección `pacientes` (por email) | No lo usaba ninguna pantalla; los datos pasan a `usuarios` |
| `HomeMedico.kt` | Cualquier "médico" entraba a todo; ahora cada rol va a su pantalla y el ADMIN tiene un menú |
| `UrgenciasGate.kt` | Ya no hace falta: la navegación decide según el rol |
| Botones "Pedir cita", "Pruebas pendientes" y un segundo "Información personal" | Restos de FibroApp que no hacían nada |
| Iconos `ic_cita`, `ic_pruebas`, `ic_tto` y los `*-playstore.png` sueltos en `src/main` | Sin uso |
| Textos de `strings.xml` sin uso (`prueba = Hola Julietta`, `hp_*`, `title_*`) | Sin uso |
| `FirebaseApp.initializeApp()` en MainActivity | Lo hace el plugin de google-services |
| Dependencias sueltas y duplicadas en `build.gradle.kts` | Todo pasa al catálogo `libs.versions.toml` |

## Corregido

| Problema | Solución |
| --- | --- |
| Error de Gradle: el plugin de Compose no estaba declarado en el `build.gradle.kts` raíz | Añadido `alias(libs.plugins.compose.compiler) apply false` |
| Estados distintos en cada pantalla (`ATENDIDA` solo en Urgencias) | Un único `EstadoSolicitud` para toda la app |
| Urgencias podía marcar "En proceso" y "Atendida" | Eso lo hace Radiología; Urgencias solo crea y cancela |
| Borrar solicitudes eliminaba su rastro | Se marcan como `CANCELADA` y queda historial |
| No había auditoría (RF10) | Subcolección `eventos` con quién, cuándo y de qué estado a cuál |
| No había rechazo (RF4) | Radiología puede rechazar con motivo |
| El paciente escribía un DNI cualquiera y veía los TAC de otra persona | Se usa el DNI de su perfil y las reglas lo hacen cumplir |
| "Actualizar" en Información personal solo escribía en el Log | Guarda en `usuarios/{uid}` y carga los datos al entrar |
| Los listeners de Firestore nunca se cerraban | `DisposableEffect` + `remove()` en todas las pantallas |
| Cada pantalla descargaba todas las solicitudes | Consultas filtradas por estado, por DNI o por id |
| Contraseña visible al escribir | `PasswordVisualTransformation` |
| Al pulsar "atrás" tras el login se volvía al login | Navegación con `popUpTo` |
| El personal no podía cerrar sesión (salvo desde HomeMedico) | Barra superior común con cerrar sesión |
| La pantalla de indicadores no tenía scroll (se cortaba) | Scroll vertical y chips con scroll horizontal |
| Validación de DNI solo comprobaba la longitud | Comprueba formato y letra (DNI y NIE) |
| Sin reglas de seguridad propias | `firebase/firestore.rules` y `storage.rules` por rol |
| "Descargar informe" no hacía nada | "Compartir informe" con el menú de compartir de Android |
| Rutas escritas a mano y con errores ("singup") | Objeto `Rutas` |

## Reorganizado

- Paquete `com.example.fibroapp` → `com.tfg.taclink`, ordenado en `data / domain / ui`.
- Toda la lógica de Firebase en 3 repositorios (antes en 6 archivos repartidos por las pantallas).
- Lógica pura en `domain/` con tests unitarios (`CalculadoraPrioridadTest`, `ValidacionesTest`).
- `CalculadoraPrioridad` aislada: es exactamente lo que el agente de triaje de IA debe mejorar.
- Campos `estadoIa` y `analisisIaId` ya preparados para la parte de IA del TFG.

## Pendiente de verificar en tu ordenador

El proyecto no se ha podido compilar donde se preparó (sin acceso a los repositorios de
Google). Se ha comprobado la sintaxis de todo el Kotlin y que todas las importaciones existen,
pero el primer *Build* hay que hacerlo en Android Studio. Si algo falla, el mensaje de la
pestaña *Build* indica el archivo y la línea.
