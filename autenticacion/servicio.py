"""Caso de registro e inicio de sesión. Harold Alvarez de los Reyes."""
import hashlib
import hmac
import json
import os
import re
import sqlite3
from http import HTTPStatus
from wsgiref.simple_server import make_server

BD = os.environ.get("CASO_BD", "usuarios.sqlite")
RONDAS = 600000


def derivar(clave, sal):
    # La sal aleatoria evita que dos claves iguales tengan el mismo resumen.
    return hashlib.pbkdf2_hmac("sha256", clave.encode(), sal, RONDAS)


def procesar(ruta, datos):
    if not isinstance(datos, dict):
        return 400, "Se esperaba un objeto JSON."
    usuario = datos.get("usuario")
    clave = datos.get("contrasena")
    if not isinstance(usuario, str) or not re.fullmatch(r"[a-zA-Z0-9_]{3,40}", usuario):
        return 400, "Usuario inválido. Usa entre 3 y 40 letras, números o guiones bajos."
    if not isinstance(clave, str) or not 8 <= len(clave) <= 128:
        return 400, "La contraseña debe tener entre 8 y 128 caracteres."
    with sqlite3.connect(BD) as db:
        db.execute("CREATE TABLE IF NOT EXISTS usuarios(nombre TEXT PRIMARY KEY, sal BLOB, resumen BLOB)")
        if ruta == "/registro":
            sal = os.urandom(16)
            try:
                db.execute("INSERT INTO usuarios VALUES (?,?,?)", (usuario, sal, derivar(clave, sal)))
            except sqlite3.IntegrityError:
                return 409, "El usuario ya existe."
            return 201, "Registro satisfactorio."
        fila = db.execute("SELECT sal, resumen FROM usuarios WHERE nombre=?", (usuario,)).fetchone()
        # Un login fallido tiene el mismo mensaje para ambos tipos de error.
        sal, resumen = fila if fila else (bytes(16), bytes(32))
        if hmac.compare_digest(derivar(clave, sal), resumen) and fila:
            return 200, "Autenticación satisfactoria."
        return 401, "Error en la autenticación."


def app(entorno, responder):
    ruta = entorno["PATH_INFO"]
    cabeceras = [("Content-Type", "application/json; charset=utf-8")]
    if ruta not in ("/registro", "/login"):
        estado, mensaje = 404, "Ruta desconocida."
    elif entorno["REQUEST_METHOD"] != "POST":
        estado, mensaje = 405, "Utiliza POST."
        cabeceras.append(("Allow", "POST"))
    elif entorno.get("CONTENT_TYPE", "").split(";")[0].strip().lower() != "application/json":
        estado, mensaje = 415, "Envía application/json."
    else:
        try:
            longitud = int(entorno.get("CONTENT_LENGTH") or 0)
            if longitud < 0 or longitud > 8192:
                estado, mensaje = 413, "Solicitud demasiado grande."
            else:
                datos = json.loads(entorno["wsgi.input"].read(longitud).decode("utf-8"))
                estado, mensaje = procesar(ruta, datos)
        except (ValueError, UnicodeError, RecursionError):
            estado, mensaje = 400, "JSON inválido."
    cuerpo = json.dumps({"mensaje": mensaje}, ensure_ascii=False).encode()
    responder(f"{estado} {HTTPStatus(estado).phrase}", cabeceras + [("Content-Length", str(len(cuerpo)))])
    return [cuerpo]


if __name__ == "__main__":
    print("API disponible en http://127.0.0.1:8000", flush=True)
    with make_server("127.0.0.1", 8000, app) as servidor:
        servidor.serve_forever()
