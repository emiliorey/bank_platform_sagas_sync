# bank-platform

Multi-module Maven project that implements a **microservices architecture** for a banking system. Includes three independent Spring Boot services coordinated by a **Saga Orchestrator** pattern.

---

## Modules

| Module | Port | Responsabilidad |
|---|---|---|
| `bank_api` | `8080` | CRUD de Bancos, Sucursales y Clientes |
| `account_service` | `8081` | Gestión de Cuentas bancarias |
| `saga-orchestrator` | `8082` | Orquesta el flujo de registro de clientes |

---

## Arquitectura

```
┌─────────────────────────────────────────────────────────┐
│                     bank-platform                       │
│                                                         │
│  ┌─────────────────────┐                                │
│  │   saga-orchestrator │  :8082                         │
│  │                     │                                │
│  │  RegisterClient     │──────────────────────┐         │
│  │  SagaOrchestrator   │                      │         │
│  └──────────┬──────────┘                      │         │
│             │ Feign HTTP                      │ Feign   │
│             │                                 │ HTTP    │
│  ┌──────────▼──────────┐           ┌──────────▼──────┐  │
│  │      bank_api       │  :8080    │ account_service │  │
│  │                     │           │                 │  │
│  │  Bank CRUD          │           │  Account CRUD   │  │
│  │  Branch endpoints   │           │  Rollback       │  │
│  │  Client endpoints   │           │                 │  │
│  │  Circuit Breaker    │           │                 │  │
│  │  Rate Limiter       │           │                 │  │
│  └─────────────────────┘           └─────────────────┘  │
│         H2 :bankdb                      H2 :accountdb   │
│                           H2 :sagadb                    │
└─────────────────────────────────────────────────────────┘
```

---

## Flujo Saga: Registro de Cliente

El flujo completo orquestado por `saga-orchestrator` realiza 4 pasos con compensaciones automáticas ante fallo.

```
POST :8082/saga/register-client
          │
          ▼
    ┌─────────────────────────────────────────────────────────┐
    │  RegisterClientSagaOrchestrator                         │
    │                                                         │
    │  STEP 1 ──► GET  :8080/bank/{uid}                       │
    │             Valida que el banco existe                  │
    │             Estado: STEP_1_BANK_VALIDATED               │
    │                                                         │
    │  STEP 2 ──► POST :8080/branches                         │
    │             Crea la sucursal bancaria                   │
    │             Estado: STEP_2_BRANCH_CREATED               │
    │                                                         │
    │  STEP 3 ──► POST :8081/accounts                         │
    │             Crea la cuenta en account_service           │
    │             Estado: STEP_3_ACCOUNT_CREATED              │
    │                                                         │
    │  STEP 4 ──► POST :8080/clients                          │
    │             Crea el cliente vinculado a la sucursal     │
    │             Estado: COMPLETED                           │
    └─────────────────────────────────────────────────────────┘
```

### Compensaciones (Saga Rollback)

```
Si falla STEP 3:
  DELETE :8080/branches/{branchUid}
  → Estado: COMPENSATED

Si falla STEP 4:
  DELETE :8081/accounts/{accountUid}/rollback
  DELETE :8080/branches/{branchUid}
  → Estado: COMPENSATED
```

Cada transición de estado persiste en la DB del orquestador antes de continuar, haciendo el flujo auditable en cualquier punto.

---

## Construcción

### Prerequisitos

- Java 17+
- Maven 3.8+

### Build completo (todos los módulos)

```bash
cd bank-platform
mvn clean package -DskipTests
```

### Build individual

```bash
mvn clean package -DskipTests -pl bank_api
mvn clean package -DskipTests -pl account_service
mvn clean package -DskipTests -pl saga-orchestrator
```

---

## Levantar los servicios

Cada servicio se levanta con su JAR independiente. El orden recomendado es `bank_api` y `account_service` primero, luego el orquestador.

```bash
# Terminal 1 — bank_api :8080
java -jar bank_api/target/bank_api-0.0.1-SNAPSHOT.jar

# Terminal 2 — account_service :8081
java -jar account_service/target/account_service-0.0.1-SNAPSHOT.jar

# Terminal 3 — saga-orchestrator :8082
java -jar saga-orchestrator/target/saga-orchestrator-0.0.1-SNAPSHOT.jar
```

### Verificar que los tres están activos

```bash
curl http://localhost:8080/actuator/health
curl http://localhost:8081/actuator/health
curl http://localhost:8082/actuator/health
```

Respuesta esperada en los tres:
```json
{"status":"UP"}
```

---

## Endpoints y Pruebas (curl)

### 1. Crear un Banco — `POST /bank`

```bash
curl -s -X POST http://localhost:8080/bank \
  -H "Content-Type: application/json" \
  -d '{
    "name":    "Banco Nacional",
    "address": "Av. Siempre Viva 742"
  }'
```

**Respuesta exitosa:**
```json
{
  "uid":     "4904da13-2506-41a4-8fe3-cfc3545cec58",
  "name":    "Banco Nacional",
  "address": "Av. Siempre Viva 742"
}
```

> Guarda el `uid` — es el `bankUid` que se usa en los siguientes pasos.

---

### 2. Consultar un Banco — `GET /bank/{uid}`

```bash
curl -s http://localhost:8080/bank/4904da13-2506-41a4-8fe3-cfc3545cec58
```

---

### 3. Actualizar un Banco — `PUT /bank/{uid}`

```bash
curl -s -X PUT http://localhost:8080/bank/4904da13-2506-41a4-8fe3-cfc3545cec58 \
  -H "Content-Type: application/json" \
  -d '{
    "name":    "Banco Nacional Actualizado",
    "address": "Av. Corrientes 1234"
  }'
```

---

### 4. Disparar el Flujo Saga — `POST /saga/register-client`

Este es el endpoint principal. Crea la sucursal, la cuenta y el cliente en una sola llamada coordinada.

```bash
curl -s -X POST http://localhost:8082/saga/register-client \
  -H "Content-Type: application/json" \
  -d '{
    "bankUid":       "4904da13-2506-41a4-8fe3-cfc3545cec58",
    "branchName":    "Sucursal Centro",
    "branchAddress": "Calle Falsa 123",
    "clientName":    "Juan Perez",
    "clientAddress": "Belgrano 456",
    "clientDu":      "12345678"
  }'
```

**Respuesta exitosa (`COMPLETED`):**
```json
{
  "sagaId":       "f971ffce-32cf-4a16-bd78-573159d2c0ed",
  "status":       "COMPLETED",
  "bankUid":      "4904da13-2506-41a4-8fe3-cfc3545cec58",
  "branchUid":    "ceb01995-0f1d-4e28-aed6-7390b625b3d6",
  "accountUid":   "91782f93-b795-4edf-8f68-899ff313974e",
  "clientUid":    "4ad65aba-7df3-4f02-8acd-d1c5b3390b4e",
  "errorMessage": null
}
```

**Respuesta con compensación (`COMPENSATED`):**
```json
{
  "sagaId":       "ea02760c-54ab-41ce-87c1-fcbe40d62039",
  "status":       "COMPENSATED",
  "bankUid":      "4904da13-...",
  "branchUid":    null,
  "accountUid":   null,
  "clientUid":    null,
  "errorMessage": "STEP_3: Connection refused"
}
```

---

### 5. Consultar estado de una Saga — `GET /saga/{sagaId}`

```bash
curl -s http://localhost:8082/saga/f971ffce-32cf-4a16-bd78-573159d2c0ed
```

**Estados posibles del campo `status`:**

| Estado | Descripción |
|---|---|
| `STARTED` | Saga iniciada |
| `STEP_1_BANK_VALIDATED` | Banco validado |
| `STEP_2_BRANCH_CREATED` | Sucursal creada |
| `STEP_3_ACCOUNT_CREATED` | Cuenta creada |
| `COMPLETED` | Todos los pasos exitosos |
| `COMPENSATING` | Ejecutando rollback |
| `COMPENSATED` | Rollback completado |
| `FAILED` | Falló antes de crear recursos (sin compensar) |

---

### 6. Endpoints internos de bank_api (usados por el orquestador)

Estos endpoints los llama el `saga-orchestrator` automáticamente, pero también pueden usarse de forma directa.

**Crear sucursal:**
```bash
curl -s -X POST http://localhost:8080/branches \
  -H "Content-Type: application/json" \
  -d '{
    "bankUid": "4904da13-2506-41a4-8fe3-cfc3545cec58",
    "name":    "Sucursal Norte",
    "address": "Rivadavia 789"
  }'
```

**Eliminar sucursal (compensación):**
```bash
curl -s -X DELETE http://localhost:8080/branches/{branchUid}
```

**Crear cliente:**
```bash
curl -s -X POST http://localhost:8080/clients \
  -H "Content-Type: application/json" \
  -d '{
    "branchUid": "ceb01995-0f1d-4e28-aed6-7390b625b3d6",
    "name":      "Maria Lopez",
    "address":   "San Martin 101",
    "du":        "87654321"
  }'
```

---

### 7. Endpoint de account_service (usado por el orquestador)

**Crear cuenta:**
```bash
curl -s -X POST http://localhost:8081/accounts \
  -H "Content-Type: application/json" \
  -d '{
    "bankUid":   "4904da13-2506-41a4-8fe3-cfc3545cec58",
    "branchUid": "ceb01995-0f1d-4e28-aed6-7390b625b3d6"
  }'
```

**Rollback de cuenta:**
```bash
curl -s -X DELETE http://localhost:8081/accounts/{accountUid}/rollback
```

---

## Consolas H2 (Base de datos en memoria)

| Servicio | URL | JDBC URL |
|---|---|---|
| bank_api | http://localhost:8080/h2-console | `jdbc:h2:mem:bankdb` |
| account_service | http://localhost:8081/h2-console | `jdbc:h2:mem:accountdb` |
| saga-orchestrator | http://localhost:8082/h2-console | `jdbc:h2:mem:sagadb` |

Usuario: `SA` — Contraseña: *(vacía)*

---

## Resiliencia — bank_api

`bank_api` implementa patrones de resiliencia en el endpoint `GET /bank/self/{uid}` (self-call vía Feign):

### Circuit Breaker

```yaml
slidingWindowSize: 5              # llamadas evaluadas
minimumNumberOfCalls: 3           # mínimo antes de evaluar
failureRateThreshold: 50          # % de fallos para abrir el circuito
waitDurationInOpenState: 10s      # tiempo abierto antes de half-open
permittedNumberOfCallsInHalfOpenState: 2
```

**Estados del circuito:**

```
CLOSED ──(50% fallos en 5 llamadas)──► OPEN
  ▲                                       │
  │                                    10 segundos
  │                                       │
  └──(llamadas de prueba OK)───── HALF-OPEN
```

**Consultar estado del circuit breaker:**
```bash
curl -s http://localhost:8080/actuator/health | grep -A5 circuitBreaker
```

### Rate Limiter

```yaml
limit-for-period: 2        # máximo 2 llamadas
limit-refresh-period: 10s  # por ventana de 10 segundos
timeout-duration: 1500ms   # tiempo de espera si se supera el límite
```

**Probar el rate limiter** (la tercera llamada en menos de 10 segundos devuelve 429):
```bash
for i in 1 2 3; do
  echo "Llamada $i:"
  curl -s -o /dev/null -w "%{http_code}\n" http://localhost:8080/bank/self/{uid}
done
```

---

## Observabilidad — Prometheus y Grafana

`bank_api` expone métricas en formato Prometheus en `/actuator/prometheus`.

**Archivos de configuración:**

```
bank_api/src/monitoring/
├── docker-compose.yml         # levanta Prometheus + Grafana
├── prometheus.yml             # scrape config apuntando a :8080
└── grafana-datasource.yml     # datasource Prometheus
```

**Levantar el stack de monitoreo:**
```bash
cd bank_api/src/monitoring
docker-compose up -d
```

**Dashboard Grafana usado:**
- Spring Boot Statistics: https://grafana.com/grafana/dashboards/6756

---

## Estructura del proyecto

```
bank-platform/
├── pom.xml                          ← Parent POM (versiones centralizadas)
│
├── bank_api/                        ← Módulo :8080
│   └── src/main/java/com/bank/bank_api/
│       ├── domain/entities/         ← Bank, BankBranch, Client
│       ├── aplication/
│       │   ├── ports/in/            ← Use cases (interfaces)
│       │   ├── ports/out/           ← Repository ports (interfaces)
│       │   └── service/             ← BankService, BankBranchService, ClientService
│       └── infraestructure/
│           ├── controllers/         ← BankController, BankBranchController, ClientController
│           ├── adapters/            ← JPA adapters
│           ├── config/              ← Feign, Swagger, Metrics
│           └── dynamicfeign/        ← Dynamic Feign Client
│
├── account_service/                 ← Módulo :8081
│   └── src/main/java/com/bank/account_service/
│       ├── domain/entities/         ← Account
│       ├── aplication/
│       │   ├── ports/               ← Use cases y Repository ports
│       │   └── service/             ← AccountService
│       └── infraestructure/
│           ├── controllers/         ← AccountController
│           └── adapters/            ← JPA adapter
│
└── saga-orchestrator/               ← Módulo :8082
    └── src/main/java/com/bank/saga_orchestrator/
        ├── domain/entities/         ← SagaState
        ├── application/
        │   ├── ports/out/           ← SagaStateRepositoryPort
        │   └── service/             ← RegisterClientSagaOrchestrator
        └── infrastructure/
            ├── clients/             ← BankApiClient, AccountServiceClient (Feign)
            ├── controllers/         ← SagaController
            ├── adapters/            ← SagaStateRepositoryAdapter
            └── persistence/         ← SagaStateEntity, SagaStateJpaRepository
```

---

## Decisiones de diseño

### ¿Por qué un orquestador separado?

Antes de extraer el módulo, `bank_api` mezclaba tres responsabilidades:
- CRUD de su propio dominio (Bank)
- Lógica de orquestación cross-servicio (Saga)
- Llamadas HTTP a `account_service`

Al separarlo:
- `bank_api` solo conoce su dominio
- `account_service` solo conoce cuentas
- `saga-orchestrator` es el único que conoce "cómo registrar un cliente completo"

### Por qué HTTP y no eventos (Kafka/RabbitMQ)

El patrón actual es una **Saga Orquestada Síncrona**. Es adecuada para proyectos de demostración y contextos donde la latencia es baja y los servicios son confiables. Para producción con alta disponibilidad, la alternativa recomendada es una **Saga Coreografiada** basada en eventos, donde cada servicio publica eventos que el siguiente consume, eliminando el acoplamiento temporal.

### Parent POM

El `pom.xml` raíz centraliza:
- Versión de Java (17) y Spring Boot (3.5.7)
- Versiones de MapStruct, Spring Cloud y Springdoc
- Dependencias comunes a todos los módulos (JPA, H2, Lombok, Actuator, Validation, Test)
- Configuración del `maven-compiler-plugin` con los annotation processors de Lombok y MapStruct en el orden correcto (Lombok antes que MapStruct)
