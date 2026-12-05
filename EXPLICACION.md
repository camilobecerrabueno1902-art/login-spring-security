# Explicación de la solución: Login con Spring Boot, Spring Security y Thymeleaf

## 1. Objetivo
Construir un sistema de login completo: el backend (Spring Boot) gestiona usuarios y datos, Spring Security
se encarga de autenticar y autorizar, y Thymeleaf renderiza las vistas HTML conectadas al backend.

## 2. Tecnologías
Java 17, Spring Boot 3.3.5, Spring Security 6, Spring Data JPA, Thymeleaf (+ `thymeleaf-extras-springsecurity6`),
Bean Validation, H2 (base de datos en archivo), Maven y JUnit 5 + MockMvc para pruebas.

## 3. Estructura del proyecto
| Paquete | Responsabilidad |
|---|---|
| `model` | Entidad `User` (username, email, password hasheada, role, enabled). |
| `repository` | `UserRepository` (Spring Data JPA): `findByUsername`, `existsByUsername`, `existsByEmail`. |
| `service` | `CustomUserDetailsService` (integra la BD con Spring Security) y `UserService` (registro). |
| `security` | `SecurityConfig`: `PasswordEncoder` BCrypt y `SecurityFilterChain`. |
| `controller` | `AuthController` (login/registro) y `HomeController` (inicio, dashboard, admin). |
| `dto` | `RegisterForm` con validaciones. |
| `config` | `DataInitializer`: crea `admin` y `usuario` al iniciar. |
| `resources/templates` | Vistas Thymeleaf: `login`, `register`, `dashboard`, `admin-users`, `index`, `acceso-denegado`. |

## 4. Flujo del login (paso a paso)
1. El usuario entra a una ruta protegida (ej. `/dashboard`). Spring Security detecta que no está autenticado y lo redirige a `/login`.
2. `AuthController` devuelve la vista `login.html`. El formulario usa `th:action="@{/login}"`, por lo que Thymeleaf agrega
   automáticamente el **token CSRF** como campo oculto.
3. Al enviar el formulario (`POST /login` con `username` y `password`), la petición **no llega a un controlador**:
   la intercepta el filtro `UsernamePasswordAuthenticationFilter` de Spring Security.
4. El filtro delega en el `AuthenticationManager` → `DaoAuthenticationProvider`, que llama a
   `CustomUserDetailsService.loadUserByUsername()`. Este busca el usuario en la BD y lo convierte en un `UserDetails`
   (usuario, hash, rol, estado `enabled`).
5. El proveedor compara la contraseña ingresada con el hash guardado usando `BCryptPasswordEncoder.matches()`.
6. **Éxito:** se crea la sesión (cookie `JSESSIONID`), se guarda el `SecurityContext` y se redirige a `/dashboard`
   (`defaultSuccessUrl("/dashboard", true)`).
   **Fallo:** se redirige a `/login?error` y la vista muestra el mensaje con `th:if="${param.error}"`.
7. En el dashboard, Thymeleaf muestra el nombre y rol con `sec:authentication` y contenido condicional con `sec:authorize`.
8. **Logout:** el botón envía `POST /logout` (con CSRF); se invalida la sesión, se borra la cookie y se redirige a
   `/login?logout`, donde se muestra "Has cerrado sesión correctamente".

## 5. Decisiones de seguridad
- **BCrypt:** las contraseñas nunca se guardan en texto plano. BCrypt es un hash lento con *salt* aleatorio, lo que
  dificulta ataques de fuerza bruta y de tablas rainbow; dos usuarios con la misma clave tienen hashes distintos.
- **Roles / control de acceso:** se guardan como `ROLE_ADMIN` y `ROLE_USER`. En `SecurityConfig`:
  rutas públicas con `permitAll()`, `/admin/**` con `hasRole("ADMIN")` y el resto con `authenticated()`.
  Un usuario autenticado sin permiso es enviado a `/acceso-denegado` (HTTP 403).
- **CSRF:** permanece habilitado. Todos los formularios `POST` (login, registro, logout) llevan el token, lo que evita que
  un sitio externo envíe peticiones en nombre del usuario.
- **Sesión:** gestionada por el contenedor (cookie `JSESSIONID`); se invalida al cerrar sesión.
- **Validación:** el registro valida en servidor (longitudes, correo válido, contraseñas iguales, usuario/correo únicos).
- **Cuentas deshabilitadas:** el campo `enabled` se traslada a `UserDetails.disabled`, por lo que un usuario inactivo no puede entrar.
- **Registro seguro:** los usuarios nuevos siempre reciben `ROLE_USER`; el rol no se toma del formulario (evita escalada de privilegios).

## 6. Pruebas realizadas
Automatizadas en `LoginSecurityTests` (`mvn test`) y manuales en el navegador:

| Caso | Resultado esperado |
|---|---|
| Acceder a `/dashboard` sin sesión | Redirige a `/login` |
| Login con `usuario` / `Usuario123*` | Autenticado, va a `/dashboard` |
| Login con contraseña incorrecta | Vuelve a `/login?error` con mensaje |
| `usuario` intenta entrar a `/admin/users` | 403 / página "Acceso denegado" |
| `admin` entra a `/admin/users` | Ve la lista de usuarios |
| Cerrar sesión | Redirige a `/login?logout` con mensaje |
| Registro con usuario/correo repetido o claves distintas | Muestra errores de validación |
| Revisar la BD | La columna `password` contiene hashes `$2a$10$...` |

## 7. Dificultades y soluciones (completar con la experiencia real del grupo)
- **Bucle de redirecciones / 403 en `/acceso-denegado`:** la página de acceso denegado estaba bloqueada por la propia
  seguridad; se solucionó agregándola a `permitAll()`.
- **El formulario de login devolvía 403:** faltaba el token CSRF cuando el formulario usaba `action="/login"` en vez de
  `th:action="@{/login}"`. Con `th:action` Thymeleaf lo agrega solo.
- **Rol no reconocido:** `hasRole("ADMIN")` busca la autoridad `ROLE_ADMIN`; se guardó el rol con el prefijo `ROLE_` en la BD.
- **Contraseñas "inválidas" al probar:** los usuarios de prueba deben guardarse con `encoder.encode(...)`; guardar texto plano
  provoca `There is no PasswordEncoder mapped` o credenciales siempre incorrectas.

## 8. Posibles mejoras
Recordarme (remember-me), bloqueo tras intentos fallidos, recuperación de contraseña por correo, edición de roles desde el
panel de administrador, y migrar la BD a MySQL/PostgreSQL.

## 9. Integración con el proyecto del Corte 3
Para fusionarlo: copiar los paquetes `model`, `repository`, `service`, `security`, `controller` y las plantillas al proyecto
principal, agregar al `pom.xml` las dependencias `spring-boot-starter-security`, `thymeleaf-extras-springsecurity6` y
`spring-boot-starter-validation`, y ajustar las rutas protegidas en `SecurityConfig`.
