# TransTurkish Backend

Microservicio REST del proyecto educativo TransTurkish (DSY1105, Duoc UC). Gestiona vocabulario, usuarios y sesiones de la aplicación Android.

**Integrantes:** Joaquín Hoces y Alonso Payacán.

## Tecnologías y arquitectura

Java 21, Spring Boot, Spring Web MVC, Spring Data JPA, Hibernate, H2, Maven, BCrypt, SHA-256, JUnit y Mockito.

- `controller`: solicitudes REST, validación y respuestas HTTP.
- `model`: entidades `Palabra` y `Usuario`.
- `repository`: persistencia y consultas mediante JPA.
- `config`: configuración de seguridad y vocabulario inicial para Railway.

Flujo: Android → Retrofit → Controller → Repository → H2.

## API REST

| Método | Ruta | Función |
|---|---|---|
| GET | `/api/palabras` | Consultar vocabulario |
| POST | `/api/palabras` | Crear palabra |
| PUT | `/api/palabras/{id}` | Actualizar palabra |
| DELETE | `/api/palabras/{id}` | Eliminar palabra |
| POST | `/api/usuarios/registro` | Registrar usuario |
| POST | `/api/auth/login` | Iniciar sesión |
| GET | `/api/usuarios/me` | Consultar perfil |
| POST | `/api/auth/logout` | Cerrar sesión |

Ejemplo de palabra: `{"turco":"Merhaba","espanol":"Hola"}`.

Se utilizan respuestas HTTP de éxito y errores 400, 401, 403, 404 y 409 según la operación. El servidor valida entradas y duplicados.

## Seguridad y persistencia

Las contraseñas se almacenan con BCrypt; los tokens de sesión se guardan mediante su hash SHA-256. Las sesiones expiran a los siete días y pueden invalidarse al cerrar sesión. El perfil y el cierre de sesión requieren Bearer. En el perfil Railway, las modificaciones de vocabulario requieren sesión válida y se restringe el registro e inicio de sesión a los correos de demostración configurados. La consulta de vocabulario permanece pública.

La restricción por correo no verifica la identidad del propietario. El servicio está destinado a una demostración académica con datos ficticios, no a producción comercial. Futuras mejoras: verificación de correo, roles y límites de intentos.

H2 local utiliza `jdbc:h2:file:./transturkishdb`. En Railway utiliza el volumen persistente `/data`, con `jdbc:h2:file:/data/transturkishdb`. Hibernate mantiene el esquema mediante `ddl-auto=update`. El perfil remoto inicializa diez palabras cuando la tabla está vacía al arrancar.

## Ejecutar localmente

Requiere Java 21 y el Maven Wrapper incluido.

```powershell
.\mvnw.cmd spring-boot:run
```

URL: `http://localhost:8080/api/palabras`. Usar datos de prueba y evitar exponer el perfil local a Internet.

## Despliegue Railway

URL HTTPS: https://transturkish-backend-production.up.railway.app

El servicio utiliza el `Dockerfile` del repositorio y el perfil `application-railway.properties`. Configuración del servicio:

| Variable | Configuración |
|---|---|
| `SPRING_PROFILES_ACTIVE` | `railway` |
| `PORT` | `8080` |
| `TT_DB_PASSWORD` | Secreto privado de Railway |
| `TT_DEMO_EMAILS` | Correos ficticios autorizados |
| `RAILWAY_VOLUME_MOUNT_PATH` | Proporcionada por Railway al asociar el volumen `/data` |

Las credenciales no se publican. Con la CLI vinculada al servicio y las variables configuradas, ejecutar `railway up --service transturkish-backend`. Verificar el estado con `railway status` y los registros con `railway logs --latest --lines 80`.

El servicio se verificó online y con el perfil Railway activo, conexión H2 al volumen y Tomcat en el puerto 8080. La aplicación Android se probó desde un teléfono con datos móviles, según la comprobación de los integrantes. La disponibilidad depende de los créditos y recursos de la plataforma.

## Pruebas automatizadas

Resultado final del 29 de noviembre de 2026: **31 pruebas ejecutadas, 31 aprobadas, 0 fallos, 0 errores, 0 omitidas**.

```powershell
.\mvnw.cmd test
```

Informes: `target/surefire-reports`. Las pruebas comprueban CRUD, validación, autenticación, sesiones y restricciones de seguridad. Las pruebas de contexto utilizan H2 en memoria para aislar los datos de ejecución.

## Aplicación Android y colaboración

Repositorio Android: https://github.com/johoces-lgtm/transturkish

Alonso: desarrollo inicial de Spring Boot, H2, entidades y endpoints de vocabulario. Joaquín: validaciones, autenticación, sesiones, pruebas, integración Android, despliegue y documentación. Las contribuciones se conservan en el historial de GitHub.
