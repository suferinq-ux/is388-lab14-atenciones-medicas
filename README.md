# API de Atenciones Médicas

Trabajo del Laboratorio N.° 14 de IS388 — Construcción y Evolución de Software (UNSCH).
Es una API REST para registrar pacientes, médicos, especialidades y atenciones médicas.
El acceso es con JWT y los permisos se dividen en PACIENTE, MEDICO y ADMIN.

## Tecnologías

- Java 25
- Spring Boot 4.1.3
- Spring Security con JWT
- Spring Data JPA / Hibernate
- H2 para desarrollo y MySQL 8 para despliegue
- Maven Wrapper

## Cómo ejecutarlo

Solo se necesita tener el JDK 25 instalado.

```powershell
cd backend
.\mvnw.cmd spring-boot:run
```

En Linux o macOS:

```bash
cd backend
./mvnw spring-boot:run
```

La aplicación queda en `http://localhost:8080`. Al iniciar se crea una base H2 en
memoria con datos de ejemplo. La documentación está en
`http://localhost:8080/swagger-ui.html`.

## Usuarios de prueba

| Usuario | Contraseña | Rol |
|---|---|---|
| `admin` | `Admin123*` | ADMIN |
| `medico` | `Medico123*` | MEDICO |
| `medico2` | `Medico123*` | MEDICO |
| `paciente` | `Paciente123*` | PACIENTE |
| `paciente2` | `Paciente123*` | PACIENTE |

## Endpoints principales

| Método | Ruta | Acceso |
|---|---|---|
| POST | `/api/auth/login` | público |
| GET | `/api/atenciones` | ADMIN |
| GET | `/api/atenciones/mias` | PACIENTE |
| GET | `/api/atenciones/{id}` | ADMIN, MEDICO, PACIENTE |
| POST | `/api/atenciones` | ADMIN, MEDICO |
| PUT | `/api/atenciones/{id}` | ADMIN, MEDICO |
| DELETE | `/api/atenciones/{id}` | ADMIN |
| GET | `/api/atenciones/buscar?fecha=2026-12-07&medicoId=2` | ADMIN, MEDICO |
| GET | `/api/atenciones/estadisticas/por-especialidad` | ADMIN |

También hay CRUD de personas, usuarios, pacientes, empleados y especialidades.

## Base de datos MySQL

Los scripts están en `backend/src/main/resources/db/mysql/`:

- `schema.sql`: crea la base y las tablas.
- `seed.sql`: carga los usuarios y las atenciones de ejemplo.

```bash
mysql -u root -p < schema.sql
mysql -u root -p atenciones_medicas < seed.sql
```

Para ejecutar con MySQL:

```powershell
cd backend
.\mvnw.cmd spring-boot:run "-Dspring-boot.run.profiles=mysql"
```

Las credenciales se pueden cambiar con las variables `DB_URL`, `DB_USER` y
`DB_PASSWORD`.

## Postman

Importar `postman/IS388-Lab14-Atenciones.postman_collection.json`. Los login guardan
los tokens en las variables de la colección, así que conviene ejecutar primero la
carpeta de autenticación.

## Pruebas

```powershell
cd backend
.\mvnw.cmd test
```

Son 17 pruebas de integración: login, permisos, CRUD, validaciones, paginación y
consultas por fecha y médico.
