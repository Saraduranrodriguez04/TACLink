# Modelo de datos de Firestore (versión TFG)

Firestore guarda la parte **clínica y operativa** del sistema. La parte de IA irá en una
BD relacional aparte (modelo híbrido; ver la guía del TFG). Todas las fechas son
milisegundos desde 1970 (`Long`).

## Colecciones

```
usuarios/{uid}                       ← uid de Firebase Auth
solicitudes_tac/{solicitudId}
    └── eventos/{eventoId}           ← historial de cambios (auditoría, RF10)
```

Las colecciones antiguas `Medicos` y `pacientes` desaparecen: su información pasa a `usuarios`.

### usuarios/{uid}

| Campo | Tipo | Notas |
| --- | --- | --- |
| email | string | El de la cuenta. No editable desde la app |
| rol | string | `URGENCIAS`, `RADIOLOGIA`, `NEUROLOGIA`, `PACIENTE` o `ADMIN`. Solo lo cambia el admin |
| nombre, apellidos | string | |
| dni | string | Normalizado (mayúsculas, sin espacios ni guiones). Enlaza al paciente con sus TAC |
| telefono, sexo | string | |
| fechaNacimiento | string | `dd/MM/yyyy` |
| activo | bool | Si es `false`, no puede entrar |
| creadoAt | long | |

### solicitudes_tac/{id}

| Campo | Tipo | Lo escribe |
| --- | --- | --- |
| pacienteNombre, pacienteDni, pacienteEdad | string, string, int | Urgencias |
| motivo, tiempoSintomasMin | string, int | Urgencias |
| prioridad | string `ALTA`/`MEDIA`/`BAJA` | Urgencias (CalculadoraPrioridad) |
| estado | string (ver abajo) | Cada servicio |
| creadaAt, creadaPorUid, creadaPorEmail | long, string, string | Urgencias |
| aceptadaAt, aceptadaPorEmail | long, string | Radiología |
| imagenesTac | array de URL | Radiología (ficheros en Storage `tac/{id}/`) |
| informeTexto, informeSubidoAt, informeSubidoPorEmail | string, long, string | Radiología |
| validadaAt, validadaPorEmail | long, string | Neurología |
| diagnosticoNeurologico, informeNeurologico | string, string | Neurología (obligatorios al validar) |
| rechazoMotivo | string | Radiología |
| cerradaAt, cerradaPorEmail | long, string | Quien rechaza o cancela |
| estadoIa | string `SIN_ANALIZAR`/`EN_CURSO`/`LISTO`/`ERROR` | Backend de IA (TFG) |
| analisisIaId | string o null | Backend de IA: id en la BD relacional de IA |

### solicitudes_tac/{id}/eventos/{eventoId}

| Campo | Tipo |
| --- | --- |
| tipo | `CREADA`, `ACEPTADA`, `RECHAZADA`, `CANCELADA`, `IMAGEN_SUBIDA`, `INFORME_SUBIDO`, `VALIDADA` |
| estadoAnterior, estadoNuevo | string o null |
| usuarioUid, usuarioEmail | string |
| fecha | long |

## Estados de una solicitud

```
PENDIENTE ──Radiología acepta──> EN_PROCESO ──sube informe──> COMPLETADO ──Neurología valida──> ENVIADO
   │                                  │
   ├─Urgencias cancela─> CANCELADA     └─Radiología rechaza─> RECHAZADA
   └─Radiología rechaza─> RECHAZADA
```

Las reglas (`firebase/firestore.rules`) solo permiten estas transiciones, y cada una solo al rol
que le corresponde.

## Quién puede hacer qué (resumen de las reglas)

| Rol | Leer solicitudes | Escribir |
| --- | --- | --- |
| URGENCIAS | Todas | Crear; cancelar si está PENDIENTE |
| RADIOLOGIA | Todas | Aceptar, rechazar, subir imágenes e informe |
| NEUROLOGIA | Todas | Redactar el informe neurológico y validar (COMPLETADO → ENVIADO) |
| PACIENTE | Solo las de su DNI | Nada (solo su perfil, sin poder cambiar su rol) |
| ADMIN | Todas | Todo, incluidos roles de usuarios |

## Relación con la BD de IA (modelo híbrido)

- `solicitudes_tac.analisisIaId` → `analisis_ia.id` en PostgreSQL.
- `analisis_ia.solicitud_ref` → id del documento de `solicitudes_tac`.

Son **claves lógicas** entre dos bases de datos distintas: ningún gestor las hace cumplir,
así que el backend comprueba que existan.
