# 🏗️ Arquitectura del Sistema - EHRBase Hospital

Documentación técnica completa de la arquitectura del sistema.

---

## 📐 Vista General

### Diagrama de Arquitectura

```
┌────────────────────────────────────────────────────────┐
│                     Cliente                             │
│  ┌──────────────┐  ┌──────────────┐  ┌──────────────┐ │
│  │   Web App    │  │  Android App │  │   iOS App    │ │
│  │  (Flutter)   │  │  (Flutter)   │  │  (Flutter)   │ │
│  └──────┬───────┘  └──────┬───────┘  └──────┬───────┘ │
└─────────┼──────────────────┼──────────────────┼────────┘
          │                  │                  │
          └──────────────────┴──────────────────┘
                             │
                    HTTP/HTTPS (REST API)
                             │
          ┌──────────────────▼──────────────────┐
          │      API Gateway / Backend          │
          │       Spring Boot 3.5.9             │
          │         Port: 8081                  │
          │  ┌────────────────────────────┐    │
          │  │   Security Layer (JWT)     │    │
          │  └────────────────────────────┘    │
          │  ┌────────────────────────────┐    │
          │  │   Controllers              │    │
          │  │  • AuthController          │    │
          │  │  • UserController          │    │
          │  │  • EhrController           │    │
          │  └────────────────────────────┘    │
          │  ┌────────────────────────────┐    │
          │  │   Services                 │    │
          │  │  • AuthService             │    │
          │  │  • UserService             │    │
          │  │  • EhrService              │    │
          │  └────────────────────────────┘    │
          └──────────┬──────────────┬──────────┘
                     │              │
         ┌───────────▼───────┐     │
         │  Auth Database    │     │
         │  PostgreSQL 16    │     │
         │  Port: 5433       │     │
         │  • users table    │     │
         └───────────────────┘     │
                                   │
                      ┌────────────▼────────────┐
                      │    EHRBase Server       │
                      │    Port: 8080           │
                      │  • EHR Management       │
                      │  • Composition Storage  │
                      │  • openEHR API          │
                      └────────────┬────────────┘
                                   │
                         ┌─────────▼─────────┐
                         │  EHRBase Database │
                         │  PostgreSQL 16    │
                         │  Port: 5432       │
                         │  • ehr schema     │
                         └───────────────────┘
```

---

## 🔐 Flujo de Autenticación

### 1. Login

```
Usuario                  Frontend                Backend              Database
  │                         │                       │                    │
  │──1. Ingresa credenciales──>│                    │                    │
  │                         │──2. POST /auth/login───>│                  │
  │                         │                       │──3. Query user──>│
  │                         │                       │<──4. User data───│
  │                         │                       │──5. Validate pwd──│
  │                         │                       │──6. Generate JWT──│
  │                         │<──7. Token + UserData│                    │
  │<──8. Navigate to Home───│                       │                    │
  │                         │──9. Save token localStorage                │
```

### 2. Request Autenticado

```
Usuario                  Frontend                Backend              
  │                         │                       │
  │──1. Action (view EHR)──>│                       │
  │                         │──2. GET /ehr/{id}────>│
  │                         │   Header: Auth Bearer │
  │                         │                       │──3. Validate JWT
  │                         │                       │──4. Extract user
  │                         │                       │──5. Check permissions
  │                         │                       │──6. Process request
  │                         │<──7. Response data────│
  │<──8. Display data───────│                       │
```

---

## 🔒 Capa de Seguridad

### Spring Security Configuration

```java
SecurityFilterChain:
1. JwtAuthenticationFilter (custom)
   ├─> Extract JWT from header
   ├─> Validate token
   ├─> Extract username & role
   └─> Set authentication context

2. Spring Security Filters
   ├─> Check authorization
   ├─> Verify user roles
   └─> Allow/Deny access
```

### Roles y Permisos

| Endpoint | USER | DOCTOR | NURSE | ADMIN |
|----------|------|--------|-------|-------|
| `/auth/**` | ✅ | ✅ | ✅ | ✅ |
| `/ehr/create` | ❌ | ✅ | ✅ | ✅ |
| `/ehr/{id}` | ✅ | ✅ | ✅ | ✅ |
| `/ehr/composition` | ❌ | ✅ | ✅ | ✅ |
| `/users/**` | ❌ | ❌ | ❌ | ✅ |

---

## 🗄️ Modelo de Datos

### Auth Database (hospital_auth)

```sql
CREATE TABLE users (
    id BIGSERIAL PRIMARY KEY,
    username VARCHAR(50) UNIQUE NOT NULL,
    email VARCHAR(100) UNIQUE NOT NULL,
    password VARCHAR(255) NOT NULL,  -- BCrypt hashed
    first_name VARCHAR(50) NOT NULL,
    last_name VARCHAR(50) NOT NULL,
    role VARCHAR(20) NOT NULL,       -- USER, DOCTOR, NURSE, ADMIN
    enabled BOOLEAN DEFAULT TRUE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);
```

### EHRBase Database (ehrbase)

Gestionada por EHRBase server, contiene:
- EHR records
- Compositions
- Templates
- Contributions
- Versioned objects

---

## 🔄 Flujo de Datos - Crear EHR

```
Frontend                 Backend                EHRBase
   │                        │                       │
   │──1. Create EHR req────>│                       │
   │   {subjectId, ...}     │                       │
   │                        │──2. Validate auth────>│
   │                        │                       │
   │                        │──3. Create EhrStatus──>│
   │                        │                       │
   │                        │<──4. EHR ID───────────│
   │                        │                       │
   │<──5. EhrDTO response───│                       │
   │   {ehrId, subjectId}   │                       │
```

---

## 🎨 Frontend Architecture

### Estado con Provider

```dart
main.dart
  ├─> MultiProvider
      ├─> AuthProvider
      │   ├─ currentUser: User?
      │   ├─ token: String?
      │   ├─ isAuthenticated: bool
      │   └─ methods: login(), logout(), signup()
      │
      └─> (Futuros providers)
          └─ EhrProvider
```

### Navegación

```
LoginScreen (not authenticated)
     │
     │ (login success)
     ▼
HomeScreen (authenticated)
     ├─> EhrListScreen
     ├─> CompositionScreen
     └─> UsersScreen (admin only)
```

---

## 🔌 Integración EHRBase

### OpenEHR SDK Client

```java
OpenEhrClient
  ├─> EhrEndpoint
  │   ├─ createEhr()
  │   ├─ getEhrStatus()
  │   └─ findEhrBySubject()
  │
  ├─> CompositionEndpoint
  │   ├─ saveComposition()
  │   └─ findCompositions()
  │
  └─> TemplateEndpoint
      ├─ uploadTemplate()
      └─ listTemplates()
```

### Flujo de Composition

```
1. Upload Template (.opt file) -> EHRBase
2. Generate Java classes from template (SDK)
3. Create composition instance
4. Populate with data
5. Save via CompositionEndpoint
```

---

## 📦 Despliegue

### Desarrollo Local

```
Docker Compose:
├─ auth-postgres (5433)
├─ ehrbase-postgres (5432)
└─ ehrbase-server (8080)

Local:
├─ Spring Boot (8081)
└─ Flutter (3000+)
```

### Producción (Recomendado)

```
Load Balancer
     │
     ├─> Backend Instances (Spring Boot)
     │   ├─ Instance 1
     │   ├─ Instance 2
     │   └─ Instance N
     │
     ├─> Static Files (Flutter build)
     │
     ├─> PostgreSQL Cluster (Auth)
     │   ├─ Primary
     │   └─ Replicas
     │
     └─> EHRBase + PostgreSQL
```

---

## 🔍 Monitoreo y Logs

### Spring Boot Actuator

Endpoints disponibles:
- `/api/actuator/health` - Estado del servicio
- `/api/actuator/info` - Información del sistema
- `/api/actuator/metrics` - Métricas

### Logging

```yaml
logging:
  level:
    root: INFO
    com.hospital.ehrbase: DEBUG
  pattern:
    console: "%d{yyyy-MM-dd HH:mm:ss} - %msg%n"
```

---

## 🚀 Performance

### Backend

- **Connection Pool**: HikariCP (default)
  - maximum-pool-size: 10
  - minimum-idle: 5
  
- **Cache**: Sin implementar (considerar Redis)

- **Async**: Sin implementar (considerar @Async)

### Frontend

- **State Management**: Provider (ligero)
- **HTTP Client**: package `http`
- **Lazy Loading**: Implementar cuando sea necesario

---

## 🔐 Seguridad

### Capas de Seguridad

1. **Transport Layer**
   - HTTPS en producción
   - TLS 1.2+

2. **Authentication Layer**
   - JWT tokens
   - BCrypt password hashing
   - Token expiration (24h)

3. **Authorization Layer**
   - Role-based access control (RBAC)
   - Spring Security

4. **Data Layer**
   - Prepared statements (SQL injection protection)
   - Input validation
   - Output encoding

### Vulnerabilidades Mitigadas

- ✅ SQL Injection (JPA + Prepared Statements)
- ✅ XSS (Input validation)
- ✅ CSRF (Stateless JWT)
- ✅ Broken Authentication (JWT + BCrypt)
- ✅ Sensitive Data Exposure (Encrypted passwords)

---

## 📈 Escalabilidad

### Horizontal Scaling

Backend:
- **Stateless** (JWT tokens)
- Load balancer con múltiples instancias
- Shared database (considerar sharding)

EHRBase:
- Cluster de EHRBase servers
- PostgreSQL replication

### Vertical Scaling

- Aumentar recursos de contenedores Docker
- Ajustar connection pools
- Optimizar queries

---

## 🔄 Mejoras Futuras

### Backend
- [ ] Implementar refresh tokens
- [ ] Cache con Redis
- [ ] Rate limiting
- [ ] API documentation con Swagger/OpenAPI
- [ ] Async operations
- [ ] Event-driven architecture (Kafka)

### Frontend
- [ ] Offline mode
- [ ] Progressive Web App (PWA)
- [ ] Push notifications
- [ ] Biometric authentication
- [ ] Advanced EHR search

### Infrastructure
- [ ] Kubernetes deployment
- [ ] CI/CD pipeline
- [ ] Monitoring dashboard (Grafana)
- [ ] Log aggregation (ELK Stack)

---

## 📚 Referencias

- [Spring Boot Architecture](https://spring.io/guides/gs/spring-boot/)
- [Flutter Architecture](https://docs.flutter.dev/development/data-and-backend/state-mgmt)
- [OpenEHR Specs](https://specifications.openehr.org/)
- [EHRBase Documentation](https://ehrbase.readthedocs.io/)
- [Clean Architecture](https://blog.cleancoder.com/uncle-bob/2012/08/13/the-clean-architecture.html)

---

*Documento técnico actualizado: 26 de febrero, 2026*
