# Documentación técnica – Sistema de Renta de Vehículos

## 1. Descripción de funcionalidad y requerimientos (punto 4.3)

### Requerimientos funcionales
| ID | Requerimiento |
|---|---|
| RF-01 | El empleado inicia sesión con usuario y contraseña y obtiene un token JWT. |
| RF-02 | Gestionar clientes (nombre completo, dirección, fecha de nacimiento, teléfono). |
| RF-03 | Gestionar vehículos (placa, marca, modelo, año, color, categoría, estado). |
| RF-04 | Categorías de vehículos con tarifa diaria (Económico, Sedán, SUV). |
| RF-05 | Consultar vehículos disponibles. |
| RF-06 | Registrar una renta: cliente + vehículo + periodo; el vehículo pasa a RENTED. |
| RF-07 | Mostrar el estado actual del vehículo al iniciar la renta. |
| RF-08 | Registrar la devolución, actualizar el estado del vehículo y calcular el total. |
| RF-09 | Un vehículo con falla mecánica o en mantenimiento no puede rentarse. |
| RF-10 | Reportes: rentas realizadas, rentas activas, disponibilidad de vehículos. |
| RF-11 | Debe existir al menos un empleado en la BD (DML). Los empleados tienen nombre completo, número de empleado, fecha de nacimiento y teléfono. |

### Requerimientos no funcionales
Ejecución 100 % local · Docker solo para PostgreSQL · endpoints protegidos con JWT (rol EMPLOYEE) · validación de entrada · manejo centralizado de errores · pruebas unitarias · control de versiones con Git.

### Reglas de negocio
| ID | Regla | Dónde se aplica |
|---|---|---|
| RN-01 | Solo un vehículo `AVAILABLE` puede rentarse. | `RentalService.ensureVehicleCanBeRented` |
| RN-02 | Un vehículo con renta activa no puede rentarse de nuevo (también protegido por índice único parcial en BD). | `RentalService`, `ddl.sql` |
| RN-03 | La fecha final no puede ser anterior a la inicial; la inicial no puede ser anterior a hoy. | `RentalService.create` |
| RN-04 | La tarifa se toma de la categoría del vehículo y se guarda en la renta (no cambia si luego cambia la categoría). | `RentalService.create` |
| RN-05 | Total = tarifa × días entre inicio y devolución (mínimo 1 día). | `DailyPricingStrategy` |
| RN-06 | Al devolver, el estado del vehículo puede ser AVAILABLE, MAINTENANCE o FAULTY (nunca RENTED). Si queda MAINTENANCE/FAULTY no está disponible. | `RentalService.registerReturn` |
| RN-07 | Una renta finalizada no puede devolverse otra vez; la fecha de devolución no puede ser anterior al inicio. | `RentalService.registerReturn` |
| RN-08 | El estado RENTED solo lo asigna una renta; no puede cambiarse manualmente ni modificarse mientras la renta está activa. | `VehicleService` |
| RN-09 | La placa es única (se normaliza a mayúsculas). | `VehicleService`, `ddl.sql` |
| RN-10 | No se elimina un cliente o vehículo con rentas registradas. | `CustomerService`, `VehicleService` |
| RN-11 | **(Supuesto)** El cliente debe ser mayor de 18 años. | `CustomerService` |

## 2. Pasos previos a la codificación (punto 4.1)

### Modelo entidad–relación
```mermaid
erDiagram
    EMPLOYEE ||--o{ RENTAL : registra
    CUSTOMER ||--o{ RENTAL : solicita
    VEHICLE  ||--o{ RENTAL : es_rentado
    VEHICLE_CATEGORY ||--o{ VEHICLE : clasifica

    EMPLOYEE { bigint id PK
        string full_name
        string employee_number UK
        date birth_date
        string phone
        string username UK
        string password_hash
        string role }
    CUSTOMER { bigint id PK
        string full_name
        string address
        date birth_date
        string phone }
    VEHICLE_CATEGORY { bigint id PK
        string name UK
        string description
        decimal daily_rate }
    VEHICLE { bigint id PK
        string plate UK
        string brand
        string model
        int year
        string color
        bigint category_id FK
        string status }
    RENTAL { bigint id PK
        bigint customer_id FK
        bigint vehicle_id FK
        bigint employee_id FK
        date start_date
        date expected_end_date
        date actual_return_date
        decimal daily_rate
        decimal total_amount
        string status
        string vehicle_status_at_start
        string vehicle_status_at_return
        string notes }
```

### Estados del vehículo
```mermaid
stateDiagram-v2
    [*] --> AVAILABLE
    AVAILABLE --> RENTED: registrar renta
    RENTED --> AVAILABLE: devolución sin problemas
    RENTED --> MAINTENANCE: devolución a mantenimiento
    RENTED --> FAULTY: devolución con fallas
    AVAILABLE --> MAINTENANCE: cambio manual
    AVAILABLE --> FAULTY: cambio manual
    MAINTENANCE --> AVAILABLE: reparado
    FAULTY --> AVAILABLE: reparado
```

### Secuencia: registrar renta
```mermaid
sequenceDiagram
    actor E as Empleado
    participant UI as Angular
    participant API as RentalController
    participant S as RentalService
    participant DB as PostgreSQL
    E->>UI: elige cliente, vehículo y fechas
    UI->>API: POST /api/rentals (JWT)
    API->>S: create(request, username)
    S->>DB: buscar empleado, cliente y vehículo
    S->>S: validar fechas y estado del vehículo
    alt vehículo no disponible
        S-->>UI: 422 mensaje de negocio
    else disponible
        S->>DB: guardar renta ACTIVE y vehículo RENTED
        S-->>UI: 201 RentalResponse
    end
```

### Algoritmos (pseudocódigo)
```
registrarRenta(solicitud, usuario):
    si solicitud.inicio < hoy                → error "inicio anterior a hoy"
    si solicitud.fin < solicitud.inicio      → error "rango de fechas inválido"
    empleado = buscar(usuario); cliente = buscar(solicitud.cliente); vehiculo = buscar(solicitud.vehiculo)
    si vehiculo.estado != DISPONIBLE         → error según estado (rentado / fallas / mantenimiento)
    si existe renta ACTIVA del vehiculo      → error
    renta = nueva(cliente, vehiculo, empleado, fechas, tarifa = vehiculo.categoria.tarifa, estadoInicial = vehiculo.estado)
    vehiculo.estado = RENTADO
    guardar(vehiculo, renta)

registrarDevolucion(idRenta, fechaDev, estadoFinal, notas):
    renta = buscar(idRenta)
    si renta.estado != ACTIVA                → error "ya finalizada"
    si estadoFinal == RENTADO                → error
    fecha = fechaDev o hoy; si fecha < renta.inicio → error
    renta.total = tarifa * max(1, dias(renta.inicio, fecha))
    renta.estado = FINALIZADA; renta.estadoFinal = estadoFinal
    vehiculo.estado = estadoFinal            // DISPONIBLE libera; MANTENIMIENTO/FALLAS lo bloquean
    guardar(vehiculo, renta)
```

## 3. API REST

Todas las rutas `/api/**` requieren `Authorization: Bearer <token>`, excepto `/api/auth/login`.

| Método | Ruta | Descripción |
|---|---|---|
| POST | `/api/auth/login` | Login → `{token, tokenType, expiresInMs, employeeName}` |
| GET / POST | `/api/customers` | Listar / crear clientes |
| GET / PUT / DELETE | `/api/customers/{id}` | Consultar / editar / eliminar |
| GET | `/api/categories` | Categorías y tarifas |
| GET / POST | `/api/vehicles` | Listar / crear vehículos |
| GET | `/api/vehicles/available` | Solo disponibles |
| GET / PUT / DELETE | `/api/vehicles/{id}` | Consultar / editar / eliminar |
| PATCH | `/api/vehicles/{id}/status` | Cambiar estado (`{"status":"MAINTENANCE"}`) |
| GET / POST | `/api/rentals` | Listar / registrar renta |
| GET | `/api/rentals/active`, `/api/rentals/{id}` | Activas / detalle |
| PUT | `/api/rentals/{id}/return` | Registrar devolución |
| GET | `/api/reports/rentals?from=&to=` | Rentas realizadas (fechas opcionales `yyyy-MM-dd`) |
| GET | `/api/reports/active-rentals` | Rentas activas |
| GET | `/api/reports/vehicle-availability` | Conteo por estado + listado |

Errores: `400` validación (con `fieldErrors`), `401` sin sesión o credenciales inválidas, `404` no encontrado, `422` regla de negocio, `500` error interno.

## 4. Pasos para probar el aplicativo (punto 4.2)

1. `docker compose up -d` (usa el `compose.yaml` provisto). Las tablas y datos se crean al arrancar el backend; para verificar la BD: `docker exec -it java-python-final-project psql -U postgres -d postgres -c "SELECT * FROM vehicle;"`
2. `cd backend && mvn test` (pruebas unitarias) y luego `mvn spring-boot:run`.
3. `cd frontend && npm install && npm start` → <http://localhost:4200>.
4. Entrar con `admin` / `admin123`.
5. Flujo sugerido:
   1. **Vehículos:** ver que `JKL-012` (con fallas) y `PQR-678` (mantenimiento) no aparecen al rentar.
   2. **Rentas:** crear una renta con un cliente y `ABC-123` → el vehículo pasa a *Rentado* y desaparece de la lista de disponibles.
   3. Intentar rentarlo otra vez (desde otra pestaña o por API) → error de negocio.
   4. **Devolver** con estado *Con fallas mecánicas* → el vehículo queda *no disponible*; total = tarifa × días.
   5. **Reportes:** revisar disponibilidad, activas y realizadas.
6. Prueba rápida por API:
   ```bash
   TOKEN=$(curl -s -X POST localhost:8080/api/auth/login -H 'Content-Type: application/json' \
     -d '{"username":"admin","password":"admin123"}' | python -c "import sys,json;print(json.load(sys.stdin)['token'])")
   curl -H "Authorization: Bearer $TOKEN" localhost:8080/api/vehicles/available
   ```

### Pruebas unitarias incluidas (37)
`RentalServiceTest` (renta/devolución y todas las reglas de negocio), `VehicleServiceTest`, `CustomerServiceTest`, `ReportServiceTest` y `DailyPricingStrategyTest`. Usan Mockito para aislar los repositorios y un `Clock` fijo para que no dependan de la fecha real.

## 5. Estado de la entrega / limitaciones conocidas

Dicho proyecto aun cuenta con deficiencias en validaciones para la consulta en base de datos, por ello, puede presentar inconsistencias o retraso al realizar una consulta. Mientras tanto, el proyecto se encuentra en un avance del 95%  
