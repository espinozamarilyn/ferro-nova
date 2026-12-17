# FerroNova

Sistema web de gestión y venta de artículos de ferretería.

## Tecnologías

- Backend: Java 25 y Spring Boot.
- Frontend: Angular 21 y PrimeNG.
- Base de datos: MariaDB.
- Seguridad: Keycloak.
- API: REST con documentación OpenAPI / Swagger.
- Integración continua y despliegue continuo: TeamCity.
- Control de versiones: Git y GitHub.

## Integración continua

El repositorio utiliza la rama master.

TeamCity contiene dos configuraciones independientes:

- FerroNova-Backend: compilación Maven y pruebas automatizadas.
- FerroNova-Frontend: instalación de dependencias y compilación Angular.

Los cambios publicados en master activan ambas compilaciones.
