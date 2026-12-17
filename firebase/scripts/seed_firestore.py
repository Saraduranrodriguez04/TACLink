"""
Prepara la base de datos de Firestore de TACLink con datos de demostración realistas.

Uso (desde la carpeta firebase/scripts):
    pip install -r requirements.txt
    python seed_firestore.py --credenciales ruta/clave.json reset --confirmar   <- lo normal
    python seed_firestore.py --credenciales ruta/clave.json usuarios
    python seed_firestore.py --credenciales ruta/clave.json ejemplos
    python seed_firestore.py --credenciales ruta/clave.json migrar
    python seed_firestore.py --credenciales ruta/clave.json borrar-antiguo [--todo] --confirmar

Órdenes:
    reset           Borra solicitudes, usuarios y las cuentas @taclink.test de Authentication,
                    y vuelve a crear usuarios y solicitudes de ejemplo. Pide --confirmar.
    usuarios        Crea (o actualiza) el personal y los pacientes de demostración.
    ejemplos        Crea solicitudes de la última semana en todos los estados, con su historial.
    migrar          Convierte solicitudes del formato antiguo (GSTI) al nuevo. No borra nada.
    borrar-antiguo  Borra las colecciones antiguas "Medicos" y "pacientes". Con --todo borra
                    también solicitudes_tac, usuarios y las cuentas @taclink.test. Pide --confirmar.

Todos los nombres, DNI e informes son INVENTADOS para la demostración.
La clave de servicio se descarga en Consola de Firebase > Configuración del proyecto >
Cuentas de servicio > Generar nueva clave privada. NO la subas a GitHub.
"""

import argparse
import os
import sys
import time

import firebase_admin
from firebase_admin import auth, credentials, firestore

# La contraseña de los usuarios de prueba se lee de una variable de entorno
# para no publicarla en el repositorio: set TACLINK_TEST_PASSWORD=...
CONTRASENA_PRUEBA = os.environ.get("TACLINK_TEST_PASSWORD", "")
DOMINIO = "@taclink.test"

# --------------------------------------------------------------------------- usuarios
# email, rol, nombre, apellidos, dni, teléfono, sexo, fecha de nacimiento
USUARIOS = [
    ("a.ortega@taclink.test", "ADMIN", "Ana Belén", "Ortega Ruiz", "", "", "Mujer", ""),
    ("l.moreno@taclink.test", "URGENCIAS", "Lucía", "Moreno Vega", "", "", "Mujer", ""),
    ("j.castillo@taclink.test", "URGENCIAS", "Javier", "Castillo Romero", "", "", "Hombre", ""),
    ("p.navarro@taclink.test", "RADIOLOGIA", "Pablo", "Navarro Gil", "", "", "Hombre", ""),
    ("e.sanchez@taclink.test", "RADIOLOGIA", "Elena", "Sánchez Prieto", "", "", "Mujer", ""),
    ("m.delgado@taclink.test", "NEUROLOGIA", "Marta", "Delgado Herrera", "", "", "Mujer", ""),
    ("a.molina@taclink.test", "NEUROLOGIA", "Andrés", "Molina Campos", "", "", "Hombre", ""),
    # Pacientes con cuenta (ven sus TAC por DNI)
    ("juan.romero@taclink.test", "PACIENTE", "Juan", "Romero Díaz", "28741563G", "612345678", "Hombre", "14/03/1958"),
    ("carmen.lopez@taclink.test", "PACIENTE", "Carmen", "López Fernández", "30129874N", "654987321", "Mujer", "02/11/1953"),
]

URG = ["l.moreno@taclink.test", "j.castillo@taclink.test"]
RAD = ["p.navarro@taclink.test", "e.sanchez@taclink.test"]
NEU = ["m.delgado@taclink.test", "a.molina@taclink.test"]

# --------------------------------------------------------------------------- informes (texto inventado)
INFORME_NORMAL = (
    "TAC craneal sin contraste. No se identifican colecciones hemorrágicas intra ni extraaxiales. "
    "Sin signos precoces de isquemia (ASPECTS 10). Sistema ventricular de tamaño y morfología normales. "
    "Línea media centrada.\nConclusión: estudio sin hallazgos agudos."
)
INFORME_ISQUEMIA = (
    "TAC craneal sin contraste. Hiperdensidad de la arteria cerebral media izquierda en su segmento M1, "
    "sugestiva de trombo. Discreta pérdida de diferenciación córtico-subcortical insular izquierda "
    "(ASPECTS 9). No se observa sangrado.\nConclusión: hallazgos compatibles con ictus isquémico agudo "
    "en territorio de ACM izquierda. Se recomienda valoración urgente por Neurología."
)
INFORME_HEMORRAGIA = (
    "TAC craneal sin contraste. Hematoma intraparenquimatoso en ganglios basales derechos de "
    "aproximadamente 3 x 2 cm, con edema perilesional y leve efecto de masa sobre el asta frontal "
    "ipsilateral. Sin desplazamiento significativo de la línea media.\nConclusión: hemorragia "
    "intraparenquimatosa aguda hipertensiva probable."
)
INFORME_LEUCOARAIOSIS = (
    "TAC craneal sin contraste. Hipodensidades periventriculares y en centros semiovales compatibles "
    "con leucoaraiosis de probable origen microangiopático. Infarto lacunar crónico en tálamo izquierdo. "
    "Sin hallazgos agudos.\nConclusión: cambios crónicos de pequeño vaso, sin patología aguda."
)

# --------------------------------------------------------------------------- solicitudes de ejemplo
# nombre, dni, edad, motivo, min síntomas, estado final, hace (min), informe, motivo rechazo
EJEMPLOS = [
    # Pacientes con cuenta
    ("Juan Romero Díaz", "28741563G", 68, "Hemiparesia derecha y disartria de inicio brusco", 45,
     "ENVIADO", 6 * 1440 + 300, INFORME_ISQUEMIA, None),
    ("Juan Romero Díaz", "28741563G", 68, "Control tras ictus: cefalea persistente", 25,
     "COMPLETADO", 180, INFORME_NORMAL, None),
    ("Carmen López Fernández", "30129874N", 73, "Desviación de la comisura bucal y pérdida de fuerza en brazo izquierdo", 70,
     "ENVIADO", 3 * 1440 + 120, INFORME_NORMAL, None),
    # Resto de pacientes
    ("Francisco Jiménez Ruiz", "44587120X", 81, "Disminución del nivel de conciencia", 90,
     "ENVIADO", 5 * 1440 + 600, INFORME_HEMORRAGIA, None),
    ("María Dolores García Pérez", "75231946G", 66, "Afasia de expresión desde hace 40 minutos", 40,
     "ENVIADO", 4 * 1440 + 200, INFORME_ISQUEMIA, None),
    ("Antonio Martín Sánchez", "52698413P", 59, "Inestabilidad de la marcha y vértigo", 35,
     "ENVIADO", 2 * 1440 + 480, INFORME_LEUCOARAIOSIS, None),
    ("Rosario Muñoz Gómez", "29874105A", 77, "Caída sin traumatismo craneal, sin focalidad", 15,
     "RECHAZADA", 2 * 1440 + 90, None, "Sin criterios de TAC urgente. Se deriva a valoración en consulta."),
    ("Manuel Álvarez Torres", "31456782G", 54, "Crisis convulsiva tónico-clónica generalizada", 10,
     "ENVIADO", 1440 + 400, INFORME_NORMAL, None),
    ("Isabel Romero Navarro", "77810234S", 62, "Cefalea súbita intensa, la peor de su vida", 20,
     "COMPLETADO", 1440 + 60, INFORME_NORMAL, None),
    ("José Luis Domínguez Vázquez", "48230917D", 85, "Traumatismo craneoencefálico tras caída, anticoagulado", 50,
     "COMPLETADO", 300, INFORME_NORMAL, None),
    ("Pilar Gil Serrano", "26591348J", 70, "Pérdida de visión en ojo derecho y mareo", 55,
     "EN_PROCESO", 70, None, None),
    ("Rafael Ortiz Morales", "53107629P", 63, "Parestesias en hemicuerpo izquierdo", 25,
     "EN_PROCESO", 35, None, None),
    ("Concepción Rubio Molina", "45982316A", 79, "Confusión aguda y desorientación", 65,
     "PENDIENTE", 20, None, None),
    ("David Castro Ramos", "30775481D", 48, "Paresia facial derecha y dificultad para hablar", 15,
     "PENDIENTE", 8, None, None),
    ("Encarnación Medina León", "28106653D", 88, "Mareo inespecífico", 20,
     "CANCELADA", 3 * 1440 + 30, None, None),
]

ORDEN = ["PENDIENTE", "EN_PROCESO", "COMPLETADO", "ENVIADO"]

# Misma regla que app/src/main/java/com/tfg/taclink/domain/CalculadoraPrioridad.kt
PALABRAS_ALTA = ["ictus", "convulsion", "convulsión", "perdida de fuerza", "pérdida de fuerza",
                 "perdida de conciencia", "pérdida de conciencia"]

RENOMBRAR = {
    "nombrePaciente": "pacienteNombre", "dniPaciente": "pacienteDni", "edadPaciente": "pacienteEdad",
    "timestamp": "creadaAt", "createdByUid": "creadaPorUid", "createdByEmail": "creadaPorEmail",
    "enProcesoAt": "aceptadaAt", "atendidaAt": "aceptadaAt", "atendidaByEmail": "aceptadaPorEmail",
    "imagenesTAC": "imagenesTac", "informeSubidoBy": "informeSubidoPorEmail",
    "informeEnviadoAt": "validadaAt", "informeEnviadoBy": "validadaPorEmail",
}
ESTADOS_ANTIGUOS = {"ATENDIDA": "EN_PROCESO"}


def ahora_ms() -> int:
    return int(time.time() * 1000)


def normalizar_dni(dni: str) -> str:
    return (dni or "").strip().upper().replace(" ", "").replace("-", "")


def calcular_prioridad(minutos: int, motivo: str) -> str:
    texto = motivo.lower()
    if minutos >= 60:
        return "ALTA"
    if any(p in texto for p in PALABRAS_ALTA):
        return "ALTA"
    if 30 <= minutos <= 59:
        return "MEDIA"
    return "BAJA"


# --------------------------------------------------------------------------- órdenes

def crear_usuarios(db) -> None:
    if not CONTRASENA_PRUEBA:
        sys.exit("Define la variable de entorno TACLINK_TEST_PASSWORD con la contraseña de los usuarios de prueba.")
    for email, rol, nombre, apellidos, dni, tel, sexo, nacimiento in USUARIOS:
        try:
            usuario = auth.get_user_by_email(email)
            print(f"  ya existía  {email}")
        except auth.UserNotFoundError:
            usuario = auth.create_user(email=email, password=CONTRASENA_PRUEBA,
                                       display_name=f"{nombre} {apellidos}")
            print(f"  creado      {email:<28} {rol}")
        db.collection("usuarios").document(usuario.uid).set({
            "email": email, "rol": rol, "nombre": nombre, "apellidos": apellidos,
            "dni": normalizar_dni(dni), "telefono": tel, "sexo": sexo or "No especificado",
            "fechaNacimiento": nacimiento, "activo": True, "creadoAt": ahora_ms() - 30 * 86_400_000,
        }, merge=True)
    print("\nContraseña de los usuarios de demostración: la de TACLINK_TEST_PASSWORD")


def _evento(tipo, anterior, nuevo, email, uids, fecha):
    return {"tipo": tipo, "estadoAnterior": anterior, "estadoNuevo": nuevo,
            "usuarioUid": uids[email], "usuarioEmail": email, "fecha": fecha}


def crear_ejemplos(db) -> None:
    uids = {}
    for email in URG + RAD + NEU:
        try:
            uids[email] = auth.get_user_by_email(email).uid
        except auth.UserNotFoundError:
            sys.exit("Primero ejecuta la orden 'usuarios'.")

    t0 = ahora_ms()
    minuto = 60_000

    for i, (nombre, dni, edad, motivo, sintomas, estado, hace, informe, rechazo) in enumerate(EJEMPLOS):
        urg, rad, neu = URG[i % 2], RAD[i % 2], NEU[(i + 1) % 2]
        creada = t0 - hace * minuto
        # Tiempos de proceso algo distintos en cada caso, para que los indicadores sean creíbles
        t_acepta = creada + (6 + i % 7) * minuto
        t_informe = t_acepta + (18 + (i * 5) % 20) * minuto
        t_valida = t_informe + (15 + (i * 7) % 30) * minuto

        doc = {
            "pacienteNombre": nombre, "pacienteDni": normalizar_dni(dni), "pacienteEdad": edad,
            "motivo": motivo, "tiempoSintomasMin": sintomas,
            "prioridad": calcular_prioridad(sintomas, motivo), "estado": estado,
            "creadaAt": creada, "creadaPorUid": uids[urg], "creadaPorEmail": urg,
            "imagenesTac": [], "estadoIa": "SIN_ANALIZAR", "analisisIaId": None,
        }
        eventos = [_evento("CREADA", None, "PENDIENTE", urg, uids, creada)]

        alcanzado = ORDEN.index(estado) if estado in ORDEN else 0
        if alcanzado >= 1:
            doc.update({"aceptadaAt": t_acepta, "aceptadaPorEmail": rad})
            eventos.append(_evento("ACEPTADA", "PENDIENTE", "EN_PROCESO", rad, uids, t_acepta))
        if alcanzado >= 2:
            doc.update({"informeTexto": informe, "informeSubidoAt": t_informe, "informeSubidoPorEmail": rad})
            eventos.append(_evento("INFORME_SUBIDO", "EN_PROCESO", "COMPLETADO", rad, uids, t_informe))
        if alcanzado >= 3:
            doc.update({
                "validadaAt": t_valida, "validadaPorEmail": neu,
                "diagnosticoNeurologico": "Sin evidencia de lesión aguda en TAC",
                "informeNeurologico": "Exploración neurológica sin focalidad. NIHSS 0. "
                                      "Se recomienda control en consulta de Neurología en 3 meses.",
            })
            eventos.append(_evento("VALIDADA", "COMPLETADO", "ENVIADO", neu, uids, t_valida))
        if estado == "RECHAZADA":
            doc.update({"rechazoMotivo": rechazo, "cerradaAt": t_acepta, "cerradaPorEmail": rad})
            eventos.append(_evento("RECHAZADA", "PENDIENTE", "RECHAZADA", rad, uids, t_acepta))
        if estado == "CANCELADA":
            doc.update({"cerradaAt": creada + 4 * minuto, "cerradaPorEmail": urg})
            eventos.append(_evento("CANCELADA", "PENDIENTE", "CANCELADA", urg, uids, creada + 4 * minuto))

        ref = db.collection("solicitudes_tac").document()
        ref.set(doc)
        for ev in eventos:
            ref.collection("eventos").document().set(ev)
        print(f"  {estado:<11} {doc['prioridad']:<6} {nombre}")


def migrar(db) -> None:
    n = 0
    for snap in db.collection("solicitudes_tac").stream():
        datos = snap.to_dict() or {}
        cambios, borrar = {}, []
        for viejo, nuevo in RENOMBRAR.items():
            if viejo in datos:
                if nuevo not in datos and nuevo not in cambios:
                    cambios[nuevo] = datos[viejo]
                borrar.append(viejo)
        if datos.get("estado") in ESTADOS_ANTIGUOS:
            cambios["estado"] = ESTADOS_ANTIGUOS[datos["estado"]]
        if "pacienteDni" in cambios:
            cambios["pacienteDni"] = normalizar_dni(cambios["pacienteDni"])
        cambios.setdefault("imagenesTac", datos.get("imagenesTac", datos.get("imagenesTAC", [])))
        if "estadoIa" not in datos:
            cambios["estadoIa"] = "SIN_ANALIZAR"
            cambios["analisisIaId"] = None
        for campo in borrar:
            cambios[campo] = firestore.DELETE_FIELD
        if cambios:
            snap.reference.update(cambios)
            n += 1
    print(f"  {n} solicitudes migradas")


def borrar_coleccion(db, nombre: str) -> int:
    total = 0
    for snap in db.collection(nombre).stream():
        for sub in snap.reference.collections():
            for d in sub.stream():
                d.reference.delete()
        snap.reference.delete()
        total += 1
    return total


def borrar_cuentas_demo() -> int:
    """Borra de Authentication solo las cuentas que terminan en @taclink.test."""
    uids = [u.uid for u in auth.list_users().iterate_all() if (u.email or "").endswith(DOMINIO)]
    if uids:
        auth.delete_users(uids)
    return len(uids)


def borrar_antiguo(db, todo: bool) -> None:
    colecciones = ["Medicos", "pacientes", "Pacientes"]
    if todo:
        colecciones += ["solicitudes_tac", "usuarios"]
    for nombre in colecciones:
        print(f"  {nombre}: {borrar_coleccion(db, nombre)} documentos borrados")
    if todo:
        print(f"  Authentication: {borrar_cuentas_demo()} cuentas {DOMINIO} borradas")


# --------------------------------------------------------------------------- main

def main() -> None:
    parser = argparse.ArgumentParser(description="Datos de demostración de TACLink en Firestore")
    parser.add_argument("--credenciales", required=True, help="Ruta al JSON de la cuenta de servicio")
    parser.add_argument("orden", choices=["reset", "usuarios", "ejemplos", "migrar", "borrar-antiguo"])
    parser.add_argument("--todo", action="store_true", help="Con borrar-antiguo: borra también solicitudes y usuarios")
    parser.add_argument("--confirmar", action="store_true", help="Necesario para borrar")
    args = parser.parse_args()

    firebase_admin.initialize_app(credentials.Certificate(args.credenciales))
    db = firestore.client()

    if args.orden in ("reset", "borrar-antiguo") and not args.confirmar:
        sys.exit("Esto borra datos. Repite la orden añadiendo --confirmar.")

    if args.orden == "reset":
        print("Borrando datos anteriores...")
        borrar_antiguo(db, todo=True)
        print("\nCreando usuarios...")
        crear_usuarios(db)
        print("\nCreando solicitudes...")
        crear_ejemplos(db)
    elif args.orden == "usuarios":
        crear_usuarios(db)
    elif args.orden == "ejemplos":
        crear_ejemplos(db)
    elif args.orden == "migrar":
        migrar(db)
    elif args.orden == "borrar-antiguo":
        borrar_antiguo(db, args.todo)


if __name__ == "__main__":
    main()
