# 1. Cocina Capital

App móvil Android que conecta usuarios con restaurantes de la Región de Valparaíso mediante tickets canjeables por beneficios. La app se conecta con **3 microservicios propios (Spring Boot + MySQL)** y consume una **API externa (TheMealDB)**.

**Asignatura:** DSY1105 Desarrollo de Aplicaciones Móviles · Evaluación Parcial 4

**Repositorio de los microservicios:** `CocinaCapital_Backend` (enlace: _pegar aquí la URL del repo del backend_)

## 2. Integrantes

- Oscar Torres
- Gonzalo Urtubia
- Malcolm Ruz

## 3. Funcionalidades

| Pantalla | Qué hace | Microservicio / API |
|---|---|---|
| Registro / Login | Crea la cuenta y valida las credenciales (el servidor guarda la clave como hash SHA-256) | usuarios-service |
| Perfil | Ver, **editar** (nombre y comuna) y **eliminar** la cuenta. Foto de perfil con la cámara. Cupones por canjear con QR | usuarios-service, tickets-service |
| Locales | Lista de restaurantes ordenada por cercanía con el GPS. **Crear, editar y eliminar** locales | locales-service |
| Detalle del local | Canjear un ticket: se genera un cupón con código y QR que dura 1 hora | tickets-service |
| Tickets | Comprar de 1 a 10 tickets (pago simulado), historial de compras y validación de cupones por parte del comercio | tickets-service |
| Recetas | Receta al azar y buscador de recetas del mundo, con foto, ingredientes y preparación | API externa TheMealDB |

**Recursos nativos:** GPS y cámara, los dos con permiso en tiempo de ejecución.

**Tecnologías:** Kotlin, Jetpack Compose (Material 3), MVVM, Retrofit + Gson, OkHttp, Coil, DataStore (solo para la sesión), ZXing (QR). Pruebas con Kotest, MockK y kotlinx-coroutines-test, y cobertura con Kover.

### Arquitectura

```
UI (Compose) → ViewModel (StateFlow) → Repository (interfaz) → Retrofit API → Microservicio / TheMealDB
```

Los repositorios se inyectan por constructor (`di/AppContainer.kt` y `viewmodel/AppViewModelProvider.kt`). Por eso en las pruebas se reemplazan por mocks.

## 4. Endpoints utilizados

### Microservicios propios (Spring Boot)

Desde el emulador la app los llama en `http://10.0.2.2:<puerto>/api/` (archivo `data/remote/ApiConfig.kt`).

**usuarios-service (puerto 8081, BD `cocina_usuarios`)**

| Método | Endpoint | Uso en la app |
|---|---|---|
| POST | `/api/usuarios` | Registro |
| POST | `/api/usuarios/login` | Inicio de sesión |
| GET | `/api/usuarios/{id}` | Cargar el perfil |
| PUT | `/api/usuarios/{id}` | Editar el perfil |
| DELETE | `/api/usuarios/{id}` | Eliminar la cuenta |
| GET | `/api/usuarios` | Listar usuarios (prueba en Postman) |

**locales-service (puerto 8082, BD `cocina_locales`)**

| Método | Endpoint | Uso en la app |
|---|---|---|
| GET | `/api/locales` | Lista de locales |
| GET | `/api/locales/{id}` | Detalle (prueba en Postman) |
| POST | `/api/locales` | Agregar un local |
| PUT | `/api/locales/{id}` | Editar un local |
| DELETE | `/api/locales/{id}` | Eliminar un local |

**tickets-service (puerto 8083, BD `cocina_tickets`)**

| Método | Endpoint | Uso en la app |
|---|---|---|
| GET | `/api/tickets/saldo/{usuarioId}` | Saldo de tickets |
| POST | `/api/tickets/compras` | Comprar tickets |
| GET | `/api/tickets/compras/usuario/{usuarioId}` | Historial de compras |
| DELETE | `/api/tickets/usuario/{usuarioId}` | Borrar los datos al eliminar la cuenta |
| POST | `/api/cupones` | Canjear un ticket y crear un cupón |
| GET | `/api/cupones/usuario/{usuarioId}` | Cupones del usuario |
| GET | `/api/cupones/{codigo}` | Buscar un cupón (prueba en Postman) |
| PUT | `/api/cupones/{codigo}/canjear` | El comercio valida el cupón |
| DELETE | `/api/cupones/{id}` | Eliminar un cupón (prueba en Postman) |

### API externa: TheMealDB

Base: `https://www.themealdb.com/api/json/v1/1/` (pública, sin clave)

| Método | Endpoint | Uso |
|---|---|---|
| GET | `random.php` | Receta al azar |
| GET | `search.php?s={nombre}` | Buscar recetas por nombre |

## 5. Pasos para ejecutar

### a) Backend

1. Encender **MySQL** en el puerto 3306 con XAMPP o Laragon (usuario `root`, sin clave). Las 3 bases de datos se crean solas.
2. Abrir cada carpeta del backend (`usuarios-service`, `locales-service`, `tickets-service`) en IntelliJ o VS Code y ejecutar su clase `*ServiceApplication`.
   También se pueden ejecutar por terminal con `mvn spring-boot:run` dentro de cada carpeta.
3. Comprobarlo en el navegador: `http://localhost:8082/api/locales` debe mostrar los 6 locales de ejemplo.

### b) App

1. Abrir esta carpeta en Android Studio (**File > Open**) y esperar a que sincronice Gradle.
2. Ejecutar en un emulador (API 33 o superior) con **Run ▶**.
3. En un **celular físico**: cambiar `HOST` en `app/src/main/java/com/duoc/cocinacapital/data/remote/ApiConfig.kt` por la IP del PC (por ejemplo `http://192.168.1.20`). El PC y el celular deben estar en la misma red Wi-Fi.

### c) Pruebas unitarias y cobertura

```bash
./gradlew testDebugUnitTest        # corre las pruebas (Kotest + MockK)
./gradlew koverHtmlReportDebug     # reporte en app/build/reports/kover/htmlDebug/index.html
./gradlew koverVerifyDebug         # falla si la cobertura de la lógica baja del 80 %
```

Las pruebas están en `app/src/test/java/com/duoc/cocinacapital/` y cubren los ViewModels, los repositorios, las validaciones, el cálculo de distancias y los modelos/DTO.

### d) APK firmado

```bash
./gradlew assembleRelease
```

- APK: `app/build/outputs/apk/release/app-release.apk` (se copia a la carpeta `apk/` del repositorio).
- Llave: `keystore/cocinacapital.jks` (alias `cocinacapital`). Su configuración está en `keystore.properties` y `app/build.gradle.kts` (`signingConfigs`).
- Verificar la firma: `jarsigner -verify -verbose -certs apk/app-release.apk`

## 6. Captura del APK firmado y .jks

_Agregar aquí las capturas:_

- `docs/apk_firmado.png`: carpeta `apk/` con `app-release.apk` y el resultado de `jarsigner -verify`.
- `docs/jks.png`: archivo `keystore/cocinacapital.jks` y el bloque `signingConfigs` de `app/build.gradle.kts`.

## Planificación (Trello)

Tablero: _pegar aquí el enlace del tablero de Trello_ (con capturas en `docs/trello.png`).
