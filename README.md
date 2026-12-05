# Login completo con Spring Boot + Spring Security + Thymeleaf

Proyecto académico: sistema de autenticación y autorización con contraseñas encriptadas (BCrypt),
roles (`ROLE_ADMIN`, `ROLE_USER`), registro de usuarios y vistas Thymeleaf.

> **Integrantes del grupo:** _(escribir nombres aquí)_
> **Entrega:** proyecto de login funcional (independiente / listo para integrar al proyecto del Corte 3).

## Requisitos

| Herramienta | Versión |
|---|---|
| Java (JDK) | 17 o superior |
| Maven | 3.8+ (o usar el Maven integrado de IntelliJ / Eclipse / VS Code) |
| Base de datos | **H2** (incluida, no se instala nada). Opcional: MySQL (ver `application.properties`) |

## Cómo ejecutar

```bash
mvn spring-boot:run
```

Luego abrir <http://localhost:8080>.

Desde un IDE: importar como *proyecto Maven existente* y ejecutar la clase `LoginApplication`.

Para correr las pruebas automáticas: `mvn test`

## Usuarios de prueba

Se crean automáticamente al iniciar (`DataInitializer`):

| Usuario | Contraseña | Rol |
|---|---|---|
| `admin` | `Admin123*` | ROLE_ADMIN |
| `usuario` | `Usuario123*` | ROLE_USER |

También puedes crear uno nuevo en <http://localhost:8080/register> (se crea con `ROLE_USER`).

## Rutas

| Ruta | Acceso |
|---|---|
| `/`, `/login`, `/register`, `/css/**` | Públicas |
| `/dashboard` | Cualquier usuario autenticado |
| `/admin/users` | Solo `ROLE_ADMIN` |
| `/acceso-denegado` | Página mostrada cuando falta el rol (403) |
| `POST /logout` | Cierra sesión |

## Estructura

```
src/main/java/com/proyecto/login
├── LoginApplication.java
├── config/DataInitializer.java       -> usuarios de prueba
├── controller/                       -> AuthController, HomeController
├── dto/RegisterForm.java             -> formulario de registro validado
├── model/User.java                   -> entidad JPA
├── repository/UserRepository.java
├── security/SecurityConfig.java      -> SecurityFilterChain + BCrypt
└── service/                          -> CustomUserDetailsService, UserService
src/main/resources
├── templates/                        -> login, register, dashboard, admin-users, ...
├── static/css/style.css
└── application.properties
```

La explicación detallada de la solución está en [`EXPLICACION.md`](EXPLICACION.md).
