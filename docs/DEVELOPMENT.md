# 🔧 Guía de Desarrollo - EHRBase Hospital System

Esta guía te ayudará a configurar tu entorno de desarrollo y entender el flujo de trabajo.

---

## 📋 Índice

- [Configuración Inicial](#configuración-inicial)
- [Desarrollo Backend](#desarrollo-backend)
- [Desarrollo Frontend](#desarrollo-frontend)
- [Base de Datos](#base-de-datos)
- [Debugging](#debugging)
- [Buenas Prácticas](#buenas-prácticas)
- [Troubleshooting](#troubleshooting)

---

## ⚙️ Configuración Inicial

### 1. Clonar e Instalar

```powershell
# Clonar repositorio
git clone https://github.com/UlisesBGZ/EhrBase-SpringBoot-Flutter.git
cd EhrBase-SpringBoot-Flutter

# Iniciar servicios Docker
docker-compose up -d

# Verificar servicios
docker ps
```

###2. Variables de Entorno

#### Backend (`backend/src/main/resources/application.yaml`)

```yaml
spring:
  datasource:
    url: jdbc:postgresql://localhost:5433/hospital_auth
    username: hospital_user
    password: hospital_pass

ehrbase:
  url: http://localhost:8080/ehrbase
  auth:
    username: ehrbase-user
    password: ehrbase-password

jwt:
  secret: YOUR_SECRET_KEY_HERE
  expiration: 86400000  # 24 hours
```

#### Frontend (`frontend/lib/config/api_config.dart`)

```dart
static String _localIp = '192.168.1.100';  // Tu IP local
```

---

## 🔨 Desarrollo Backend

### Estructura MVC

```
backend/
├── config/           # Configuraciones (Security, CORS, EHRBase)
├── auth/             # Módulo de autenticación
│   ├── controller/   # REST Controllers
│   ├── model/        # Entidades JPA
│   ├── repository/   # Repositorios
│   ├── service/      # Lógica de negocio
│   ├── security/     # JWT, Filters
│   └── dto/          # Data Transfer Objects
└── ehr/              # Módulo EHRBase
    ├── controller/   # REST Controllers
    ├── service/      # Lógica EHRBase
    └── dto/          # DTOs
```

### Comandos Útiles

```powershell
# Compilar sin tests
.\mvnw.cmd clean install -DskipTests

# Ejecutar backend
.\mvnw.cmd spring-boot:run

# Ejecutar con perfil específico
.\mvnw.cmd spring-boot:run -Dspring-boot.run.profiles=dev

# Hot reload (opcional)
.\mvnw.cmd spring-boot:run -Dspring-boot.run.jvmArguments="-agentlib:jdwp=transport=dt_socket,server=y,suspend=n,address=5005"
```

### Agregar Nuevo Endpoint

1. **Crear DTO** en `dto/`
2. **Crear método en Service** en `service/`
3. **Crear endpoint en Controller** en `controller/`
4. **Agregar tests** en `src/test/java/`

Ejemplo:

```java
// UserService.java
public List<UserDTO> getActiveUsers() {
    return userRepository.findByEnabledTrue()
        .stream()
        .map(UserDTO::new)
        .collect(Collectors.toList());
}

// UserController.java
@GetMapping("/active")
public ResponseEntity<?> getActiveUsers() {
    return ResponseEntity.ok(userService.getActiveUsers());
}
```

### Configurar CORS

Editar `config/CorsConfig.java`:

```java
configuration.setAllowedOrigins(Arrays.asList(
    "http://localhost:3000",
    "http://192.168.1.100:3000"  // Tu IP
));
```

---

## 🎨 Desarrollo Frontend

### Estructura MVVM

```
frontend/
├── config/        # Configuración API
├── models/        # Modelos de datos
├── services/      # HTTP clients
├── providers/     # State management (Provider)
├── screens/       # Pantallas completas
└── widgets/       # Componentes reutilizables
```

### Comandos Útiles

```powershell
# Instalar dependencias
flutter pub get

# Ejecutar en web
flutter run -d chrome

# Ejecutar en Android
flutter run -d android

# Ejecutar en iOS (macOS only)
flutter run -d ios

# Hot reload: Press 'r' in terminal
# Hot restart: Press 'R' in terminal
```

### Agregar Nueva Pantalla

1. **Crear archivo** en `screens/`
2. **Importar Provider** si necesitas estado
3. **Agregar ruta** en `main.dart` (si aplica)

Ejemplo:

```dart
// users_screen.dart
class UsersScreen extends StatelessWidget {
  @override
  Widget build(BuildContext context) {
    return Scaffold(
      appBar: AppBar(title: Text('Users')),
      body: Consumer<AuthProvider>(
        builder: (context, authProvider, _) {
          // UI here
        },
      ),
    );
  }
}
```

### Actualizar IP del Backend

Para desarrollo móvil, necesitas tu IP local:

```powershell
# Windows: Obtener tu IP
ipconfig | findstr IPv4

# Actualizar en api_config.dart
static String _localIp = 'TU_IP_AQUI';
```

O usar el script (si existe):

```powershell
.\frontend\update-ip.ps1
```

---

## 🗄️ Base de Datos

### PostgreSQL (Auth)

```powershell
# Conectar a la base de datos
docker exec -it ehrbase-auth-postgres psql -U hospital_user -d hospital_auth

# Ver tablas
\dt

# Ver usuarios
SELECT * FROM users;

# Salir
\q
```

### PostgreSQL (EHRBase)

```powershell
# Conectar
docker exec -it ehrbase-postgres psql -U ehrbase -d ehrbase

# Ver tablas
\dt

# Ver EHRs
SELECT * FROM ehr.ehr;
```

### Resetear Base de Datos

```powershell
# Detener servicios
docker-compose down -v

# Iniciar de nuevo
docker-compose up -d
```

---

## 🐛 Debugging

### Backend

#### IntelliJ IDEA / VS Code

1. **Run > Debug** o presiona `F5`
2. Coloca breakpoints en el código
3. Inicia el backend en modo debug

#### Logs

```yaml
# application.yaml
logging:
  level:
    com.hospital.ehrbase: DEBUG
```

### Frontend

#### Chrome DevTools

```powershell
# Ejecutar en web con DevTools
flutter run -d chrome

# Abrir DevTools
# Automáticamente se abre en el navegador
```

#### VS Code

1. Instala extensión Flutter
2. Presiona `F5` para debug
3. Usa breakpoints

#### Logs

```dart
import 'package:flutter/foundation.dart';

debugPrint('Debug message');
print('Regular console log');
```

---

## ✅ Buenas Prácticas

### Commits

Usa [Conventional Commits](https://www.conventionalcommits.org/):

```bash
feat: Add user profile screen
fix: Resolve login button not working
docs: Update installation guide
test: Add auth service tests
refactor: Simplify EHR service logic
```

### Código

#### Backend (Java)

- Usa `@Autowired` para inyección de dependencias
- Maneja excepciones con `try-catch`
- Valida inputs con `@Valid`
- Usa DTOs para transferencia de datos
- Escribe tests para cada endpoint

#### Frontend (Dart)

- Usa `const` constructors cuando sea posible
- Maneja estados con Provider
- Usa `async/await` para operaciones asíncronas
- Separa lógica de UI
- Escribe tests unitarios

### Git Workflow

```bash
# Crear nueva rama
git checkout -b feature/nueva-funcionalidad

# Hacer cambios y commit
git add .
git commit -m "feat: Add nueva funcionalidad"

# Push a GitHub
git push origin feature/nueva-funcionalidad

# Crear Pull Request en GitHub
```

---

## 🔧 Troubleshooting

### Backend no inicia

**Error: Puerto 8081 ocupado**
```powershell
# Windows
netstat -ano | findstr :8081
taskkill /PID <PID> /F
```

**Error: No conecta a PostgreSQL**
```powershell
# Verificar que Docker esté corriendo
docker ps

# Reiniciar servicios
docker-compose restart
```

### Frontend no conecta al backend

**Error: Network error**

1. Verifica que el backend esté corriendo: `http://localhost:8081/api/auth/health`
2. Para móvil, verifica la IP en `api_config.dart`
3. Verifica CORS en `CorsConfig.java`

### EHRBase no responde

```powershell
# Ver logs de EHRBase
docker logs ehrbase-server

# Reiniciar EHRBase
docker-compose restart ehrbase
```

### Tests fallan

```powershell
# Backend: Limpiar y recompilar
.\mvnw.cmd clean install

# Frontend: Limpiar cache
flutter clean
flutter pub get
```

---

## 📚 Recursos Adicionales

- [Spring Boot Docs](https://docs.spring.io/spring-boot/docs/current/reference/html/)
- [Flutter Docs](https://docs.flutter.dev/)
- [EHRBase Docs](https://ehrbase.readthedocs.io/)
- [OpenEHR Specs](https://specifications.openehr.org/)
- [JWT.io](https://jwt.io/) - Debugger de JWT

---

## 🤝 Contribuir

1. Fork el repositorio
2. Crea tu rama de feature
3. Haz tus cambios siguiendo las guías de estilo
4. Escribe tests
5. Commit usando Conventional Commits
6. Push y crea Pull Request

---

*¿Preguntas? Abre un Issue en GitHub*
