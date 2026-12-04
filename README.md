\# App Cine - Gestión de películas



Aplicación de escritorio desarrollada en Java 17 y Maven, con arquitectura hexagonal y base de datos MySQL.



\## Consultas CEA implementadas



1\. Buscar películas por título.

2\. Buscar películas por género.

3\. Buscar películas por clasificación de edad.

4\. Buscar películas por país.

5\. Contar películas agrupadas por país.



Las consultas utilizan JDBC y `PreparedStatement`. Se implementa `INNER JOIN` para consultar países y `GROUP BY` con `COUNT` para los conteos.



\## Exportación de informes



Los resultados se pueden exportar a:



\- JSON

\- Excel (.xlsx)

\- PDF



La exportación utiliza el patrón de diseño Strategy.



\## Notificaciones por correo



Los informes se envían mediante SMTP como archivos adjuntos. Si ocurre un error al enviar el correo, el archivo exportado se conserva.



\## Base de datos



La aplicación utiliza MySQL. Las credenciales se configuran localmente y no deben subirse al repositorio.



\## Pruebas



Ejecución de pruebas:



`mvn clean test`



Resultado de la última ejecución: \*\*242 pruebas exitosas, 0 fallidas y 0 errores.\*\*



\## Ejecución



`mvn exec:java "-Dexec.mainClass=com.jcaa.usersmanagement.Main"`



\## Entrega



\- Video de sustentación: PENDIENTE DE AGREGAR ENLACE.

\- Repositorio: https://github.com/bhincapiep1-commits/users-management-desktop

