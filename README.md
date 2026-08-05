# Portal de Denuncias · Grupo Coppel

Plataforma para el registro y seguimiento de denuncias, con un portal público para el
denunciante y un portal administrativo para comentar y cambiar el estatus de cada caso.

| Capa | Tecnología |
|------|-----------|
| Cliente | Angular 18 (standalone components, reactive forms, lazy loading) |
| API | Spring Boot 3.3 · Java 17 · Spring Data JPA · Spring Security + JWT |
| Base de datos | PostgreSQL 14+ |
| Documentación de la API | Swagger UI (springdoc-openapi) |

---

## 1. Requisitos previos

Instala esto en la computadora donde vayas a ejecutar el proyecto:

| Herramienta | Versión mínima | Cómo verificar |
|-------------|----------------|----------------|
| JDK | 17 | `java -version` |
| Maven | 3.8 (o usa el wrapper `./mvnw`) | `mvn -v` |
| Node.js | 18.19 o 20+ | `node -v` |
| npm | 9+ | `npm -v` |
| PostgreSQL | 14+ | `psql --version` |

> Si tienes Docker Desktop, puedes saltarte la instalación de PostgreSQL: en el paso 2
> se explica cómo levantarlo en un contenedor con la base ya creada.

Descargas: [JDK 17 (Temurin)](https://adoptium.net/) · [Node.js](https://nodejs.org/) · [PostgreSQL](https://www.postgresql.org/download/)

### Windows: Habilitar ejecución de scripts en PowerShell

Si ves un error `no se puede cargar el archivo ... porque la ejecución de scripts está deshabilitada`,
ejecuta esto una sola vez en PowerShell (como usuario normal):

```powershell
Set-ExecutionPolicy -ExecutionPolicy RemoteSigned -Scope CurrentUser
```

---

## 2. Preparar la base de datos

Elige **una** de las dos opciones.

### Opción A · Con Docker (la más rápida)

Desde la raíz del proyecto:

```bash
docker compose up -d
```

Eso levanta PostgreSQL en el puerto `5432`, crea la base `portal_denuncias` y ejecuta
automáticamente los tres scripts de la carpeta `database/`. No hay que hacer nada más.

Para verificar que quedó bien:

```bash
docker exec -it denuncias-db psql -U postgres -d portal_denuncias -c "\dt"
```

### Opción B · Con PostgreSQL instalado localmente

#### B1 · Automático con script (recomendado para Windows)

Desde la raíz del proyecto:

```powershell
Set-ExecutionPolicy -ExecutionPolicy Bypass -Scope Process -Force
& ".\setup-db.ps1"
```

El script creará la base de datos y ejecutará los tres scripts automáticamente. Te pedirá
la contraseña del usuario `postgres`/ colocas la tuya.

#### B2 · Manual

1. Crea la base de datos:

```bash
psql -U postgres -c "CREATE DATABASE portal_denuncias;"
```

2. Ejecuta los scripts **en orden** desde la carpeta `database/`:

```bash
cd database
psql -U postgres -d portal_denuncias -f 01_schema.sql
psql -U postgres -d portal_denuncias -f 02_seed.sql
psql -U postgres -d portal_denuncias -f 03_datos_demo.sql   # opcional
```

| Script | Qué hace |
|--------|----------|
| `01_schema.sql` | Crea tablas, llaves foráneas, restricciones y la secuencia del folio |
| `02_seed.sql` | Carga los catálogos (empresas, países, estados, estatus) y los usuarios administradores |
| `03_datos_demo.sql` | *Opcional.* Tres denuncias de ejemplo para ver el portal admin con datos |

> Los scripts empiezan con `DROP TABLE IF EXISTS`, así que puedes volver a ejecutarlos
> cuando quieras para dejar la base como nueva.

---

## 3. Levantar el backend

```bash
cd backend
mvn spring-boot:run
```

La API queda en **http://localhost:8080** y la documentación interactiva en
**http://localhost:8080/swagger-ui.html**.

### Si tus datos de conexión son distintos

El backend lee variables de entorno y, si no existen, usa los valores por omisión
(`localhost:5432`, usuario `postgres`, contraseña `postgres`). Para cambiarlos tienes
dos caminos:

**a)** Editar directamente `backend/src/main/resources/application.yml`.

**b)** Exportar las variables antes de arrancar:

```bash
# Linux / macOS
export DB_HOST=localhost
export DB_PORT=5432
export DB_NAME=portal_denuncias
export DB_USER=postgres
export DB_PASSWORD=tu_password
mvn spring-boot:run
```

```powershell
# Windows PowerShell
$env:DB_PASSWORD="tu_password"
mvn spring-boot:run
```

En `.env.example` está la lista completa de variables disponibles.

### Generar el .jar ejecutable

```bash
cd backend
mvn clean package
java -jar target/portal-denuncias-1.0.0.jar
```

---

## 4. Levantar el frontend

En **otra terminal** (el backend debe quedarse corriendo):

```bash
cd frontend
npm install
npm start
```

Abre **http://localhost:4200**.

La URL de la API está en `frontend/src/environments/environment.ts`. Solo hay que
cambiarla si moviste el backend a otro puerto o a otra máquina.

Para compilar la versión de producción:

```bash
npm run build     # el resultado queda en frontend/dist/
```

---

## 5. Credenciales

**Portal administrativo** (http://localhost:4200/admin/login):

| Usuario | Contraseña | Rol |
|---------|-----------|-----|
| `admin` | `Admin123*` | Administrador |
| `supervisor` | `Coppel2024*` | Administrador |

**Denuncias de ejemplo** (solo si ejecutaste `03_datos_demo.sql`): folios `10000`,
`10001` y `10002`, todas con la contraseña de seguimiento `Denuncia123`.

Las contraseñas se guardan siempre como hash BCrypt; en la base de datos nunca hay
texto plano.

---

## 6. Probar el flujo completo

1. **Registrar una denuncia** — Entra a http://localhost:4200 y elige *Registrar una
   denuncia*. Completa los 4 pasos: datos de la denuncia (la lista de estados cambia
   según el país), contacto (anónimo o con tus datos), detalle con la fecha de los
   hechos y la contraseña, y por último la revisión. Al enviar aparece el folio de
   5 dígitos. **Anótalo.**
2. **Consultar el folio** — Regresa al inicio, elige *Dar seguimiento* y captura el
   folio con su contraseña. Verás el estatus y el historial de comentarios (todavía vacío).
3. **Atender la denuncia** — Entra hhtp://localhost:4200/admin/login a *Acceso   administrativo* con `admin` / `Admin123*`.
   Verás el listado de folios; da clic en *Ver detalle*, agrega un comentario y cambia
   el estatus a Finalizada o Cancelada.
4. **Verificar la trazabilidad** — Vuelve al seguimiento con el folio del paso 1: el
   comentario y el nuevo estatus ya aparecen del lado del denunciante.

---

## 7. Endpoints de la API

### Públicos (portal del denunciante)

| Método | Ruta | Descripción |
|--------|------|-------------|
| `GET` | `/api/catalogos/empresas` | Empresas / organizaciones |
| `GET` | `/api/catalogos/paises` | Países |
| `GET` | `/api/catalogos/paises/{idPais}/estados` | Estados del país indicado |
| `GET` | `/api/catalogos/estatus` | Estatus de cierre disponibles |
| `POST` | `/api/denuncias` | **CU1** Registra la denuncia y devuelve el folio |
| `POST` | `/api/denuncias/seguimiento` | **CU2** Consulta con folio + contraseña |
| `POST` | `/api/auth/login` | Devuelve el token JWT del administrador |

### Protegidos (requieren `Authorization: Bearer <token>`)

| Método | Ruta | Descripción |
|--------|------|-------------|
| `GET` | `/api/admin/denuncias` | **CU3** Listado de folios |
| `GET` | `/api/admin/denuncias/{folio}` | Detalle de la denuncia |
| `POST` | `/api/admin/denuncias/{folio}/comentarios` | Agrega un comentario |
| `PUT` | `/api/admin/denuncias/{folio}/estatus` | Cambia a Finalizada o Cancelada |

El archivo `api.http` de la raíz trae todas estas llamadas listas para ejecutarse desde
VS Code (extensión REST Client) o IntelliJ.

---

## 8. Decisiones técnicas

**Arquitectura por capas.** El backend separa `controller` (expone HTTP y valida la
entrada), `service` (reglas de negocio y transacciones), `repository` (acceso a datos con
Spring Data JPA) y `entity` (modelo de dominio). Los `dto` viajan hacia el cliente, de modo
que las entidades —y datos sensibles como los hashes de contraseña— nunca se exponen.
Todo el código está orientado a objetos y las dependencias se inyectan por constructor.

**El esquema lo mandan los scripts SQL.** Hibernate corre en modo `validate`: verifica que
las entidades coincidan con las tablas, pero nunca las modifica. El script SQL es la única
fuente de verdad del esquema, que es lo que se pidió entregar.

**El folio lo genera la base de datos.** Una secuencia (`seq_folio_denuncia`, de 10000 a
99999) garantiza folios únicos de 5 dígitos aunque haya varias instancias de la API
corriendo. Una restricción `CHECK` en la tabla refuerza el formato.

**Seguridad.** Las contraseñas del administrador y las de seguimiento del denunciante se
guardan con BCrypt. El portal admin usa JWT sin estado (`SessionCreationPolicy.STATELESS`).
Un detalle intencional: al consultar un folio, el mensaje de error es el mismo si el folio
no existe o si la contraseña es incorrecta, para que nadie pueda descubrir qué folios
existen probando números.

**El anonimato se respeta en toda la cadena.** Si el denunciante eligió permanecer anónimo,
la base no almacena datos de contacto (lo impone una restricción `CHECK`) y la API tampoco
los devuelve al administrador.

**Bitácora en lugar de simple estatus.** Cada comentario y cada cambio de estatus queda
como un renglón en la tabla `comentario` con su autor, fecha y estatus resultante. Esa
trazabilidad es lo que da cumplimiento al tema legal que menciona el requerimiento.

**Estatus como catálogo.** `EN_PROCESO` se asigna al registrar; el administrador solo puede
aplicar los estatus marcados como finales (`FINALIZADA`, `CANCELADA`), y una denuncia ya
cerrada no admite más cambios.

**Frontend.** Angular con componentes standalone, formularios reactivos con validación por
paso, señales (`signal`/`computed`) para el estado local, carga diferida de las rutas
administrativas, un guard que protege el portal admin y un interceptor que agrega el token
y redirige al login si la sesión expiró.

---

## 9. Estructura del proyecto

```
portal-denuncias/
├── database/
│   ├── 01_schema.sql          Tablas, llaves foráneas, restricciones y secuencia
│   ├── 02_seed.sql            Catálogos y usuarios administradores
│   └── 03_datos_demo.sql      Denuncias de ejemplo (opcional)
├── backend/
│   ├── pom.xml
│   └── src/main/
│       ├── java/com/coppel/denuncias/
│       │   ├── config/        Seguridad, CORS y OpenAPI
│       │   ├── controller/    Endpoints REST
│       │   ├── dto/           Objetos de entrada y salida con validaciones
│       │   ├── entity/        Entidades JPA
│       │   ├── exception/     Excepciones y manejador global de errores
│       │   ├── repository/    Repositorios Spring Data
│       │   ├── security/      JWT: servicio, filtro y carga de usuarios
│       │   └── service/       Reglas de negocio
│       └── resources/application.yml
├── frontend/
│   └── src/app/
│       ├── core/              Servicios HTTP, modelos, guard e interceptor
│       └── pages/
│           ├── inicio/        Pantalla "Línea de Denuncia"
│           ├── registro/      Registro en 4 pasos
│           ├── seguimiento/   Consulta por folio y contraseña
│           └── admin/         Login, listado y detalle
├── docker-compose.yml         PostgreSQL listo para usarse
├── api.http                   Peticiones de ejemplo
└── .env.example               Variables de entorno disponibles
```

