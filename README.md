# Estacas solares para monitoreo de cultivos
Harold Alvarez de los Reyes · SENA · Análisis y Desarrollo de Software

## Iniciar el proyecto
Descomprimir el archivo completo. Se necesita Java 21 o posterior instalado. En Windows abrir java/Iniciar.bat. En Linux o macOS ejecutar bash java/iniciar.sh desde esta carpeta. Abrir http://127.0.0.1:8080/panel. Detener con Ctrl+C. La primera apertura del panel compila la JSP y puede tardar unos segundos.

El sistema crea java/cultivos.mv.db al iniciar. El motor H2 conserva las estacas y lecturas después de cerrar el programa. Para respaldo, detener el servidor y copiar ese archivo. Las bibliotecas y clases compiladas vienen incluidas.

## Recorrido
Registrar SOL-01 en el lote de cacao. Seleccionar la estaca, ingresar fecha, temperatura, humedad y luminosidad. Una lectura de 24 % de humedad genera un evento. Compararlo con una lectura de 30 %. El umbral es un supuesto del ejercicio. Las lecturas se introducen manualmente o mediante POST; no se conectó hardware físico.

## Proyecto
java/src/cultivo contiene el controlador HTTP, las operaciones de datos y el inicio de Tomcat. java/web/WEB-INF contiene la vista JSP y su configuración. java/clases contiene el código compilado. La página web y la API consultan las mismas tablas. Los formularios usan GET para visualizar y POST para registrar. La clave foránea impide guardar lecturas sin estaca.

Para recompilar, desde java ejecutar con JDK 21: javac -encoding UTF-8 -cp "lib/*" -d clases src/cultivo/Inicio.java src/cultivo/Datos.java src/cultivo/Controlador.java

## Repetir pruebas
Con el servidor iniciado, importar pruebas/Estacas.postman_collection.json en Postman y ejecutar la colección completa en orden. También se puede ejecutar postman collection run pruebas/Estacas.postman_collection.json desde esta carpeta. Cada ejecución genera su propio código para evitar duplicados entre pruebas.

## Historial
Ejecutar git clone historial.bundle revision para abrir el historial incluido. El flujo local usa Tomcat 10.1.52, Servlet 6, Jasper, Jackson y H2 2.3.232. Servidor ligado a la interfaz local, puerto 8080.
