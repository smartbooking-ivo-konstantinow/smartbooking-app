# SmartBooking – App Móvil (Android)

Aplicación Android para la gestión de reservas del espacio de coworking de **SmartBooking Solutions**. Consume la API REST del backend ([smartbooking-backend](https://github.com/smartbooking-ivo-konstantinow/smartbooking-backend)).

Proyecto del Final Libre del módulo **Programador de Aplicaciones para Móviles** (ISPC).

📚 **Documentación completa:** [Wiki del proyecto](https://github.com/smartbooking-ivo-konstantinow/smartbooking-app/wiki) · Diseño, Plan de Seguridad, Testing y Accesibilidad.
📋 **Gestión del proyecto:** [Tablero Kanban](https://github.com/orgs/smartbooking-ivo-konstantinow/projects/1/views/1) · Issues y Milestone en este repositorio.

## Relación con el sistema web SmartBooking

La app no parte de cero: extiende el sistema web de SmartBooking al entorno móvil.

| Componente | Uso en la app |
|---|---|
| API REST en Django REST Framework | Es la única fuente de datos de la app: toda operación pasa por la API |
| Base de datos MySQL | La misma base del sistema web, sin datos simulados en la app |
| Autenticación con perfiles Administrador / Usuario | Reforzada con JWT (access + refresh) y autorización por rol y propiedad |
| Panel web (Django Admin) | Permite comprobar la sincronización: una reserva creada, modificada o cancelada en la app se ve en `http://127.0.0.1:8000/admin/`, y viceversa |

## Tecnologías

**App**
- Java · Android Studio · minSdk 21 (Android 5.0) · compileSdk 33
- Retrofit + Gson para el consumo de la API
- OkHttp: `AuthInterceptor` (envía `Authorization: Bearer <token>`) y `TokenAuthenticator` (renueva el token ante un 401)
- RecyclerView, DatePicker/TimePicker, TextInputLayout, FloatingActionButton

**Backend** (ver su README)
- Django + Django REST Framework · MySQL 8.4 en Docker · djangorestframework-simplejwt

**Seguridad**
- EncryptedSharedPreferences (Android Keystore) para los tokens; la contraseña nunca se guarda
- Validación de contraseña robusta en la app y en el backend
- `network_security_config.xml`: todo el tráfico exige HTTPS, salvo el backend de desarrollo local
- URL del backend en `local.properties` / `BuildConfig`, fuera del código versionado

**Testing**
- JUnit 4 (unitarias) · MockWebServer (integración de red)
- Espresso, Espresso-Intents y espresso-accessibility (UI, sistema y accesibilidad)
- Postman + Newman (API, en el repositorio del backend)

## Requisitos previos

- **El backend funcionando:** seguir primero el [README del backend](https://github.com/smartbooking-ivo-konstantinow/smartbooking-backend#readme)
- [Android Studio](https://developer.android.com/studio) actualizado (incluye el **JDK 17** que usa Gradle)
- **Android SDK Platform 33** (Android Studio lo ofrece instalar al sincronizar si falta)
- Un emulador o un dispositivo físico con Android 5.0 (API 21) o superior

> **Importante (Windows):** usar una terminal **sin** permisos de administrador.

## Instalación paso a paso

### 1. Clonar el repositorio

```powershell
git clone https://github.com/smartbooking-ivo-konstantinow/smartbooking-app.git
```

### 2. Abrir el proyecto

En Android Studio: **File → Open** → elegir la carpeta `smartbooking-app`. Esperar a que termine la sincronización de Gradle (**BUILD SUCCESSFUL**).

### 3. ⚠️ Configurar la URL del backend (obligatorio)

La URL del backend **no está en el código**: se lee del archivo `local.properties`, que está en la raíz del proyecto y no se sube al repositorio. Android Studio lo crea al abrir el proyecto. Agregar al final **una** de estas líneas, según cómo se ejecute la app:

**Con un celular físico conectado por USB** (opción usada en las pruebas):

```properties
BASE_URL=http://127.0.0.1:8000/api/
```

Con el celular conectado y la depuración USB activada, ejecutar:

```powershell
& "$env:LOCALAPPDATA\Android\Sdk\platform-tools\adb.exe" devices
& "$env:LOCALAPPDATA\Android\Sdk\platform-tools\adb.exe" reverse tcp:8000 tcp:8000
```

El primer comando debe mostrar el dispositivo como `device`. El segundo redirige el puerto 8000 del celular al de la computadora. **Hay que repetirlo cada vez que se reconecta el celular.**

**Con el emulador:**

```properties
BASE_URL=http://10.0.2.2:8000/api/
```

`10.0.2.2` es la dirección con la que el emulador accede a la computadora.

La barra final de la URL es obligatoria. Después de editar `local.properties`: **File → Sync Project with Gradle Files**.

> **¿Por qué HTTP y no HTTPS?** El backend corre en un entorno local sin certificado. `res/xml/network_security_config.xml` exige tráfico cifrado por defecto y permite HTTP **solo** hacia `127.0.0.1` y `10.0.2.2`. En un despliegue real, la API se serviría por HTTPS y se eliminaría esta excepción.

### 4. Ejecutar la app

Con el backend corriendo, elegir el emulador o el dispositivo y presionar **▶ Run**.

## Credenciales de demostración

Creadas en el backend con `python manage.py crear_datos_demo`. **Son de demostración, no reales:** no deben existir en un entorno productivo.

| Rol | Email | Contraseña | Uso |
|---|---|---|---|
| Administrador | admin@smartbooking.com | Admin#2026 | Gestión de usuarios y de todas las reservas |
| Usuario | prueba@mail.com | Clave#123 | Flujo normal de un cliente |
| Usuario | atacante@mail.com | Clave#123 | Pruebas de acceso indebido a datos de terceros |

## Funcionalidades

### Sprint 1 – Acceso
- **Splash:** si hay una sesión guardada, entra directo; si no, va al Login
- **Registro** con validación de contraseña robusta en la app y en el backend
- **Login** con JWT; los tokens se guardan cifrados
- **Inicio** con un menú distinto para el Administrador y el Usuario
- **Cierre de sesión:** anula el refresh en el servidor (blacklist) y borra los tokens del dispositivo

### Sprint 2 – Reservas
- **Listado:** el Usuario ve sus reservas; el Administrador ve todas. Estados de carga, lista vacía y error. Se actualiza al volver a la pantalla
- **Detalle** de una reserva, recibida por Intent desde el listado
- **Alta:** botón **+** del listado; fecha y horas con selectores
- **Edición:** botón **Editar** del detalle; reutiliza el formulario de alta con los datos cargados
- **Cancelación** con diálogo de confirmación
- Validaciones en la app (RN02: no reservar en el pasado; RN03: fin posterior al inicio) y mensajes del backend (RN01: franja ocupada)

### Sprint 3 – Perfil, administración y sesión
- **Mi perfil:** ver y editar nombre y apellido; cerrar sesión
- **Usuarios** (solo Administrador): listado, activar/desactivar y cambio de rol, ambos con confirmación
- **Sala:** imagen de la sala de coworking
- **Contacto:** llamar, enviar un email o abrir la ubicación en el mapa (Intents implícitos)
- **Renovación automática del token:** ante un 401, la app renueva el access con el refresh y reintenta la solicitud sin que el usuario lo note
- **Manejo de errores HTTP:** 400 muestra los errores de validación del backend; 401 sin posibilidad de renovar vuelve al Login; 403 muestra "permiso denegado"

## Estructura del proyecto

```
app/src/main/java/com/smartbooking/app/
├── ui/                  Activities, adaptadores (reservas, usuarios) y Sesion (cierre de sesión)
├── data/
│   ├── api/             ApiClient, ApiService, AuthInterceptor, TokenAuthenticator
│   ├── model/           Objetos de solicitudes y respuestas (Reserva, Usuario, *Request)
│   └── repository/      TokenManager (almacenamiento cifrado)
└── utils/               PasswordValidator, ReservaValidator, ErroresApi

app/src/test/            Tests unitarios y de integración de red (JVM)
app/src/androidTest/     Tests instrumentados con Espresso (dispositivo)
docs/                    Checklist E2E y evidencias de ejecución
```

## Endpoints consumidos

| Método | Endpoint | Uso en la app |
|---|---|---|
| POST | `/api/auth/register/` | Registro |
| POST | `/api/auth/login/` | Inicio de sesión (access + refresh) |
| POST | `/api/auth/refresh/` | Renovación automática del access |
| POST | `/api/auth/logout/` | Cierre de sesión (invalida el refresh) |
| GET | `/api/perfil/` | Nombre y rol para el menú de inicio y el perfil |
| PUT | `/api/perfil/` | Edición del perfil |
| GET | `/api/reservas/` | Listado de reservas (propias o todas según el rol) |
| POST | `/api/reservas/` | Alta de reserva |
| PUT | `/api/reservas/{id}/` | Edición de reserva |
| DELETE | `/api/reservas/{id}/` | Cancelación de reserva |
| GET | `/api/usuarios/` | Listado de usuarios (solo Administrador) |
| PATCH | `/api/usuarios/{id}/` | Activar/desactivar o cambiar el rol (solo Administrador) |

## Tests

Detalle completo (plan de pruebas, planilla de casos y matriz de trazabilidad) en la [página Testing de la Wiki](https://github.com/smartbooking-ivo-konstantinow/smartbooking-app/wiki/Testing).

| Capa | Herramienta | Códigos | Cantidad | Resultado |
|---|---|---|---|---|
| Unitaria (JVM) | JUnit 4 | AUT-UNIT-01 a 10 | 10 | ✅ |
| Integración de red | MockWebServer | AUT-NET-01 a 06 | 6 | ✅ |
| API | Postman + Newman (repo backend) | AUT-API-01 a 31 | 31 | ✅ |
| UI + sistema + accesibilidad | Espresso | AUT-UI-01 a 03 · AUT-SYS-01/02 · ACC-01/02 | 7 | ✅ |
| E2E | Checklist manual (`docs/checklist-e2e.md`) | E2E-01 a 14 | 14 | ✅ |

### Unitarias e integración de red (no requieren dispositivo)

```powershell
.\gradlew testDebugUnitTest
```

Resultado esperado: **16 tests, 0 fallos**. Reporte: `app/build/reports/tests/testDebugUnitTest/index.html`.

| Clase | Tests | Qué verifica |
|---|---|---|
| `PasswordValidatorTest` | AUT-UNIT-01 a 05 | Reglas de contraseña robusta, con valores límite |
| `ReservaValidatorTest` | AUT-UNIT-06 a 10 | RN02 y RN03, con valores límite |
| `ApiServiceTest` | AUT-NET-01 a 06 | Respuestas 200, 400, 401, 403, 500 y timeout con un servidor simulado |

### Instrumentados (requieren dispositivo o emulador)

Con el dispositivo conectado y, preferentemente, las animaciones desactivadas (Opciones de desarrollador):

```powershell
.\gradlew installDebug installDebugAndroidTest
& "$env:LOCALAPPDATA\Android\Sdk\platform-tools\adb.exe" shell am instrument -w com.smartbooking.app.test/androidx.test.runner.AndroidJUnitRunner
```

Resultado esperado: **OK (7 tests)**.

> En algunos dispositivos físicos, `.\gradlew connectedDebugAndroidTest` falla con un `NullPointerException` interno del runner de Gradle (Unified Test Platform) antes de ejecutar los tests. No es un error de la app; por eso se usa `am instrument`.

## Solución de problemas

| Problema | Solución |
|---|---|
| La app se cierra al abrirse | Falta `BASE_URL` en `local.properties` (paso 3) |
| "No se pudo conectar con el servidor" | Verificar que el backend esté corriendo y, en celular físico, repetir el `adb reverse` |
| Error del servidor en todas las pantallas con el emulador | Revisar que `ALLOWED_HOSTS` del backend incluya `10.0.2.2` (ver README del backend) |
| La app vuelve al Login sola | El access (15 minutos) se renueva solo; si vuelve al Login, venció el refresh (1 día) o la sesión se cerró: iniciar sesión de nuevo |
| `adb` no se reconoce en PowerShell | Usar la ruta completa como en el paso 3, o crear un alias: `Set-Alias adb "$env:LOCALAPPDATA\Android\Sdk\platform-tools\adb.exe"` |
| El celular aparece como `unauthorized` | Revocar las autorizaciones de depuración USB en el celular, reconectar y aceptar el aviso |
| Errores de versiones al sincronizar Gradle | Abrir el proyecto con Android Studio actualizado y sincronizar de nuevo |

## Entregables

- **APK:** [última release en GitHub](https://github.com/smartbooking-ivo-konstantinow/smartbooking-app/releases/latest) (`app-release.apk`, firmado). Al instalarlo, la app usa la `BASE_URL` con la que se compiló (`http://127.0.0.1:8000/api/`, celular físico con `adb reverse`); para el emulador, compilar desde el código con la URL del paso 3.
- **Videos de demostración (YouTube):**
    1. [Demostración funcional (app Android + API Django)](https://youtu.be/rj_NC255Gc8)
    2. [Ciberseguridad](https://youtu.be/LZe9H82EpL4)
    3. [Testing](https://youtu.be/tluDsQLWM9A)