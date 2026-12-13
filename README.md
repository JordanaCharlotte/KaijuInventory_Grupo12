# Kaiju Inventory

Aplicación Android para la gestión y trazabilidad del inventario de Kaiju.

Proyecto desarrollado para la asignatura **Desarrollo de Aplicaciones Móviles (DSY1105)** de Duoc UC, sede San Bernardo.

**Integrantes:** Jordana Vásquez y Davis Monsalvez  
**Grupo:** 12

## Repositorios del proyecto

- [Repositorio Android: KaijuInventory_Grupo12](https://github.com/JordanaCharlotte/KaijuInventory_Grupo12 )
- [Repositorio backend: Kaiju_Backend](https://github.com/JordanaCharlotte/Kaiju_Backend )

El repositorio Android contiene la aplicación móvil. El repositorio `Kaiju_Backend` contiene los tres microservicios Spring Boot utilizados por la aplicación.

## Descripción del proyecto

Kaiju administra su inventario de forma manual, lo que puede provocar diferencias entre el stock registrado y el stock real. También pueden olvidarse entradas, salidas o ventas, y no siempre se detecta a tiempo cuándo un producto necesita reposición.

Kaiju Inventory permite consultar el inventario, registrar productos, controlar entradas y salidas, registrar ventas y recibir alertas cuando el stock está bajo.

Los datos utilizados en el proyecto son ficticios.

## Funcionalidades principales

- Cuatro roles de usuario con privilegios diferenciados (ver tabla de roles).
- Inicio de sesión mediante el microservicio `ms-usuarios`.
- Registro de usuarios nuevos (crear cuenta) con elección de rol.
- Recuperación de contraseña en dos pasos con un código de 6 dígitos que vence en 10 minutos.
- Modificación del perfil: nombre, correo y contraseña (pidiendo la contraseña actual).
- Edición y eliminación de productos desde el detalle (CRUD completo desde la interfaz).
- Validación de correo y contraseña.
- Sesión recordada y opción para cerrar sesión.
- Visualización del inventario.
- Resumen de productos disponibles, con stock bajo y sin stock.
- Búsqueda de productos.
- Filtro por categoría.
- Visualización del detalle de cada producto.
- Registro del historial de movimientos.
- Agregar productos con formulario validado.
- Validación de nombre, categoría, precio, stock, stock mínimo y código de barras.
- Validación para evitar precios y cantidades excesivamente altos.
- Validación para evitar ventas superiores al stock disponible.
- Registro de entradas, salidas y ventas.
- Actualización del stock después de registrar movimientos.
- Alertas de productos con stock bajo.
- Notificación cuando un producto llega a su stock mínimo.
- Agregar fotografías mediante cámara o galería.
- Imagen de referencia cuando el producto no tiene fotografía.
- Persistencia local de los productos y movimientos mediante Room.
- Persistencia de la sesión mediante DataStore.
- Recuperación de la última información guardada cuando el backend no está disponible.
- Botón para reintentar la conexión con los microservicios.
- Consumo de la API externa Open Food Facts.
- Búsqueda de productos mediante código de barras.
- Carga automática del nombre del producto desde Open Food Facts.
- Tema visual propio de Kaiju.
- Modo oscuro, animaciones y componentes desarrollados con Material 3.

## Roles y privilegios

| Rol | Usuario de prueba | Qué puede hacer |
|---|---|---|
| Administrador | `admin@kaiju.cl` | Todo: agregar, editar y eliminar productos, y registrar entradas, salidas y ventas |
| Encargado de inventario | `inventario@kaiju.cl` | Agregar y editar productos, y registrar entradas y salidas. No elimina |
| Vendedor | `vendedor@kaiju.cl` | Solo registrar ventas. No ve la pestaña Agregar |
| Auditor | `auditor@kaiju.cl` | Solo consulta: inventario y alertas, sin botones para modificar |

Los permisos están definidos en el modelo `Usuario` (`puedeAgregarProductos`, `puedeEditarProductos`, `puedeEliminarProductos` y `tiposMovimientoPermitidos`). La navegación los usa para mostrar u ocultar pestañas y botones. Al crear una cuenta desde la app se puede elegir Vendedor, Encargado de inventario o Auditor; el rol Administrador no se crea desde la app.

## Tecnologías utilizadas

- Kotlin.
- Jetpack Compose.
- Material 3.
- Arquitectura MVVM.
- ViewModel.
- StateFlow.
- Room.
- SQLite.
- DataStore.
- Retrofit.
- Gson.
- Spring Boot.
- Microservicios.
- H2.
- Open Food Facts.
- JUnit y pruebas unitarias.

## Arquitectura de la aplicación

La aplicación utiliza una arquitectura MVVM.

```text
Pantallas Compose
        |
        v
ViewModel
        |
        v
Repository
        |
        +--> Room / SQLite
        |
        +--> Retrofit / Microservicios Spring Boot
        |
        +--> Retrofit / Open Food Facts
        |
        +--> DataStore para la sesión
```

Las pantallas muestran el estado de la aplicación. Los ViewModels contienen el estado y las validaciones. Los repositorios se encargan de conectar la aplicación con Room, los microservicios propios y la API externa.

## Persistencia local con Room

La información principal del inventario se almacena localmente mediante Room sobre SQLite.

Room se utiliza para guardar:

- Productos.
- Movimientos.
- Stock actualizado.
- Historial de operaciones.

La aplicación utiliza:

- Entidades Room.
- DAO para consultar y modificar información.
- Una base de datos Room.
- Un repositorio que coordina la información local y remota.

DataStore se mantiene para guardar la sesión del usuario.

## Microservicios del backend

La aplicación se conecta a tres microservicios Spring Boot:

| Microservicio | Función | Puerto |
|---|---|---:|
| `ms-usuarios` | Login y usuarios | `8083` |
| `ms-productos` | Productos e inventario | `8081` |
| `ms-movimientos` | Entradas, salidas y ventas | `8082` |

El backend se encuentra en un repositorio separado:

[Repositorio Kaiju_Backend](https://github.com/JordanaCharlotte/Kaiju_Backend )

## Endpoints principales

### Microservicio de usuarios

```text
POST /api/auth/login          Inicio de sesión
POST /api/auth/recuperar      Recuperar contraseña, paso 1: genera el código
POST /api/auth/restablecer    Recuperar contraseña, paso 2: valida el código y cambia la contraseña
GET  /api/usuarios            Lista los usuarios
POST /api/usuarios            Crea una cuenta
PUT  /api/usuarios/{id}       Modifica el perfil
```

### Microservicio de productos

```text
GET    /api/productos
GET    /api/productos/{id}
GET    /api/productos/stock-bajo
POST   /api/productos
PUT    /api/productos/{id}
DELETE /api/productos/{id}
PATCH  /api/productos/{id}/stock
```

### Microservicio de movimientos

```text
GET  /api/movimientos
GET  /api/movimientos/{id}
GET  /api/movimientos/producto/{productoId}
POST /api/movimientos
```

### API externa (Open Food Facts)

```text
GET https://world.openfoodfacts.org/api/v2/product/{codigo}.json
```

## Usuarios de prueba

| Correo | Contraseña | Rol |
|---|---|---|
| `admin@kaiju.cl` | `admin123` | Administrador |
| `vendedor@kaiju.cl` | `vendedor123` | Vendedor |
| `inventario@kaiju.cl` | `inventario123` | Encargado de inventario |
| `auditor@kaiju.cl` | `auditor123` | Auditor |

## Cómo ejecutar el backend

Primero se debe clonar o descargar el repositorio:

```text
https://github.com/JordanaCharlotte/Kaiju_Backend
```

Luego se debe iniciar cada microservicio en una terminal separada.

### Ejecutar productos

```powershell
cd ms-productos
.\mvnw.cmd spring-boot:run
```

### Ejecutar movimientos

```powershell
cd ms-movimientos
.\mvnw.cmd spring-boot:run
```

### Ejecutar usuarios

```powershell
cd ms-usuarios
.\mvnw.cmd spring-boot:run
```

Los tres servicios deben quedar ejecutándose al mismo tiempo.

El backend utiliza Spring Boot y una base de datos H2.

## Cómo ejecutar la aplicación Android

1. Abrir el proyecto en Android Studio.
2. Esperar a que termine la sincronización de Gradle.
3. Encender los microservicios del backend.
4. Ejecutar la aplicación en un emulador o dispositivo físico.
5. Iniciar sesión con uno de los usuarios de prueba.

### Uso con emulador Android

Para el emulador se puede utilizar:

```kotlin
const val IP_SERVIDOR = "10.0.2.2"
```

El emulador utiliza `10.0.2.2` para acceder al computador donde se ejecuta el backend.

Otra alternativa es utilizar `127.0.0.1` junto con `adb reverse`:

```powershell
$adb = "$env:LOCALAPPDATA\Android\Sdk\platform-tools\adb.exe"

& $adb reverse tcp:8081 tcp:8081
& $adb reverse tcp:8082 tcp:8082
& $adb reverse tcp:8083 tcp:8083
```

Estos comandos deben ejecutarse con el emulador encendido.

### Uso con un celular físico

El celular y el computador deben estar conectados a la misma red Wi-Fi.

En `BackendCliente.kt` se debe utilizar la dirección IPv4 local del computador:

```kotlin
const val IP_SERVIDOR = "192.168.1.13"
```

La dirección puede cambiar dependiendo de la red. Se puede consultar en Windows con:

```powershell
ipconfig
```

No se debe utilizar la IP pública de Internet. Se debe utilizar la IPv4 local del computador conectado a la misma red Wi-Fi que el teléfono.

## API externa Open Food Facts

La aplicación utiliza la API externa Open Food Facts para buscar información de productos mediante su código de barras.

La búsqueda se realiza desde la pantalla **Agregar producto**.

Como prueba se puede utilizar el siguiente código:

```text
3017620422003
```

Este código corresponde a Nutella y permite completar automáticamente el nombre del producto.

La aplicación también controla:

- Código de barras inválido.
- Producto no encontrado.
- Falta de conexión a Internet.
- Producto sin nombre.

La API externa utilizada es:

```text
https://world.openfoodfacts.org
```

## Pruebas unitarias Android

Para ejecutar las pruebas unitarias Android:

```powershell
.\gradlew.bat testDebugUnitTest
```

La app tiene 89 pruebas unitarias hechas con JUnit y kotlinx-coroutines-test. Están en los ViewModel y en los repositorios, y usan APIs, DAOs y una sesión falsos, así no dependen del servidor ni del emulador.

| Archivo de prueba | Qué revisa |
|---|---|
| `InventoryViewModelTest` | Carga desde el servidor, copia local sin conexión, agregar, editar, eliminar, movimientos y alerta de stock bajo |
| `LoginViewModelTest` | Validaciones, login correcto e incorrecto, sin conexión, sesión guardada y cerrar sesión |
| `CuentaViewModelTest` | Crear cuenta, recuperar contraseña y modificar perfil |
| `ProductoFormViewModelTest` y `MovimientoFormViewModelTest` | Todas las validaciones de los formularios |
| `InventarioRepositoryTest`, `CuentaRepositoryTest` y `ProductoExternoRepositoryTest` | Conversión de datos, copia en Room, errores del servidor y API externa |
| `UsuarioPermisosTest` | Privilegios de los 4 roles |
| `ValidacionesLoginTest`, `ValidacionesProductoTest` y `ValidacionesCuentaTest` | Reglas de cada campo |

### Cobertura

La cobertura se mide con JaCoCo (está activada en `app/build.gradle.kts`):

```powershell
.\gradlew.bat createDebugUnitTestCoverageReport
```

El reporte queda en `app/build/reports/coverage/test/debug/index.html`. Cobertura de líneas de la lógica: viewmodel 89 %, repository 98 %, model 100 % y util 84 %. Las carpetas `ui` y `navigation` son pantallas de Compose y no se prueban con pruebas unitarias.

El resultado esperado es:

```text
BUILD SUCCESSFUL
```

## Pruebas del backend

Desde la carpeta de cada microservicio se pueden ejecutar sus pruebas con:

```powershell
.\mvnw.cmd test
```

Ejemplo:

```powershell
cd ms-productos
.\mvnw.cmd test
```

También se debe ejecutar para:

```text
ms-usuarios
ms-movimientos
```

En total son 24 pruebas: 13 en ms-usuarios, 7 en ms-productos y 4 en ms-movimientos.

## APK firmado de release

El APK firmado está en el repositorio:

```text
apk/KaijuInventory-release.apk
```

El archivo de firma (.jks) también está en el repositorio:

```text
keystore/kaiju-release.jks   (alias: kaiju)
```

La configuración de firma está en `app/build.gradle.kts`, en `signingConfigs.release`. Las contraseñas se leen desde `keystore.properties`, que no se sube a GitHub para que nadie más pueda firmar versiones con esta llave. En el repositorio queda la plantilla `keystore.properties.example`.

Para volver a generar el APK firmado (con `keystore.properties` completo):

```powershell
.\gradlew.bat assembleRelease
```

El APK nuevo queda en `app/build/outputs/apk/release/app-release.apk`.

Para instalarlo mediante ADB:

```powershell
& "$env:LOCALAPPDATA\Android\Sdk\platform-tools\adb.exe" install -r ".\apk\KaijuInventory-release.apk"
```

## Trabajo colaborativo

El trabajo se organizó en el tablero de Trello **AppKajiu_Grupo12**, con las tareas asignadas a cada integrante, y en GitHub con ramas y pull requests.

Commits por persona al momento de la entrega (`git shortlog -sn`):

| Integrante | App Android | Backend |
|---|---:|---:|
| Jordana Vásquez | 31 | 10 |
| Davis Monsalvez | 19 | 1 |

## Estructura principal del proyecto

```text
app/src/main/java/com/duoc/kaijuinventory/

├── data
│   ├── local
│   │   ├── Entidades Room
│   │   ├── DAO
│   │   └── Base de datos
│   └── remote
│       ├── APIs Retrofit
│       ├── DTOs
│       └── Configuración de clientes
├── model
├── navigation
├── repository
├── ui
│   ├── components
│   ├── screens
│   └── theme
├── util
└── viewmodel
```

## Estado del proyecto

La aplicación fue probada en:

- Login.
- Inventario.
- Agregar productos.
- Validaciones de formularios.
- Búsqueda en Open Food Facts.
- Registro de ventas.
- Bloqueo de ventas superiores al stock.
- Actualización del stock.
- Notificaciones de stock bajo.
- Persistencia al cerrar y abrir la aplicación.
- Conexión con los tres microservicios.
- APK release firmado instalado en un dispositivo Android.
- Los cuatro roles con sus permisos.
- Crear cuenta, recuperar contraseña y modificar perfil.
- Editar y eliminar productos.
