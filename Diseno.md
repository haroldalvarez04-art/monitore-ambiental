# Diseño del módulo web de cultivos
Harold Alvarez de los Reyes · GA7-220501096-AA2-EV02

| Historia | Criterio de aceptación | Componente |
|---|---|---|
| Como encargado quiero asociar una estaca a un lote. | Código único y lote obligatorio; el selector muestra el alta. | Formulario de estacas y tabla ESTACAS |
| Como encargado quiero registrar las condiciones medidas. | Solo se admiten fecha válida y estaca existente; las lecturas conservan magnitud y unidad. | Formulario de medición y tabla MEDICIONES |
| Como encargado quiero identificar lecturas con humedad baja. | 29 % genera alerta; 30 % no la genera. | Consulta de alertas y panel JSP |

El flujo de consulta entra por Controlador.doGet. El método Datos.listar devuelve inventario, mediciones y alertas a la vista panel.jsp. El flujo de registro entra por Controlador.doPost, que delega la validación y la escritura en Datos.guardar. Tras guardar un formulario se redirige a /panel. Los clientes de la API reciben JSON y un estado HTTP.

Una estaca admite muchas mediciones. ESTACAS.codigo es la clave primaria. MEDICIONES.estaca referencia ese código; MEDICIONES.id identifica cada lectura. La aplicación consulta el campo alerta para recuperar los eventos. El ejercicio usa datos ingresados manualmente y no requiere conectar sensores físicos.
