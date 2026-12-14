# Registro e inicio de sesión
Harold Alvarez de los Reyes · SENA · ADSO · GA7-220501096-AA5-EV01

El cliente envía credenciales en JSON. El servicio valida sus campos y consulta SQLite. El registro crea una fila por usuario; el inicio de sesión comprueba las credenciales y devuelve el resultado. Los datos persisten al reiniciar el servidor.

## Ejecutar
Desde esta carpeta, ejecutar `python3 servicio.py` (en Windows, `py servicio.py`). Requiere Python 3 con SQLite, sin paquetes adicionales. En Postman, crear dos solicitudes POST con Body → raw → JSON. Ejecutar primero el registro y luego el login.

| Solicitud | Cuerpo JSON de ejemplo | Resultado |
|---|---|---|
| POST http://127.0.0.1:8000/registro | {"usuario":"aprendiz","contrasena":"Ejemplo_2026"} | 201, Registro satisfactorio. |
| POST http://127.0.0.1:8000/login | {"usuario":"aprendiz","contrasena":"Ejemplo_2026"} | 200, Autenticación satisfactoria. |

Cambiar la contraseña por OtraClave_123 devuelve 401. Repetir el registro devuelve 409. Una contraseña de menos de 8 caracteres devuelve 400. Las respuestas incluyen un campo JSON llamado mensaje.
