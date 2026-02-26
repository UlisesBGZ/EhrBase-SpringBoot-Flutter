# 🏥 Proyecto: Sistema Hospitalario con EHRBase + Spring Boot + Flutter

## 🎯 OBJETIVO DEL PROYECTO

Crear un sistema de gestión hospitalaria completo usando:
- **Backend**: Spring Boot 3.5+ con openEHR (EHRBase) en lugar de HAPI FHIR
- **Frontend**: Flutter 3.27+ (Web, Android, iOS)
- **Autenticación**: JWT + Spring Security
- **Base de Datos**: PostgreSQL 16
- **Estándar**: openEHR en lugar de HL7 FHIR

---

## 📋 REQUISITOS FUNCIONALES

### ✅ Requisitos Obligatorios

1. **Manejo Básico de Usuarios**
   - Registro de usuarios (signup)
   - Inicio de sesión (login)
   - Cierre de sesión (logout)
   - Roles: USER, ADMIN, DOCTOR, NURSE
   - Gestión de perfiles

2. **Sistema de Autenticación**
   - JWT (JSON Web Tokens)
   - Hash de contraseñas con BCrypt
   - Validación de tokens
   - Refresh tokens (opcional)

3. **Repositorio Git**
   - Git local inicializado
   - .gitignore configurado
   - Commits estructurados
   - README.md completo

4. **Pruebas**
   - Pruebas unitarias (backend): JUnit 5 + Mockito
   - Pruebas unitarias (frontend): flutter_test
   - Pruebas de integración (backend): TestRestTemplate
   - Cobertura mínima: 70%

5. **Integración Git Remoto**
   - Repositorio en GitHub
   - Documentación completa
   - CI/CD básico (opcional)

### 📊 Entregables

- [ ] Código fuente funcional
- [ ] Documentación técnica
- [ ] Pruebas unitarias y de integración
- [ ] README con instrucciones de instalación
- [ ] Presentación para el profesor
- [ ] Repositorio GitHub público/privado

---

## 🏗️ ARQUITECTURA DEL SISTEMA

### Stack Tecnológico Objetivo

```yaml
Backend:
  Framework: Spring Boot 3.5.9
  EHR Server: EHRBase (openEHR)
  Base de Datos: PostgreSQL 16
  Autenticación: JWT + BCrypt
  Build: Maven 3.9+
  Testing: JUnit 5, Mockito, TestRestTemplate

Frontend:
  Framework: Flutter 3.27.3
  Lenguaje: Dart 3.6+
  Estado: Provider
  HTTP Client: http package
  Testing: flutter_test

Base de Datos:
  Principal: PostgreSQL 16 (EHRBase)
  Autenticación: PostgreSQL 16 (separada)
  Contenedor: Docker Compose

Herramientas:
  IDE: VS Code + Extensions
  Control Versiones: Git 2.53+
  Contenedores: Docker Desktop
```

---

## 📂 ESTRUCTURA DEL PROYECTO OBJETIVO

```
ehrbase-hospital-system/
│
├── backend/                                    # Spring Boot + EHRBase
│   ├── src/main/java/com/hospital/ehrbase/
│   │   ├── Application.java                   # Entry point
│   │   ├── config/
│   │   │   ├── EhrbaseConfig.java            # Configuración EHRBase
│   │   │   ├── SecurityConfig.java           # Spring Security
│   │   │   └── CorsConfig.java               # CORS
│   │   ├── auth/                             # Sistema de autenticación
│   │   │   ├── controller/
│   │   │   │   ├── AuthController.java       # Login, signup, validate
│   │   │   │   └── UserController.java       # CRUD usuarios
│   │   │   ├── model/
│   │   │   │   └── User.java                 # Entidad Usuario
│   │   │   ├── repository/
│   │   │   │   └── UserRepository.java       # JPA Repository
│   │   │   ├── service/
│   │   │   │   ├── AuthService.java          # Lógica auth
│   │   │   │   └── UserService.java          # Lógica usuarios
│   │   │   ├── security/
│   │   │   │   └── JwtUtil.java              # Manejo JWT
│   │   │   └── dto/
│   │   │       ├── LoginRequest.java
│   │   │       ├── SignupRequest.java
│   │   │       └── AuthResponse.java
│   │   └── ehr/                              # Integración EHRBase
│   │       ├── controller/
│   │       │   ├── EhrController.java        # CRUD EHRs
│   │       │   ├── CompositionController.java # Compositions
│   │       │   └── TemplateController.java   # Templates
│   │       ├── service/
│   │       │   └── EhrService.java           # Lógica EHRBase
│   │       └── dto/
│   │           └── EhrDTO.java
│   │
│   ├── src/main/resources/
│   │   ├── application.yaml                   # Configuración principal
│   │   ├── application-dev.yaml               # Config desarrollo
│   │   └── templates/                         # Templates openEHR
│   │
│   ├── src/test/java/
│   │   ├── auth/
│   │   │   ├── AuthControllerTest.java       # Tests auth (12+)
│   │   │   └── UserControllerTest.java       # Tests usuarios (11+)
│   │   └── ehr/
│   │       └── EhrServiceTest.java           # Tests EHRBase
│   │
│   ├── pom.xml                                # Dependencias Maven
│   ├── .mvn/wrapper/maven-wrapper.jar        # Maven Wrapper
│   └── mvnw.cmd                               # Script Maven (Windows)
│
├── frontend/                                  # Flutter App
│   ├── lib/
│   │   ├── main.dart                         # Entry point
│   │   ├── config/
│   │   │   └── api_config.dart               # URLs API (web/móvil)
│   │   ├── models/
│   │   │   ├── user.dart
│   │   │   ├── ehr.dart
│   │   │   └── composition.dart
│   │   ├── services/
│   │   │   ├── auth_service.dart             # Cliente HTTP auth
│   │   │   └── ehr_service.dart              # Cliente HTTP EHRBase
│   │   ├── providers/
│   │   │   ├── auth_provider.dart            # Estado auth
│   │   │   └── ehr_provider.dart             # Estado EHR
│   │   ├── screens/
│   │   │   ├── login_screen.dart
│   │   │   ├── home_screen.dart
│   │   │   ├── ehr_list_screen.dart
│   │   │   └── composition_screen.dart
│   │   └── widgets/
│   │       └── custom_widgets.dart
│   │
│   ├── test/
│   │   ├── services/
│   │   │   ├── auth_service_test.dart        # Tests auth (12+)
│   │   │   └── ehr_service_test.dart         # Tests EHR (10+)
│   │   └── widget_test.dart
│   │
│   ├── pubspec.yaml                           # Dependencias Flutter
│   ├── update-ip.ps1                          # Script actualizar IP
│   └── README.md
│
├── docker-compose.yml                         # PostgreSQL + EHRBase
├── .gitignore                                 # Archivos ignorados
├── README.md                                  # Documentación principal
├── DEVELOPMENT.md                             # Guía desarrollo
├── TESTING.md                                 # Guía testing
├── ARCHITECTURE.md                            # Arquitectura detallada
└── PRESENTATION.md                            # Material presentación

```

---

## 🚀 PASOS DE DESARROLLO

### Fase 1: Setup Inicial (Día 1-2)

#### 1. Crear Estructura del Proyecto

```powershell
# Crear directorio principal
mkdir ehrbase-hospital-system
cd ehrbase-hospital-system

# Inicializar Git
git init
git config user.name "Tu Nombre"
git config user.email "tu@email.com"

# Crear .gitignore
# (copiar desde proyecto HAPI FHIR existente)
```

#### 2. Backend: Spring Boot Initializer

**Opción A: Usando Spring Initializr**
```
URL: https://start.spring.io/

Project: Maven
Language: Java
Spring Boot: 3.5.9
Group: com.hospital
Artifact: ehrbase-backend
Packaging: War
Java: 21

Dependencies:
- Spring Web
- Spring Data JPA
- PostgreSQL Driver
- Spring Security
- Validation
- Lombok
```

**Opción B: Copiar del proyecto HAPI FHIR**
```powershell
# Copiar estructura base del proyecto existente
# Modificar para EHRBase en lugar de HAPI FHIR
```

#### 3. Frontend: Flutter

```powershell
# Crear proyecto Flutter
flutter create frontend
cd frontend

# Agregar dependencias en pubspec.yaml
flutter pub add http provider shared_preferences intl
flutter pub get
```

#### 4. Docker Compose

```yaml
version: '3.8'

services:
  postgres:
    image: postgres:16-alpine
    container_name: ehrbase-postgres
    environment:
      POSTGRES_DB: ehrbase
      POSTGRES_USER: ehrbase
      POSTGRES_PASSWORD: ehrbase
    ports:
      - "5432:5432"
    volumes:
      - postgres_data:/var/lib/postgresql/data

  ehrbase:
    image: ehrbase/ehrbase:latest
    container_name: ehrbase-server
    environment:
      DB_URL: jdbc:postgresql://postgres:5432/ehrbase
      DB_USER: ehrbase
      DB_PASS: ehrbase
      AUTH_TYPE: BASIC
    ports:
      - "8080:8080"
    depends_on:
      - postgres

volumes:
  postgres_data:
```

---

### Fase 2: Sistema de Autenticación (Día 3-5)

**Implementar exactamente como el proyecto HAPI FHIR:**

#### Backend

1. **User.java** - Entidad JPA
   - id, username, email, password, firstName, lastName, role, enabled

2. **UserRepository.java** - Spring Data JPA
   - findByUsername, findByEmail, existsByUsername, existsByEmail

3. **JwtUtil.java** - Generación y validación JWT
   - generateToken(), validateToken(), getUsernameFromToken()

4. **AuthService.java** - Lógica de negocio
   - login(), signup(), validateToken()

5. **AuthController.java** - REST API
   - POST /api/auth/login
   - POST /api/auth/signup
   - GET /api/auth/validate
   - POST /api/auth/create-admin

6. **UserController.java** - CRUD usuarios (admin)
   - GET /api/users
   - GET /api/users/{id}
   - PUT /api/users/{id}
   - DELETE /api/users/{id}
   - PATCH /api/users/{id}/toggle-status

#### Frontend

1. **auth_service.dart** - Cliente HTTP
   - login(), signup(), validateToken(), logout()

2. **auth_provider.dart** - Estado con Provider
   - isAuthenticated, currentUser, token

3. **login_screen.dart** - UI Login
   - Form con username y password

---

### Fase 3: Integración EHRBase (Día 6-10)

#### Dependencias Maven

```xml
<dependency>
    <groupId>org.ehrbase.openehr.sdk</groupId>
    <artifactId>client</artifactId>
    <version>2.15.0</version>
</dependency>
<dependency>
    <groupId>org.ehrbase.openehr.sdk</groupId>
    <artifactId>serialisation</artifactId>
    <version>2.15.0</version>
</dependency>
```

#### EhrbaseConfig.java

```java
@Configuration
public class EhrbaseConfig {
    
    @Value("${ehrbase.url}")
    private String ehrbaseUrl;
    
    @Value("${ehrbase.username}")
    private String username;
    
    @Value("${ehrbase.password}")
    private String password;
    
    @Bean
    public OpenEhrClient openEhrClient() {
        return new RestClient(ehrbaseUrl, username, password);
    }
}
```

#### EhrService.java

```java
@Service
public class EhrService {
    
    @Autowired
    private OpenEhrClient client;
    
    public EhrId createEhr(UUID subjectId) {
        // Crear EHR para paciente
    }
    
    public CompositionDto saveComposition(CompositionDto composition) {
        // Guardar composición
    }
    
    public List<CompositionDto> findCompositions(EhrId ehrId) {
        // Buscar composiciones
    }
}
```

---

### Fase 4: Testing (Día 11-13)

#### Backend Tests

**AuthControllerTest.java** (Mínimo 12 tests)
```java
@SpringBootTest(webEnvironment = WebEnvironment.RANDOM_PORT)
@AutoConfigureMockMvc
class AuthControllerTest {
    
    @Test
    void loginSuccessful() { }
    
    @Test
    void loginInvalidUser() { }
    
    @Test
    void loginWrongPassword() { }
    
    @Test
    void signupSuccessful() { }
    
    @Test
    void signupDuplicateUsername() { }
    
    @Test
    void validateTokenValid() { }
    
    @Test
    void validateTokenInvalid() { }
    
    // ... 5 tests más
}
```

**UserControllerTest.java** (Mínimo 11 tests)
**EhrServiceTest.java** (Mínimo 8 tests)

#### Frontend Tests

**auth_service_test.dart** (Mínimo 12 tests)
**ehr_service_test.dart** (Mínimo 10 tests)

**Ejecutar tests:**
```powershell
# Backend
mvn test

# Frontend
cd frontend
flutter test
```

---

### Fase 5: Documentación (Día 14-15)

#### README.md Principal

```markdown
# Sistema Hospitalario EHRBase

## Características
- Autenticación JWT
- Gestión de usuarios
- Integración openEHR (EHRBase)
- Frontend Flutter multiplataforma

## Requisitos
- Java 21+
- Flutter 3.27+
- Docker Desktop
- PostgreSQL 16

## Instalación
[Instrucciones detalladas]

## Tests
- Backend: 31+ tests ✅
- Frontend: 22+ tests ✅

## API Endpoints
[Documentación completa]
```

#### Documentos Adicionales

1. **DEVELOPMENT.md** - Guía de desarrollo
2. **TESTING.md** - Guía de testing
3. **ARCHITECTURE.md** - Arquitectura del sistema
4. **PRESENTATION.md** - Material para presentación al profesor

---

## 📊 CHECKLIST DE COMPLETITUD

### Funcionalidad Core
- [ ] Sistema de login/logout funcional
- [ ] Registro de usuarios
- [ ] Validación de tokens JWT
- [ ] CRUD completo de usuarios (admin)
- [ ] Roles y permisos implementados
- [ ] Creación de EHRs en EHRBase
- [ ] Guardado de composiciones
- [ ] Lectura de composiciones
- [ ] Frontend conectado al backend
- [ ] Manejo de errores adecuado

### Testing
- [ ] Backend: Mínimo 25 tests unitarios
- [ ] Backend: Mínimo 5 tests de integración
- [ ] Frontend: Mínimo 20 tests unitarios
- [ ] Cobertura de tests > 70%
- [ ] Todos los tests pasando

### Documentación
- [ ] README.md completo con instrucciones
- [ ] Comentarios en código crítico
- [ ] Documentación de API (endpoints)
- [ ] DEVELOPMENT.md para desarrolladores
- [ ] TESTING.md para ejecutar tests

### Git
- [ ] Git inicializado
- [ ] .gitignore configurado
- [ ] Commits estructurados con mensajes claros
- [ ] Repositorio en GitHub
- [ ] README visible en GitHub
- [ ] Branches organizados (opcional)

### Presentación
- [ ] Demo funcional preparada
- [ ] Diapositivas explicativas
- [ ] Arquitectura documentada
- [ ] Casos de uso demostrados
- [ ] Tests ejecutados en vivo

---

## 🎓 MATERIAL PARA REVISIÓN CON PROFESOR

### 1. Demo en Vivo

**Preparar demostración de:**
1. Login de usuario
2. Registro de nuevo usuario
3. Validación de token
4. CRUD de usuarios (admin)
5. Creación de EHR
6. Guardado de composición
7. Lectura de composiciones
8. Frontend mostrando datos
9. Ejecución de tests
10. Código limpio y documentado

### 2. Documentos a Presentar

1. **Diagrama de Arquitectura**
   - Componentes del sistema
   - Flujo de datos
   - Tecnologías usadas

2. **Diagrama de Base de Datos**
   - Tabla users
   - Relación con EHRBase

3. **Diagrama de Flujo de Autenticación**
   - Login flow
   - Token validation flow

4. **Capturas de Pantalla**
   - Pantalla de login
   - Dashboard principal
   - Lista de usuarios
   - Gestión de EHRs

### 3. Repositorio GitHub

**Asegurar que el repo tenga:**
- README.md completo y profesional
- Badge de tests pasando (opcional)
- Estructura clara y organizada
- Commits con mensajes descriptivos
- Documentación técnica

---

## 💻 COMANDOS RÁPIDOS

### Setup Inicial
```powershell
# Clonar proyecto base (referencia)
git clone https://github.com/UlisesBGZ/HapiFhir-Springboot.git referencia

# Crear nuevo proyecto
mkdir ehrbase-hospital-system
cd ehrbase-hospital-system
git init

# Copiar estructura útil del proyecto referencia
# - .gitignore
# - docker-compose.yml (modificado para EHRBase)
# - Estructura de auth/ completa
# - Scripts de configuración
```

### Durante Desarrollo
```powershell
# Levantar base de datos
docker-compose up -d

# Backend
cd backend
mvnw.cmd spring-boot:run

# Frontend
cd frontend
flutter run -d chrome

# Tests
mvnw.cmd test                    # Backend
cd frontend && flutter test      # Frontend
```

### Git
```powershell
# Commits estructurados
git add .
git commit -m "feat: Implementar sistema de autenticación JWT"
git commit -m "test: Agregar tests para AuthController"
git commit -m "docs: Actualizar README con instrucciones"

# GitHub (primera vez)
git remote add origin https://github.com/TU_USUARIO/ehrbase-hospital-system.git
git branch -M main
git push -u origin main
```

---

## 🔗 REFERENCIAS Y RECURSOS

### Proyecto Base (HAPI FHIR)
- **Repo GitHub**: https://github.com/UlisesBGZ/HapiFhir-Springboot
- **Usar como referencia**:
  - Sistema de autenticación completo ✅
  - Estructura de tests ✅
  - Configuración Docker ✅
  - Frontend Flutter ✅
  - Documentación ✅

### Documentación EHRBase
- **Sitio oficial**: https://ehrbase.org/
- **GitHub**: https://github.com/ehrbase/ehrbase
- **SDK Java**: https://github.com/ehrbase/openEHR_SDK
- **Ejemplos**: https://github.com/ehrbase/ehrbase-examples

### Documentación openEHR
- **Estándar openEHR**: https://openehr.org/
- **Especificaciones**: https://specifications.openehr.org/
- **Arquetipos**: https://ckm.openehr.org/

### Tutoriales y Guías
- Spring Boot + JWT: https://www.javainuse.com/spring/boot-jwt
- Flutter + REST API: https://docs.flutter.dev/cookbook/networking/fetch-data
- Testing Spring Boot: https://spring.io/guides/gs/testing-web/
- Testing Flutter: https://docs.flutter.dev/testing

---

## ⚠️ DIFERENCIAS CLAVE: HAPI FHIR vs EHRBase

| Aspecto | HAPI FHIR | EHRBase |
|---------|-----------|---------|
| **Estándar** | HL7 FHIR R4 | openEHR |
| **Recursos** | Patient, Observation, etc. | EHR, Composition, Template |
| **Consultas** | FHIR Search | AQL (Archetype Query Language) |
| **Estructura** | JSON/XML FHIR | JSON openEHR |
| **SDK** | HAPI FHIR JPA | openEHR SDK |
| **Complejidad** | Moderada | Alta (arquetipos) |

### Ventajas de EHRBase
- ✅ Estándar openEHR más estructurado
- ✅ Mejor para historias clínicas a largo plazo
- ✅ Arquetipos reutilizables
- ✅ AQL queries poderosas

### Desafíos
- ⚠️ Curva de aprendizaje más pronunciada
- ⚠️ Menos recursos en español
- ⚠️ Configuración más compleja
- ⚠️ Necesitas entender arquetipos

---

## 🎯 ESTRATEGIA DE DESARROLLO RECOMENDADA

### Semana 1: Base Sólida
**Días 1-2**: Setup + Docker + Git
**Días 3-5**: Sistema de autenticación (copiar de HAPI FHIR)
**Objetivo**: Tener login/logout funcionando

### Semana 2: Integración EHRBase
**Días 6-8**: Configurar EHRBase + SDK
**Días 9-10**: Implementar operaciones básicas (crear EHR, composición)
**Objetivo**: CRUD básico de EHRs funcionando

### Semana 3: Testing y Refinamiento
**Días 11-13**: Escribir todos los tests
**Días 14-15**: Documentación y preparar presentación
**Objetivo**: Sistema completo, testeado y documentado

---

## 📝 NOTAS IMPORTANTES

### Para la IA en la Nueva Sesión

1. **Contexto del Proyecto Anterior**:
   - Hay un proyecto funcional con HAPI FHIR en: C:\Users\Ulises\Desktop\HapiFhir-Springboot
   - Ese proyecto tiene autenticación JWT completamente funcional
   - Tiene 48 tests pasando (23 backend + 25 frontend)
   - Usar como base y referencia

2. **Stack Verificado que Funciona**:
   - Java 21.0.10
   - Spring Boot 3.5.9
   - Flutter 3.27.3
   - PostgreSQL 16
   - Maven Wrapper 3.3.2

3. **Lo que YA está funcionando (reutilizar)**:
   - Sistema completo de autenticación JWT
   - User.java + UserRepository + AuthService
   - AuthController + UserController
   - JwtUtil con generación y validación
   - auth_service.dart + auth_provider.dart
   - Configuración de CORS
   - Docker Compose para PostgreSQL
   - Scripts de actualización de IP

4. **Lo que hay que CAMBIAR**:
   - HAPI FHIR → EHRBase
   - Dependencias Maven (quitar HAPI, agregar openEHR SDK)
   - Controllers de FHIR → Controllers de EHR
   - fhir_service.dart → ehr_service.dart
   - Lógica de negocio específica de openEHR

5. **Estrategia Recomendada**:
   - COPIAR todo el módulo de autenticación del proyecto HAPI FHIR
   - COPIAR configuración Docker y scripts
   - COPIAR estructura de tests
   - CREAR nuevo módulo EHR desde cero
   - ADAPTAR frontend para consumir API de EHR

---

## ✅ CRITERIOS DE ÉXITO

El proyecto estará completo cuando:

1. ✅ Un usuario puede registrarse
2. ✅ Un usuario puede hacer login y recibir JWT
3. ✅ El token JWT se valida correctamente
4. ✅ Admin puede gestionar usuarios (CRUD)
5. ✅ Se puede crear un EHR en EHRBase
6. ✅ Se puede guardar una composición
7. ✅ Se pueden leer composiciones
8. ✅ Frontend muestra datos de EHRBase
9. ✅ Hay mínimo 45 tests pasando
10. ✅ Toda la funcionalidad está documentada
11. ✅ El proyecto está en GitHub
12. ✅ Hay un README comprensible
13. ✅ La demo funciona sin errores

---

## 🚨 POSIBLES PROBLEMAS Y SOLUCIONES

### Problema: EHRBase no inicia en Docker
**Solución**: Verificar que PostgreSQL esté corriendo primero, revisar logs con `docker logs ehrbase-server`

### Problema: Errores de arquetipos
**Solución**: Usar templates predefinidos de openEHR, no crear arquetipos desde cero inicialmente

### Problema: Tests de integración fallan
**Solución**: Usar @SpringBootTest con webEnvironment.RANDOM_PORT, mockar el cliente de EHRBase

### Problema: CORS en frontend
**Solución**: Copiar CorsConfig.java del proyecto HAPI FHIR, funciona perfectamente

### Problema: JWT no valida
**Solución**: Copiar JwtUtil.java exacto del proyecto HAPI FHIR, está probado

---

## 🎬 PROMPT INICIAL PARA LA IA

Cuando inicies la nueva sesión, usa este prompt:

```
Hola, necesito crear un nuevo proyecto siguiendo este documento: [pegar PROYECTO_EHRBASE_PROMPT.md]

Contexto adicional:
- Tengo un proyecto funcional similar con HAPI FHIR en: C:\Users\Ulises\Desktop\HapiFhir-Springboot
- Ese proyecto tiene autenticación JWT que funciona perfectamente
- Quiero reutilizar todo el módulo de autenticación
- Pero cambiar HAPI FHIR por EHRBase (openEHR)

Mi entorno:
- Windows 11
- Java 21.0.10
- Flutter 3.27.3
- Docker Desktop instalado
- VS Code con extensiones

Por favor, ayúdame a:
1. Crear la estructura del proyecto
2. Configurar Docker Compose con EHRBase
3. Copiar/adaptar el sistema de autenticación
4. Implementar integración básica con EHRBase
5. Crear tests unitarios y de integración
6. Documentar todo para GitHub

Empecemos por el paso 1: crear la estructura del proyecto.
```

---

## 📞 CONTACTO Y AYUDA

Si tienes dudas durante el desarrollo:

1. **Revisar proyecto HAPI FHIR**: La mayoría de soluciones ya están ahí
2. **Documentación EHRBase**: https://ehrbase.readthedocs.io/
3. **Stack Overflow**: Buscar "EHRBase" + "Spring Boot"
4. **GitHub Issues**: https://github.com/ehrbase/ehrbase/issues

---

**Documento creado**: 26 de Febrero, 2026  
**Versión**: 1.0  
**Para**: Proyecto de Residencia - Arquetipo Flutter + Spring Boot + EHRBase  
**Autor**: Ulises BGZ  
**Base**: Proyecto HAPI FHIR funcional en https://github.com/UlisesBGZ/HapiFhir-Springboot
