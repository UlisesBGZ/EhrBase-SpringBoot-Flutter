# 🏥 EHRBase Hospital System

Sistema hospitalario completo usando **EHRBase (openEHR)**, **Spring Boot** y **Flutter**.

[![Java](https://img.shields.io/badge/Java-21-orange)](https://www.oracle.com/java/)
[![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.5.9-brightgreen)](https://spring.io/projects/spring-boot)
[![Flutter](https://img.shields.io/badge/Flutter-3.27+-blue)](https://flutter.dev/)
[![EHRBase](https://img.shields.io/badge/EHRBase-2.5.0-purple)](https://ehrbase.org/)
[![PostgreSQL](https://img.shields.io/badge/PostgreSQL-16-blue)](https://www.postgresql.org/)

---

## 📋 Tabla de Contenidos

- [Características](#-características)
- [Arquitectura](#-arquitectura)
- [Requisitos Previos](#-requisitos-previos)
- [Instalación](#-instalación)
- [Configuración de Variables de Entorno](#-configuración-de-variables-de-entorno)
- [Uso](#-uso)
- [API Endpoints](#-api-endpoints)
- [Tests](#-tests)
- [Estructura del Proyecto](#-estructura-del-proyecto)
- [Tecnologías](#-tecnologías)
- [Contribución](#-contribución)
- [Licencia](#-licencia)

---

## ✨ Características

### Backend
- ✅ Autenticación JWT con Spring Security
- ✅ **Refresh Tokens** con renovación automática (15 min/7 días)
- ✅ **Rate Limiting** con Bucket4j (previene ataques)
- ✅ **Variables de Entorno** para proteger secretos y configuración
- ✅ CRUD completo de usuarios con roles (USER, DOCTOR, NURSE, ADMIN)
- ✅ Integración con EHRBase (openEHR)
- ✅ Gestión de EHRs y Compositions
- ✅ RESTful API documentada
- ✅ CORS configurado para Flutter
- ✅ Encriptación de contraseñas con BCrypt

### Frontend
- ✅ Interfaz moderna con Material Design 3
- ✅ Autenticación con manejo de tokens
- ✅ **HTTP Interceptor** con auto-refresh de tokens
- ✅ State management con Provider
- ✅ Soporte para Web, Android e iOS
- ✅ Configuración dinámica de API URLs

### Base de Datos
- ✅ PostgreSQL para autenticación de usuarios
- ✅ PostgreSQL para EHRBase (openEHR)
- ✅ Docker Compose para fácil despliegue

---

## 🏗️ Arquitectura

```
┌─────────────────┐
│  Flutter App    │  (Web/Mobile)
│  Port: 3000+    │
└────────┬────────┘
         │ HTTPS/HTTP
         ▼
┌─────────────────┐
│  Spring Boot    │  Backend API
│  Port: 8081     │  JWT Auth
└────────┬────────┘
         │
    ┌────┴────┐
    ▼         ▼
┌────────┐  ┌──────────┐
│ Auth   │  │ EHRBase  │
│ DB     │  │ Server   │
│ :5433  │  │ :8080    │
└────────┘  └────┬─────┘
                 │
            ┌────▼─────┐
            │ EHRBase  │
            │ DB       │
            │ :5432    │
            └──────────┘
```

---

## 📦 Requisitos Previos

Asegúrate de tener instalado:

- **Java 21+** ([Descargar](https://www.oracle.com/java/technologies/downloads/))
- **Maven 3.9+** (incluido con mvnw)
- **Flutter 3.27+** ([Instalar](https://docs.flutter.dev/get-started/install))
- **Docker Desktop** ([Descargar](https://www.docker.com/products/docker-desktop))
- **Git** ([Descargar](https://git-scm.com/downloads))

### Verificar instalación:

```powershell
java -version
# java version "21.0.10"

flutter --version
# Flutter 3.27.3

docker --version
# Docker version 24.0+

git --version
# git version 2.53+
```

---

## 🚀 Instalación y Ejecución

### **Clonar el repositorio**

```powershell
git clone https://github.com/UlisesBGZ/EhrBase-SpringBoot-Flutter.git
cd EhrBase-SpringBoot-Flutter
```

---

### **Levantar el sistema completo (3 pasos)**

#### **1️⃣ Docker (EHRBase + PostgreSQL)**

```powershell
# Desde la raíz del proyecto
cd C:\Users\Ulises\Desktop\EhrBaseProyect
docker-compose up -d

# Verificar que los contenedores estén corriendo
docker ps --format "table {{.Names}}\t{{.Status}}"

# Ver logs si hay problemas
docker logs ehrbase-server --tail 50
```

**Servicios levantados:**
- 🐘 PostgreSQL Auth: `localhost:5433`
- 🐘 PostgreSQL EHRBase: `localhost:5434`
- 🏥 EHRBase Server: `http://localhost:8080/ehrbase`

---

#### **2️⃣ Backend (Spring Boot)**

```powershell
# Abrir una nueva terminal
cd C:\Users\Ulises\Desktop\EhrBaseProyect\backend
.\mvnw.cmd spring-boot:run
```

**Espera a ver:** `EHRBase Hospital System - STARTED`

**Backend disponible en:** `http://localhost:8081/api`

**Credenciales de prueba:**
- Usuario: `admin`
- Contraseña: `admin123`

---

#### **3️⃣ Frontend (Flutter Web)**

```powershell
# Abrir otra terminal
cd C:\Users\Ulises\Desktop\EhrBaseProyect\frontend
flutter run -d chrome
```

**La aplicación se abrirá automáticamente en Chrome**

---

### **Verificación rápida**

#### Probar Backend:
```powershell
# Login
$body = @{username='admin'; password='admin123'} | ConvertTo-Json
Invoke-RestMethod -Uri 'http://localhost:8081/api/auth/login' -Method Post -Body $body -ContentType 'application/json'

# BMI Calculate
$token = "TU_TOKEN_AQUI"
Invoke-RestMethod -Uri 'http://localhost:8081/api/composition/bmi/calculate?weight=70&height=175' -Method Post -Headers @{Authorization="Bearer $token"}
```

#### Verificar Docker:
```powershell
docker ps
```

Deberías ver 3 contenedores corriendo:
- `ehrbase-postgres` - Healthy
- `ehrbase-auth-postgres` - Healthy  
- `ehrbase-server` - Up (puede estar "unhealthy" temporalmente)

---

### **Detener servicios**

#### Detener Backend (Spring Boot):
```powershell
# En la terminal del backend, presiona: Ctrl + C
```

#### Detener Frontend (Flutter):
```powershell
# En la terminal de Flutter, presiona: Ctrl + C
```

#### Detener Docker:
```powershell
cd C:\Users\Ulises\Desktop\EhrBaseProyect
docker-compose down

# O para detener Y eliminar volúmenes (⚠️ borrar datos)
docker-compose down -v
```

---

### **🔧 Solución de problemas**

#### **Backend no inicia - Puerto 8081 ocupado**
```powershell
# Ver qué proceso está usando el puerto
Get-NetTCPConnection -LocalPort 8081 | Select-Object OwningProcess

# Detener el proceso
Stop-Process -Id PROCESS_ID -Force
```

#### **Docker containers "unhealthy"**
```powershell
# Ver logs de EHRBase
docker logs ehrbase-server --tail 100

# Reiniciar contenedores
docker-compose restart

# Si persiste, eliminar y volver a crear
docker-compose down
docker-compose up -d
```

#### **Frontend no conecta al backend**
1. Verificar que el backend esté corriendo: `http://localhost:8081/api`
2. Revisar consola del navegador (F12) para errores CORS
3. Verificar archivo: `frontend/lib/config/api_config.dart`

#### **Error: "Connection refused" en Backend**
```powershell
# Verificar que Docker esté corriendo
docker ps

# Esperar a que las bases de datos estén listas
Start-Sleep -Seconds 10

# Reintentar el backend
cd backend
.\mvnw.cmd spring-boot:run
```

#### **Templates no aparecen en EHRBase**
```powershell
# Verificar templates cargados
$auth = [Convert]::ToBase64String([Text.Encoding]::ASCII.GetBytes("ehrbase-user:ehrbase-password"))
$headers = @{'Authorization'="Basic $auth"}
Invoke-RestMethod -Uri 'http://localhost:8080/ehrbase/rest/openehr/v1/definition/template/adl1.4' -Headers $headers
```

---

## 🔐 Configuración de Variables de Entorno

El backend utiliza variables de entorno para **proteger secretos y credenciales** sin exponerlos en Git.

### **Configuración Inicial**

#### **1️⃣ Copiar archivo de ejemplo**

```powershell
# Desde la raíz del proyecto
Copy-Item backend\.env.example backend\.env
```

#### **2️⃣ Generar JWT Secret seguro**

**PowerShell:**
```powershell
$bytes = New-Object byte[] 64
[Security.Cryptography.RandomNumberGenerator]::Create().GetBytes($bytes)
$secret = [Convert]::ToBase64String($bytes)
Write-Host "JWT_SECRET=$secret"
```

**OpenSSL (Git Bash):**
```bash
openssl rand -base64 64
```

#### **3️⃣ Editar archivo `.env`**

Abre `backend/.env` y actualiza los valores:

```bash
# ===== JWT Configuration =====
JWT_SECRET=TU_NUEVO_SECRET_AQUI  # ⚠️ Usar el generado arriba
JWT_ACCESS_TOKEN_EXPIRATION=900000  # 15 minutos
JWT_REFRESH_TOKEN_EXPIRATION=604800000  # 7 días

# ===== Database Configuration =====
DB_URL=jdbc:postgresql://localhost:5433/hospital_auth
DB_USERNAME=hospital_user
DB_PASSWORD=MiPasswordSeguro123!  # ⚠️ Cambiar en producción

# ===== EHRBase Configuration =====
EHRBASE_URL=http://localhost:8080/ehrbase
EHRBASE_USERNAME=ehrbase-user
EHRBASE_PASSWORD=MiPasswordEHRBase456!  # ⚠️ Cambiar en producción

# ===== CORS Configuration =====
CORS_ALLOWED_ORIGINS=http://localhost:3000,http://localhost:8081
```

### **Variables Importantes**

| Variable | Descripción | Ejemplo | Producción |
|----------|-------------|---------|------------|
| `JWT_SECRET` | Clave secreta para firmar tokens | Base64 64 bytes | ⚠️ **OBLIGATORIO cambiar** |
| `JWT_ACCESS_TOKEN_EXPIRATION` | Duración token acceso (ms) | `900000` (15 min) | Ajustar según necesidades |
| `JWT_REFRESH_TOKEN_EXPIRATION` | Duración token refresh (ms) | `604800000` (7 días) | Ajustar según necesidades |
| `DB_PASSWORD` | Password de PostgreSQL Auth | `hospital_pass` | ⚠️ **OBLIGATORIO cambiar** |
| `EHRBASE_PASSWORD` | Password de EHRBase | `ehrbase-password` | ⚠️ **OBLIGATORIO cambiar** |
| `CORS_ALLOWED_ORIGINS` | Dominios permitidos | `http://localhost:*` | ⚠️ Restringir a dominio real |
| `SPRING_PROFILES_ACTIVE` | Perfil de Spring | `dev` | Cambiar a `prod` |

### **Archivos y Seguridad**

| Archivo | Descripción | En Git |
|---------|-------------|--------|
| `.env.example` | Template con valores por defecto | ✅ Sí |
| `.env` | Configuración local (con secretos reales) | ❌ **NO** (`.gitignore`) |
| `.env.prod` | Configuración de producción | ❌ **NO** |
| `application.yaml` | Configuración base con `${VAR:default}` | ✅ Sí |

### **Docker y Variables de Entorno**

Para usar con Docker, puedes:

**Opción A: Usar `.env` en docker-compose**
```yaml
# docker-compose.yml
services:
  backend:
    env_file:
      - backend/.env
```

**Opción B: Variables inline**
```yaml
services:
  backend:
    environment:
      - JWT_SECRET=${JWT_SECRET}
      - DB_PASSWORD=${DB_PASSWORD}
```

### **Verificar Configuración**

```powershell
# Iniciar backend
cd backend
.\mvnw.cmd spring-boot:run

# Verificar logs - debe decir "Started Application in X seconds"

# Probar login
$body = @{username='admin'; password='admin123'} | ConvertTo-Json
Invoke-RestMethod -Uri 'http://localhost:8081/api/auth/login' -Method Post -Body $body -ContentType 'application/json'
```

Si recibes un token JWT, ¡las variables están funcionando correctamente! ✅

### **⚠️ Mejores Prácticas de Seguridad**

1. **NUNCA** hacer commit de archivos `.env` con secretos reales
2. **Rotar secretos** periódicamente (JWT, passwords)
3. En **producción**, usar gestores de secretos:
   - AWS Secrets Manager
   - Azure Key Vault
   - HashiCorp Vault
   - Kubernetes Secrets
4. **Diferentes `.env`** por ambiente:
   - `.env.dev` - Desarrollo
   - `.env.staging` - Pruebas
   - `.env.prod` - Producción
5. **Auditar** cambios en configuración
6. **Restringir CORS** a dominios específicos en producción

---

## 🎯 Uso

### 1. Crear usuario administrador

**Opción A: Usando PowerShell**

```powershell
$body = @{
    username = "admin"
    email = "admin@hospital.com"
    password = "Admin123!"
    firstName = "Admin"
    lastName = "User"
} | ConvertTo-Json

Invoke-RestMethod -Uri "http://localhost:8081/api/auth/create-admin" `
    -Method POST `
    -ContentType "application/json" `
    -Body $body
```

**Opción B: Usando cURL**

```bash
curl -X POST http://localhost:8081/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"username":"admin","email":"admin@hospital.com","password":"Admin123!","firstName":"Admin","lastName":"User"}'
```

### 2. Iniciar sesión en la aplicación

1. Abrir la aplicación Flutter
2. Usar las credenciales creadas
3. Explorar el dashboard

### 3. Crear un EHR

```powershell
$token = "YOUR_JWT_TOKEN"
$body = @{
    subjectId = "550e8400-e29b-41d4-a716-446655440000"
    subjectNamespace = "hospital"
} | ConvertTo-Json

Invoke-RestMethod -Uri "http://localhost:8081/api/ehr/create" `
    -Method POST `
    -Headers @{ Authorization = "Bearer $token" } `
    -ContentType "application/json" `
    -Body $body
```

### 4. Usar el Template BMI

**Calcular BMI (sin guardar):**
```powershell
$token = "YOUR_JWT_TOKEN"
Invoke-RestMethod -Uri "http://localhost:8081/api/composition/bmi/calculate?weight=70&height=175" `
    -Method POST `
    -Headers @{ Authorization = "Bearer $token" }
```

**Respuesta:**
```json
{
  "weight": 70.0,
  "height": 175.0,
  "bmi": 22.86,
  "interpretation": "Peso normal",
  "status": "success",
  "message": "BMI calculated successfully"
}
```

**Crear composición BMI en EHRBase:**
```powershell
$token = "YOUR_JWT_TOKEN"
$body = @{
    ehrId = "YOUR_EHR_ID"
    weight = 70.0
    height = 175.0
} | ConvertTo-Json

Invoke-RestMethod -Uri "http://localhost:8081/api/composition/bmi" `
    -Method POST `
    -Headers @{ Authorization = "Bearer $token" } `
    -ContentType "application/json" `
    -Body $body
```

---

## 📡 API Endpoints

### Autenticación

| Método | Endpoint | Descripción | Auth |
|--------|----------|-------------|------|
| POST | `/auth/login` | Iniciar sesión | No |
| POST | `/auth/signup` | Registrar usuario | No |
| GET | `/auth/validate` | Validar token | Sí |
| **POST** | **`/auth/refresh`** | **Renovar access token** | **No** |
| **POST** | **`/auth/logout`** | **Revocar refresh token** | **No** |
| POST | `/auth/create-admin` | Crear admin | No |

#### Sistema de Refresh Token ✨

El sistema ahora implementa **refresh tokens** de forma automática:

**Duración de Tokens:**
- 🕐 **Access Token**: 15 minutos
- 🔄 **Refresh Token**: 7 días

**Flujo Automático:**
1. El usuario inicia sesión y recibe ambos tokens
2. El **HTTP Interceptor** detecta cuando el access token expira (error 401)
3. Automáticamente renueva el access token usando el refresh token
4. Re-intenta el request original con el nuevo token
5. Si el refresh token también expiró, redirige al login

**Ejemplo de Login Response:**
```json
{
  "token": "eyJhbGci...",        // Access token (15 min)
  "refreshToken": "uuid-token...", // Refresh token (7 días)
  "user": { ... },
  "message": "Authentication successful"
}
```

**Refresh Token Request:**
```json
POST /api/auth/refresh
{
  "refreshToken": "fa9f2ac9-50f5-48ef-a108-f4c25bb1b74d"
}
```

**Refresh Token Response:**
```json
{
  "token": "eyJhbGci...",        // Nuevo access token
  "refreshToken": "uuid-token...", // Mismo refresh token
  "message": "Token refreshed successfully"
}
```

#### Rate Limiting 🛡️

El sistema implementa **rate limiting** usando **Bucket4j** (algoritmo Token Bucket) para prevenir abuso y ataques de fuerza bruta:

**Límites por Endpoint:**

| Endpoint | Límite | Ventana | Propósito |
|----------|--------|---------|-----------|
| `/auth/login` | **5 requests** | 1 minuto | Prevenir fuerza bruta |
| `/auth/refresh` | **20 requests** | 1 minuto | Uso moderado |
| **General** | **100 requests** | 1 minuto | Uso normal de API |

**Headers en Responses:**
- `X-Rate-Limit-Remaining`: Tokens restantes
- `X-Rate-Limit-Retry-After-Seconds`: Tiempo de espera (solo en 429)

**Respuesta cuando se excede el límite:**
```json
HTTP 429 Too Many Requests
X-Rate-Limit-Retry-After-Seconds: 22

{
  "error": "Too Many Requests",
  "message": "Rate limit exceeded. Please try again in 22 seconds.",
  "status": 429
}
```

**Características:**
- ✅ Límites por IP address
- ✅ Límites diferentes por endpoint
- ✅ Cache en memoria con Caffeine (10k IPs)
- ✅ Logs de intentos bloqueados
- ✅ Expulsión automática después de inactividad (10 min)

### Usuarios (Admin only)

| Método | Endpoint | Descripción | Rol |
|--------|----------|-------------|-----|
| GET | `/users` | Listar usuarios | ADMIN |
| GET | `/users/{id}` | Obtener usuario | ADMIN |
| PUT | `/users/{id}` | Actualizar usuario | ADMIN |
| DELETE | `/users/{id}` | Eliminar usuario | ADMIN |
| PATCH | `/users/{id}/toggle-status` | Activar/Desactivar | ADMIN |

### EHR

| Método | Endpoint | Descripción | Rol |
|--------|----------|-------------|-----|
| POST | `/ehr/create` | Crear EHR | DOCTOR, NURSE, ADMIN |
| GET | `/ehr/{ehrId}` | Obtener EHR | Autenticado |
| GET | `/ehr/subject/{subjectId}` | EHR por paciente | Autenticado |
| POST | `/ehr/composition` | Guardar composition | DOCTOR, NURSE, ADMIN |
| GET | `/ehr/{ehrId}/composition/{id}` | Obtener composition | Autenticado |

### BMI (Body Mass Index)

| Método | Endpoint | Descripción | Auth |
|--------|----------|-------------|------|
| POST | `/composition/bmi/calculate` | Calcular BMI sin guardar | Sí |
| POST | `/composition/bmi` | Crear composición BMI | Sí |

**Parámetros para `/calculate`:**
- `weight` (Double): Peso en kilogramos
- `height` (Double): Altura en centímetros

**Body para `/composition/bmi`:**
```json
{
  "ehrId": "uuid-del-ehr",
  "weight": 70.0,
  "height": 175.0
}
```

### Ejemplos de Requests

**Login:**
```json
POST /api/auth/login
{
  "username": "admin",
  "password": "Admin123!"
}
```

**Crear EHR:**
```json
POST /api/ehr/create
Headers: { "Authorization": "Bearer <token>" }
{
  "subjectId": "550e8400-e29b-41d4-a716-446655440000",
  "subjectNamespace": "hospital"
}
```

---

## 🧪 Tests

### Backend Tests

```powershell
cd backend

# Ejecutar todos los tests
.\mvnw.cmd test

# Ejecutar tests específicos
.\mvnw.cmd test -Dtest=AuthControllerTest

# Ver reporte de cobertura
.\mvnw.cmd jacoco:report
# Abrir: target/site/jacoco/index.html
```

### Frontend Tests

```powershell
cd frontend

# Ejecutar todos los tests
flutter test

# Ejecutar tests específicos
flutter test test/services/auth_service_test.dart

# Ver cobertura
flutter test --coverage
```

### Test Coverage Goal

- **Backend**: Mínimo 70% de cobertura
- **Frontend**: Mínimo 70% de cobertura

---

## 📁 Estructura del Proyecto

```
ehrbase-hospital-system/
├── backend/                      # Spring Boot Backend
│   ├── src/main/java/com/hospital/ehrbase/
│   │   ├── Application.java
│   │   ├── config/              # Configuraciones
│   │   ├── auth/                # Autenticación
│   │   │   ├── controller/
│   │   │   ├── model/
│   │   │   ├── repository/
│   │   │   ├── service/
│   │   │   ├── security/
│   │   │   └── dto/
│   │   └── ehr/                 # EHRBase Integration
│   │       ├── controller/
│   │       ├── service/
│   │       └── dto/
│   ├── src/main/resources/
│   │   └── application.yaml
│   └── src/test/java/           # Tests
│
├── frontend/                     # Flutter Frontend
│   ├── lib/
│   │   ├── main.dart
│   │   ├── config/              # API Config
│   │   ├── models/              # Modelos de datos
│   │   ├── services/            # HTTP Services
│   │   ├── providers/           # State Management
│   │   ├── screens/             # Pantallas
│   │   └── widgets/             # Widgets
│   ├── test/                    # Tests
│   └── pubspec.yaml
│
├── docker-compose.yml           # Docker Services
├── docker-manager.ps1           # Script gestión Docker
├── .gitignore
└── README.md
```

---

## 🛠️ Tecnologías

### Backend
- **Spring Boot 3.5.9** - Framework principal
- **Spring Security** - Autenticación y autorización
- **JWT (jjwt 0.12.6)** - JSON Web Tokens
- **Spring Data JPA** - ORM
- **PostgreSQL 16** - Base de datos
- **EHRBase SDK 2.15.0** - OpenEHR integration
- **Lombok** - Reducción de código boilerplate
- **JUnit 5 + Mockito** - Testing

### Frontend
- **Flutter 3.27.3** - Framework UI
- **Dart 3.6+** - Lenguaje
- **Provider** - State management
- **HTTP** - Cliente REST
- **SharedPreferences** - Almacenamiento local
- **Material Design 3** - UI/UX

### DevOps
- **Docker Compose** - Orquestación de contenedores
- **Maven Wrapper** - Build tool
- **Git** - Control de versiones
- **GitHub** - Repositorio remoto

---

## 🤝 Contribución

Las contribuciones son bienvenidas. Por favor:

1. Fork el proyecto
2. Crea una rama para tu feature (`git checkout -b feature/AmazingFeature`)
3. Commit tus cambios (`git commit -m 'feat: Add AmazingFeature'`)
4. Push a la rama (`git push origin feature/AmazingFeature`)
5. Abre un Pull Request

### Convenciones de Commits

- `feat:` Nueva funcionalidad
- `fix:` Corrección de bugs
- `docs:` Cambios en documentación
- `test:` Agregar o modificar tests
- `refactor:` Refactorización de código

---

## 📄 Licencia

Este proyecto está bajo la Licencia MIT - ver el archivo [LICENSE](LICENSE) para más detalles.

---

## 👨‍💻 Autor

**Ulises BGZ**
- GitHub: [@UlisesBGZ](https://github.com/UlisesBGZ)
- Proyecto de Residencia Profesional
- Stack: Flutter + Spring Boot + EHRBase

---

## 🙏 Agradecimientos

- [EHRBase](https://ehrbase.org/) - Por el excelente servidor openEHR
- [Spring Boot](https://spring.io/projects/spring-boot) - Por el framework
- [Flutter](https://flutter.dev/) - Por el framework móvil/web
- Comunidad de openEHR

---

## � Credenciales del Sistema

### Backend (Aplicación)
- **Usuario:** `admin`
- **Contraseña:** `admin123`
- **Rol:** USER
- **URL:** `http://localhost:8081/api`

### EHRBase (Servidor openEHR)
- **Usuario:** `ehrbase-user`
- **Contraseña:** `ehrbase-password`
- **URL:** `http://localhost:8080/ehrbase/rest/openehr/v1/`

### Bases de Datos PostgreSQL

**PostgreSQL Auth (puerto 5433):**
- Usuario: `hospital_user`
- Password: `hospital_pass`
- Database: `hospital_auth`

**PostgreSQL EHRBase (puerto 5434):**
- Usuario: `ehrbase`
- Password: `ehrbase`
- Database: `ehrbase`

---

## 📊 Estado del Proyecto

### ✅ Completado
- Sistema de autenticación JWT
- Gestión de usuarios con roles
- Integración con EHRBase
- CRUD de EHRs
- **Template BMI (Body Mass Index)**:
  - Backend Service completo
  - Controller con endpoints REST
  - Pantalla Flutter funcional
  - Cálculo y almacenamiento de BMI

### 🚧 En desarrollo
- Templates adicionales:
  - Signos Vitales (Vital Signs)
  - Medicamentos (Medications)
  - Lista de Problemas (Problem List)
  - Alergias (Adverse Reactions)
  - Inmunizaciones (Immunizations)

### 📱 Pantallas Flutter implementadas
1. **Login** - Autenticación de usuarios
2. **Signup** - Registro de nuevos usuarios
3. **Home** - Dashboard principal
4. **EHR List** - Lista de expedientes electrónicos
5. **EHR Create** - Crear nuevo EHR
6. **BMI Screen** - Registro de índice de masa corporal

---

## �📞 Soporte

Si encuentras algún problema o tienes preguntas:

1. Revisa la documentación en [docs/](docs/)
2. Abre un [Issue](https://github.com/UlisesBGZ/EhrBase-SpringBoot-Flutter/issues)
3. Contacta al autor

---

**⭐ Si este proyecto te fue útil, considera darle una estrella en GitHub!**

---

*Última actualización: 3 de Marzo, 2026*
