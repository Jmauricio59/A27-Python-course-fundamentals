# Sistema de Renta de Vehículos

Evaluación final – Academia Java y Python (AXITY).
Aplicación web para gestionar clientes, vehículos, rentas y devoluciones, con autenticación JWT y reportes básicos.

## 1. Herramientas utilizadas

| Capa | Herramienta | Versión |
|---|---|---|
| Base de datos | PostgreSQL (Docker) | 17 |
| Backend | Java | 21 |
| Backend | Maven | 3.6.3 o superior |
| Backend | Spring Boot (web MVC, Data JPA, Security, Validation) | 4.2.0 |
| Backend | JJWT (tokens JWT) | 0.12.6 |
| Backend | JUnit 5 + Mockito (pruebas unitarias) | las de Spring Boot |
| Frontend | Angular | 22 |
| Frontend | Node.js | 24 LTS |
| Otros | Docker / Docker Compose, Git | — |

## 2. Estructura del repositorio

```
renta-vehiculos/
├── compose.yaml           # compose oficial provisto (PostgreSQL 17, contenedor java-python-final-project)
├── db/ddl.sql             # 1.1 Archivo DDL
├── db/dml.sql             # 1.2 Archivo DML
├── backend/               # 2.1 Proyecto Java/Maven
├── frontend/              # 3.1 Proyecto Angular
└── docs/DOCUMENTACION_TECNICA.md   # 4.1, 4.2 y 4.3
```

## 3. Configuración

1. Clonar el repositorio.
2. Levantar la base de datos con el `compose.yaml` provisto (desde la raíz del proyecto):
   ```bash
   docker compose up -d
   ```
   Credenciales del compose: usuario `postgres`, contraseña `admin123`, base `postgres`, puerto `5432`.
3. Crear las tablas y cargar los datos. **Es automático:** al arrancar, el backend ejecuta `db/ddl.sql` y `db/dml.sql`
   (ambos son idempotentes, se pueden ejecutar varias veces sin duplicar nada).
   Si prefieres cargarlos a mano:
   ```bash
   # Linux / macOS / Git Bash
   docker exec -i java-python-final-project psql -U postgres -d postgres < db/ddl.sql
   docker exec -i java-python-final-project psql -U postgres -d postgres < db/dml.sql
   # PowerShell
   Get-Content db/ddl.sql -Raw | docker exec -i java-python-final-project psql -U postgres -d postgres
   Get-Content db/dml.sql -Raw | docker exec -i java-python-final-project psql -U postgres -d postgres
   ```
   Para empezar de cero: `docker compose down -v && docker compose up -d`.
4. Los parámetros del backend están en `backend/src/main/resources/application.properties`
   (conexión a BD, secreto y expiración del JWT, origen CORS). Los valores por defecto funcionan con el `compose.yaml`.

## 4. Ejecución

**Backend** (puerto 8080; ejecutarlo desde la carpeta `backend/`, así encuentra `../db/*.sql`):
```bash
cd backend
mvn spring-boot:run
```

**Pruebas unitarias:**
```bash
cd backend
mvn test
```

**Frontend** (puerto 4200):
```bash
cd frontend
npm install
npm start
```

Abrir <http://localhost:4200>.

**Credenciales de prueba (empleado semilla del DML):** usuario `admin` / contraseña `admin123`.

## 5. Explicación general del sistema

Flujo de negocio: **Cliente → Selección de vehículo → Disponibilidad → Renta → Devolución → Liberación del vehículo**.

- El **empleado** (único rol: `EMPLOYEE`) inicia sesión; el backend devuelve un JWT que el frontend envía en cada petición (`Authorization: Bearer ...`).
- **Clientes:** alta, edición, consulta y baja (no se puede eliminar un cliente con rentas).
- **Vehículos:** alta, edición, baja y cambio de estado (`AVAILABLE`, `RENTED`, `MAINTENANCE`, `FAULTY`). Solo `AVAILABLE` puede rentarse.
- **Rentas:** relacionan cliente + vehículo + periodo. Al registrar se muestra el estado actual del vehículo y la tarifa de su categoría (que queda "congelada" en la renta). El vehículo pasa a `RENTED`.
- **Devoluciones:** al devolver se elige el estado del vehículo (disponible / mantenimiento / con fallas), se calcula el total (tarifa × días, mínimo 1 día) y el vehículo se libera o queda no disponible.
- **Reportes:** rentas realizadas (con filtro por fechas), rentas activas y disponibilidad de vehículos.

Ver reglas de negocio, endpoints, diagramas y pruebas en [`docs/DOCUMENTACION_TECNICA.md`](docs/DOCUMENTACION_TECNICA.md).

## 6. Patrones de diseño utilizados

| Patrón | Dónde | Para qué |
|---|---|---|
| Arquitectura en capas (Controller → Service → Repository) | `backend/.../controller`, `service`, `repository` | Separación de responsabilidades |
| Repository | `repository/*` (Spring Data JPA) | Abstraer el acceso a datos |
| DTO | `dto/*` (records Java) | No exponer entidades; validar la entrada con Bean Validation |
| Strategy | `pricing/PricingStrategy` + `DailyPricingStrategy` | Cambiar la forma de calcular el cobro sin tocar `RentalService` (Open/Closed) |
| Dependency Injection | Constructores en todos los servicios | Bajo acoplamiento y pruebas unitarias con mocks (incluye `Clock` inyectable) |
| Filter (Chain of Responsibility) | `security/JwtAuthFilter` | Autenticar cada petición con el token |
| Centralized Exception Handling | `exception/GlobalExceptionHandler` | Un único formato de error para el frontend |
| Interceptor / Guard (Angular) | `auth.interceptor.ts`, `auth.guard.ts` | Adjuntar el token y proteger rutas |

```mermaid
flowchart LR
    UI[Angular] -->|HTTP + JWT| C[Controller]
    C --> S[Service]
    S --> P[PricingStrategy]
    S --> R[Repository]
    R --> DB[(PostgreSQL)]
    F[JwtAuthFilter] -.valida token.-> C
```

## 7. Pendientes / limitaciones conocidas

Actualmente el sistema se encuentra en funcionamiento de prueba sin considerar cuestiones productivas, por lo que podria diferir en funcionamiento real en el del despliegue en ambientes de alta demanda. 
