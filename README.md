# TACLink · Digitalización del TAC craneal en el PAI Ictus

Aplicación **Android (Kotlin + Jetpack Compose)** que digitaliza el subproceso de **solicitud de TAC craneal** dentro del **Proceso Asistencial Integrado (PAI) Ictus**. Cubre todo el circuito:

**Urgencias → Radiología → Neurología → Paciente**

La app mejora la coordinación entre servicios, reduce los tiempos de respuesta y deja **trazabilidad completa** de cada solicitud.

El proyecto nació en la asignatura *Gestión de Servicios y Tecnologías de la Información* del **Grado en Ingeniería de la Salud (Universidad de Sevilla)**. Ahora lo estoy ampliando como **Trabajo de Fin de Grado**, incorporando **inteligencia artificial** para apoyar el triaje.

> 🚧 Proyecto en desarrollo (TFG 2026-27).

## Funcionalidades

| Rol | Qué puede hacer |
|---|---|
| **Urgencias** | Crear solicitudes de TAC con motivo, tiempo desde el inicio de los síntomas y prioridad propuesta automáticamente |
| **Radiología** | Aceptar solicitudes, subir las imágenes del TAC y redactar el informe |
| **Neurología** | Revisar y validar los informes |
| **Paciente** | Consultar sus datos y el historial y los resultados de sus TAC |
| **Administrador** | Acceder a todos los servicios y a los indicadores del proceso |

Otras funcionalidades:
- **Control de acceso por rol:**
  - Cada usuario solo ve su pantalla.
  - Las **reglas de seguridad de Firestore y Storage** protegen los datos clínicos.
- **Historial de eventos** de cada solicitud, para auditoría y trazabilidad.
- **Indicadores del proceso**, como los tiempos entre fases.
- **Lógica de dominio con tests unitarios:**
  - Cálculo de la prioridad.
  - Validaciones del formulario.

## Tecnologías

- **Android:** Kotlin, Jetpack Compose, Navigation Compose, arquitectura por capas (UI · dominio · datos).
- **Backend:** Firebase Authentication, Cloud Firestore y Firebase Storage. Supabase Storage para las imágenes del TAC.
- **Modelado:** proceso asistencial modelado con **BPMN**. Gestión del proyecto con **Scrum**.
- **Pruebas:** JUnit, para la lógica de dominio.
- **TFG, en curso:** backend en **FastAPI** con agentes de IA para el triaje.

## Estructura

```
android/     App Android (abrir esta carpeta en Android Studio)
  app/src/main/java/com/tfg/taclink/
    data/      Modelos y repositorios (Firestore, Storage)
    domain/    Lógica pura con tests: prioridad, validaciones, indicadores
    ui/        Pantallas por rol, navegación, componentes y tema
firebase/    Reglas de seguridad, índices y script para cargar datos de prueba
supabase/    Configuración del almacenamiento de imágenes
backend/     (en desarrollo) API con FastAPI y agentes de IA
docs/        Modelo de datos y registro de cambios
```

## Puesta en marcha

Para ejecutarla necesitas **tu propio proyecto de Firebase**. Los ficheros de configuración privados no están en el repositorio.

1. Crea un proyecto en Firebase y registra una app Android.
2. Descarga su `google-services.json` y colócalo en `android/app/`.
3. Crea `android/local.properties` con tus datos de Supabase:
   ```
   SUPABASE_URL=https://<tu-proyecto>.supabase.co
   SUPABASE_ANON_KEY=<tu-clave-anon>
   ```
4. Publica las reglas de `firebase/firestore.rules` y `firebase/storage.rules`.
5. Opcional: carga usuarios y solicitudes de ejemplo con `firebase/scripts/seed_firestore.py`. Antes define la variable de entorno `TACLINK_TEST_PASSWORD`.
6. Abre la carpeta `android/` en Android Studio y ejecuta la app.

Puedes ver el modelo de datos en [`docs/MODELO_DATOS.md`](docs/MODELO_DATOS.md).

## Autora

**Sara Durán Rodríguez** · Ingeniería de la Salud (Informática Clínica), Universidad de Sevilla

Proyecto original de la asignatura GSTI realizado en equipo; la ampliación como TFG es individual.
