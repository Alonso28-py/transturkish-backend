# TransTurkish Backend

## Descripción

Microservicio REST de TransTurkish, aplicación móvil educativa para el aprendizaje del idioma turco.

Administra el vocabulario, las cuentas de usuario y las sesiones utilizadas por la aplicación Android.

## Integrantes

- Joaquín Hoces
- Alonso Payacán

## Tecnologías

- Java 21
- Spring Boot
- Spring Web MVC
- Spring Data JPA
- Hibernate
- H2
- Maven
- BCrypt
- SHA-256
- JUnit 5
- Mockito
- Git y GitHub

## Arquitectura

El backend separa sus responsabilidades mediante las siguientes capas:

- Controller: recibe solicitudes HTTP y devuelve respuestas.
- Model: representa las entidades Palabra y Usuario.
- Repository: permite consultar y modificar la base de datos mediante Spring Data JPA.

Flujo de comunicación:

Android -> Retrofit -> API REST -> Controller -> Repository -> H2

## Funcionalidades

- Consulta de vocabulario.
- Creación, actualización y eliminación de palabras.
- Validación de datos y duplicados.
- Registro de usuarios.
- Inicio y cierre de sesión.
- Consulta del perfil autenticado.
- Persistencia de cuentas y vocabulario.

## Endpoints REST

| Método | Endpoint | Descripción |
|---|---|---|
| GET | /api/palabras | Consultar vocabulario |
| POST | /api/palabras | Crear palabra |
| PUT | /api/palabras/{id} | Actualizar palabra |
| DELETE | /api/palabras/{id} | Eliminar palabra |
| POST | /api/usuarios/registro | Registrar usuario |
| POST | /api/auth/login | Iniciar sesión |
| GET | /api/usuarios/me | Consultar perfil |
| POST | /api/auth/logout | Cerrar sesión |

## Códigos HTTP

| Código | Significado |
|---|---|
| 200 | Operación correcta |
| 201 | Recurso creado |
| 204 | Operación correcta sin contenido |
| 400 | Datos inválidos |
| 401 | Credenciales o sesión inválidas |
| 404 | Recurso inexistente |
| 409 | Conflicto o datos duplicados |

## Ejemplo de vocabulario

    {
        "turco": "Merhaba",
        "espanol": "Hola"
    }

## Seguridad

Las contraseñas se almacenan mediante BCrypt.

El inicio de sesión genera un token aleatorio que permite identificar al usuario autenticado.

El servidor almacena una huella SHA-256 del token en lugar del token original.

Las sesiones tienen una duración de siete días y pueden invalidarse mediante el cierre de sesión.

La consulta del perfil y el cierre de sesión requieren autorización Bearer.

El entorno local está destinado al desarrollo y evaluación académica con datos ficticios.

## Base de datos

Se utiliza H2 en modo persistente mediante un archivo local.

Hibernate administra la estructura de las tablas con ddl-auto=update.

Los archivos de la base de datos no se publican en GitHub.

## Ejecución local

Requisitos:

- Java 21 o compatible.
- Maven Wrapper incluido en el proyecto.

En Windows:

    .\mvnw.cmd spring-boot:run

URL:

    http://localhost:8080/

Comprobar el servicio:

    http://localhost:8080/api/palabras

## Pruebas automatizadas

| Clase | Pruebas aprobadas |
|---|---:|
| AuthControllerTest | 10 |
| PalabraControllerTest | 14 |
| TransturkishBackendApplicationTests | 1 |
| Total | 25 |

Resultados verificados antes del despliegue remoto:

- Fallos: 0
- Errores: 0

Ejecutar:

    .\mvnw.cmd test

Los informes se generan en target/surefire-reports.

Las pruebas de integración utilizan bases de datos temporales en memoria para no modificar los datos de ejecución.

## Aplicación Android

https://github.com/johoces-lgtm/transturkish

## Distribución del trabajo

### Alonso Payacán

- Desarrollo inicial de Spring Boot.
- Configuración de H2.
- Entidad y repositorio de vocabulario.
- Endpoints iniciales CRUD.

### Joaquín Hoces

- Validaciones del CRUD.
- Manejo de respuestas HTTP.
- Registro y autenticación.
- Administración de sesiones.
- Pruebas automatizadas.
- Integración con Android.
- Finalización y documentación del microservicio.

## Despliegue remoto

Se contempla Railway como plataforma de alojamiento para permitir el acceso mediante HTTPS.

El despliegue remoto todavía debe configurarse y verificarse.