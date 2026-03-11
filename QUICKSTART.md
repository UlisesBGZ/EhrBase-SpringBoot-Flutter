# ⚡ Quick Start - EHRBase Hospital System

Esta guía te permitirá tener el sistema funcionando en **15 minutos**.

---

## 🚀 Inicio Rápido (3 Pasos)

### 1️⃣ Iniciar Servicios Docker (2 min)

```powershell
# En la carpeta raíz del proyecto
docker-compose up -d

# Verificar que todo esté corriendo
docker-compose ps
```

Deberías ver 3 servicios activos:
- ✅ `ehrbase-auth-postgres` (Puerto 5433)
- ✅ `ehrbase-postgres` (Puerto 5432)
- ✅ `ehrbase-server` (Puerto 8080)

### 2️⃣ Iniciar Backend (3 min)

```powershell
cd backend
.\mvnw.cmd spring-boot:run
```

Espera el mensaje:
```
EHRBase Hospital System - STARTED
API Base URL: http://localhost:8081/api
```

### 3️⃣ Iniciar Frontend (2 min)

```powershell
cd frontend
flutter pub get
flutter run -d chrome
```

---

## 👤 Crear Primer Usuario

**Método 1: PowerShell**

```powershell
$body = @{
    username = "admin"
    email = "admin@hospital.com"
    password = "admin123"
    firstName = "Admin"
    lastName = "User"
} | ConvertTo-Json

Invoke-RestMethod -Uri "http://localhost:8081/api/auth/create-admin" `
    -Method POST `
    -ContentType "application/json" `
    -Body $body
```

**Método 2: Directamente en la App**

1. Abre la aplicación Flutter
2. *Nota: La función de registro aún no está implementada en UI*
3. Usa las credenciales creadas con PowerShell

---

## 🧪 Ejecutar Tests

### Backend

```powershell
cd backend
.\mvnw.cmd test
```

### Frontend

```powershell
cd frontend
flutter test
```

---

## 🔧 Comandos Útiles

### Docker

```powershell
# Iniciar servicios
docker-compose up -d

# Detener servicios
docker-compose down

# Ver logs
docker-compose logs -f

# Reiniciar servicios
docker-compose restart

# Limpiar todo (¡CUIDADO! Borra datos)
docker-compose down -v
```

### Backend

```powershell
# Compilar sin tests
.\mvnw.cmd clean install -DskipTests

# Ejecutar backend
.\mvnw.cmd spring-boot:run

# Solo tests
.\mvnw.cmd test

# Ver cobertura
.\mvnw.cmd jacoco:report
# Abrir: target/site/jacoco/index.html
```

### Frontend

```powershell
# Instalar dependencias
flutter pub get

# Web
flutter run -d chrome

# Android (requiere emulador o dispositivo)
flutter run -d android

# Tests
flutter test

# Cobertura
flutter test --coverage
```

---

## 📡 Endpoints Principales

### Base URL
```
http://localhost:8081/api
```

### Autenticación

```bash
# Login
POST /api/auth/login
{
  "username": "admin",
  "password": "Admin123!"
}

# Signup
POST /api/auth/signup
{
  "username": "newuser",
  "email": "user@hospital.com",
  "password": "User123!",
  "firstName": "New",
  "lastName": "User",
  "role": "USER"
}

# Validate Token
GET /api/auth/validate
Header: Authorization: Bearer <token>
```

### EHR

```bash
# Crear EHR
POST /api/ehr/create
Header: Authorization: Bearer <token>
{
  "subjectId": "550e8400-e29b-41d4-a716-446655440000",
  "subjectNamespace": "hospital"
}

# Obtener EHR
GET /api/ehr/{ehrId}
Header: Authorization: Bearer <token>
```

---

## 🐛 Troubleshooting Rápido

### ❌ Backend no inicia

**Problema**: Puerto 8081 ocupado
```powershell
netstat -ano | findstr :8081
taskkill /PID <PID> /F
```

**Problema**: No conecta a PostgreSQL
```powershell
docker-compose restart auth-postgres
```

### ❌ Frontend no conecta

1. Verifica backend: `http://localhost:8081/api/auth/health`
2. Para móvil, actualiza IP en `lib/config/api_config.dart`
3. Verifica CORS en backend

### ❌ Docker no funciona

```powershell
# Reiniciar Docker Desktop
# Luego:
docker-compose down
docker-compose up -d
```

### ❌ Tests fallan

```powershell
# Backend
cd backend
.\mvnw.cmd clean install

# Frontend
cd frontend
flutter clean
flutter pub get
```

---

## 📱 Configurar para Móvil

### 1. Obtener tu IP local

```powershell
ipconfig | findstr IPv4
# Ejemplo: 192.168.1.100
```

### 2. Actualizar Frontend

Editar `frontend/lib/config/api_config.dart`:

```dart
static String _localIp = '192.168.1.100';  // Tu IP aquí
```

### 3. Ejecutar en dispositivo

```powershell
flutter run -d <device_id>
```

---

## 🎯 Flujo de Trabajo Recomendado

### Para Desarrollo

1. **Terminal 1**: Docker
   ```powershell
   docker-compose up
   ```

2. **Terminal 2**: Backend
   ```powershell
   cd backend
   .\mvnw.cmd spring-boot:run
   ```

3. **Terminal 3**: Frontend
   ```powershell
   cd frontend
   flutter run -d chrome
   ```

### Para Tests

```powershell
# Backend
cd backend && .\mvnw.cmd test

# Frontend
cd frontend && flutter test
```

### Para Commits

```powershell
git add .
git commit -m "feat: descripción del cambio"
git push origin main
```

---

## 📚 Recursos

- [README Completo](README.md)
- [Guía de Desarrollo](docs/DEVELOPMENT.md)
- [Arquitectura](docs/ARCHITECTURE.md)
- [GitHub Repo](https://github.com/UlisesBGZ/EhrBase-SpringBoot-Flutter)

---

## 🆘 ¿Necesitas Ayuda?

1. Revisa [DEVELOPMENT.md](docs/DEVELOPMENT.md)
2. Consulta la [Arquitectura](docs/ARCHITECTURE.md)
3. Abre un [Issue en GitHub](https://github.com/UlisesBGZ/EhrBase-SpringBoot-Flutter/issues)

---

## ✅ Checklist de Verificación

- [ ] Docker Desktop está corriendo
- [ ] Los 3 servicios Docker están activos
- [ ] Backend responde en `http://localhost:8081/api/auth/health`
- [ ] EHRBase responde en `http://localhost:8080/ehrbase`
- [ ] Frontend carga correctamente
- [ ] Puedes hacer login con el usuario creado
- [ ] Los tests pasan (backend y frontend)

Si todos los puntos están ✅, ¡estás listo para desarrollar! 🎉

---

*¡Disfruta desarrollando con EHRBase Hospital System!*
