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
- ✅ CRUD completo de usuarios con roles (USER, DOCTOR, NURSE, ADMIN)
- ✅ Integración con EHRBase (openEHR)
- ✅ Gestión de EHRs y Compositions
- ✅ RESTful API documentada
- ✅ CORS configurado para Flutter
- ✅ Encriptación de contraseñas con BCrypt

### Frontend
- ✅ Interfaz moderna con Material Design 3
- ✅ Autenticación con manejo de tokens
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

## 🚀 Instalación

### 1. Clonar el repositorio

```powershell
git clone https://github.com/UlisesBGZ/EhrBase-SpringBoot-Flutter.git
cd EhrBase-SpringBoot-Flutter
```

### 2. Iniciar servicios Docker

```powershell
# Iniciar PostgreSQL y EHRBase
docker-compose up -d

# Verificar que los servicios estén corriendo
docker-compose ps
```

O usar el script de gestión:

```powershell
.\docker-manager.ps1 -Action start
```

### 3. Configurar el backend

```powershell
cd backend

# El proyecto usa Maven Wrapper, no necesitas instalar Maven
# Compilar el proyecto
.\mvnw.cmd clean install -DskipTests

# Ejecutar el backend
.\mvnw.cmd spring-boot:run
```

El backend estará disponible en: `http://localhost:8081/api`

### 4. Configurar el frontend

```powershell
cd frontend

# Instalar dependencias
flutter pub get

# Ejecutar en web
flutter run -d chrome

# O ejecutar en Android/iOS
flutter run
```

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

---

## 📡 API Endpoints

### Autenticación

| Método | Endpoint | Descripción | Auth |
|--------|----------|-------------|------|
| POST | `/auth/login` | Iniciar sesión | No |
| POST | `/auth/signup` | Registrar usuario | No |
| GET | `/auth/validate` | Validar token | Sí |
| POST | `/auth/create-admin` | Crear admin | No |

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

## 📞 Soporte

Si encuentras algún problema o tienes preguntas:

1. Revisa la documentación en [docs/](docs/)
2. Abre un [Issue](https://github.com/UlisesBGZ/EhrBase-SpringBoot-Flutter/issues)
3. Contacta al autor

---

**⭐ Si este proyecto te fue útil, considera darle una estrella en GitHub!**

---

*Última actualización: 26 de Febrero, 2026*
