# Aprendo IA Jugando en Santiago

Aplicación Android educativa en **Kotlin**, con **Room**, componentes **MVVM**, códigos QR y ubicación del dispositivo. Proyecto académico para **DSY1105 — Evaluaciones Parciales 2 y 4**.

## Responsable
- Estudiante: Gabriel Rogel.
- Modalidad: desarrollo individual informado por el estudiante. Confirmar con el docente si la evaluación exige parejas.

## Requisitos para ejecutar
1. Instalar Android Studio y Android SDK compatibles con el proyecto.
2. Abrir la carpeta raíz `AprendoIAJugando` (contiene `settings.gradle.kts`).
3. Sincronizar Gradle con acceso a Internet y compilar mediante **Build > Make Project**.
4. Ejecutar en un emulador o teléfono Android compatible, autorizando los permisos que se soliciten.
5. Para generar un APK de prueba, usar **Build > Build APK(s)** y buscar `app/build/outputs/apk/debug/app-debug.apk`.

## Funcionalidades
- Bienvenida, selección de perfiles, registro e inicio de sesión.
- Panel de jugador, administrador y creador de contenido.
- Mapa interactivo dentro de la app basado en OpenStreetMap/osmdroid, con calles, marcadores, desplazamiento y zoom.
- Generador visual de códigos QR desde el rol Creador, escáner QR, colección, puntaje, progreso e historial. Cada perfil recibe puntos solo la primera vez que registra cada lugar; repetir un QR muestra +0 puntos.
- Cámara para selfie, reproducción de video, perfil y notificaciones locales.
- Persistencia de usuarios, puntos y descubrimientos con Room.
- Validaciones de registro, perfil, puntos y cápsulas de video con mensajes por campo.
- Diseño actualizado con encabezados degradados, botones redondeados, transiciones y animación de puntaje QR.
- Mejoras de accesibilidad: descripciones y teclados adecuados a los campos.

## Datos de demostración
Las cuentas iniciales son **Admin / 123** y **GenCont / 123**, únicamente para fines académicos. Los jugadores nuevos requieren contraseña de 8 caracteres o más.

Códigos QR de demostración:
- `TRISKEL-PLAZA-ARMAS`
- `TRISKEL-SANTA-LUCIA`
- `TRISKEL-PARQUE-FORESTAL`
- `TRISKEL-LA-MONEDA`

Cada QR válido otorga puntos solo una vez por jugador.

## Arquitectura
- `data/entities`: entidades de Room.
- `data/dao`: consultas de la base de datos.
- `data/database`: configuración y datos iniciales.
- `data/repository`: operaciones y reglas de negocio.
- `domain`: validadores y manejo de contraseñas.
- `viewmodel`: ViewModels de la aplicación.
- `AppScreenActivity.kt`: implementación actual de diversas pantallas. **Pendiente:** trasladar toda la lógica de interacción a ViewModels separados para un MVVM completo.

## Novedades de la actualización: mapa, códigos QR y diseño
1. Inicia como **GenCont / 123**; en Gestión de contenidos crea un lugar con nombre, descripción y coordenadas válidas. Al guardar aparece su QR.
2. También puedes tocar «Generar / mostrar QR» junto a los puntos ya registrados. El contenido QR permanece asociado a su lugar (no cambies el payload al compartirlo).
3. En otro teléfono o mostrando el QR impreso, inicia como un **jugador**, abre **Mapa de Santiago → Escanear código QR desde el mapa** y escanea el código.
4. La primera lectura válida de ese punto otorga hasta 10 puntos. Si escaneas **el mismo código con el mismo perfil** otra vez, se muestra **+0 puntos**. Otro jugador puede obtener sus propios puntos una vez.
5. Las descripciones ampliadas de los cuatro puntos de demostración se actualizarán al iniciar la app sin borrar los descubrimientos existentes. Las descripciones personalizadas no se sobrescriben.
6. El QR generado se muestra dentro de la app. La opción «Compartir código» comparte el **texto**, no una imagen PNG; para imprimirlo utiliza una captura de la imagen del QR.

## Pruebas manuales sugeridas
1. Registrar un jugador con campos vacíos y verificar errores por campo.
2. Registrar un jugador válido, cerrar la aplicación y comprobar que el perfil persiste.
3. Iniciar sesión con los perfiles iniciales y con un jugador nuevo.
4. Validar campos erróneos en perfil, creación de puntos y videos.
5. Abrir varias pantallas y comprobar la animación de entrada.
6. Escanear un QR válido dos veces con el mismo perfil y comprobar +10 (o hasta el límite) primero, +0 después. Comprobar que diferentes usuarios mantienen sus avances separados.
7. Probar permisos de cámara y ubicación, incluidos los casos de rechazo.
8. Comprobar funcionamiento en el teléfono físico.

## Limitaciones conocidas
- El mapa utiliza OpenStreetMap dentro de la aplicación, con calles y marcadores; no incluye navegación GPS paso a paso.
- La selfie se captura, pero **no** se valida automáticamente rostro y QR ni se entregan los 100 puntos extra sin verificación.
- Las notificaciones son locales, no push remotas.
- La gestión administrativa y de contenidos es parcial. El creador genera QR para los puntos guardados localmente; no existe sincronización entre celulares sin servidor/backend.
- Las cuentas iniciales con contraseña `123` son para demostración, no producción.
- No se ha certificado la compilación de las mejoras en todos los dispositivos; probar en Android Studio antes de cada commit.

## Control de versiones y entrega
Mantener commits auténticos que describan cambios realmente implementados y comprobados. No alterar el repositorio después del plazo de entrega indicado por el docente. Completar la planificación en Trello o equivalente con tareas y evidencias reales.


## Mapa interactivo (OpenStreetMap)

- Mapa real dentro de la aplicación, con calles, gestos de desplazamiento y zoom. Usa la librería `org.osmdroid:osmdroid-android:6.1.20`.
- El creador y el administrador eligen el lugar tocando el mapa (sin introducir coordenadas manuales); éstas se guardan internamente en Room.
- Selecciona un marcador para leer la descripción y entrar al punto turístico.
- Requiere conexión a Internet para cargar mosaicos nuevos, sujetos a disponibilidad y política de uso de OpenStreetMap. No utiliza Google Maps.
- El escaneo QR de un lugar sigue otorgando puntos solo una vez **por perfil** y conserva la protección en Room.


## Evaluación Parcial 4 — Etapa 01: API externa

Se integra [Open-Meteo](https://open-meteo.com/en/docs) mediante Retrofit 2.11.0 y Gson en `data/remote`, con una pantalla de **Clima de Santiago** desde el panel del jugador. Se muestran temperatura, humedad, viento, fecha/hora y descripción; hay un estado de error y un botón para reintentar. El endpoint usado es `GET https://api.open-meteo.com/v1/forecast` con `latitude`, `longitude`, `current` y `timezone`. Se incorporan tres pruebas unitarias iniciales para la traducción de códigos meteorológicos. No constituye el 80% de cobertura exigido. **Pendiente:** Spring Boot, Compose, pruebas adicionales y APK firmado. Consultar `GUIA_EVALUACION_4_ETAPA_01.txt`.


## Evaluación Parcial 4 — Etapa 02
Se añadió `backend/`, microservicio REST Spring Boot independiente con H2 para lugares y registro QR una sola vez por jugador. **El Android aún no está conectado al backend**; ver `backend/README.md` para instalar, probar y conocer limitaciones de seguridad.


## EP4 Etapa 03 — App conectada a Spring Boot
La vista **Lugares del servidor** consulta la API `GET /api/v1/points` con Retrofit. La cuenta Administrador puede usar una interfaz de demostración para crear, editar y eliminar lugares por POST/PUT/DELETE; la autenticación del servidor aún no está implementada. El flujo de QR del jugador sigue funcionando localmente con Room (sin sincronización automática). Dirección inicial del emulador: `http://10.0.2.2:8080/`; para teléfono físico usar IP LAN del PC. HTTP habilitado exclusivamente en `debug`. Ver `GUIA_EVALUACION_4_ETAPA_03.txt`.

## EP4 Etapa 04: migración incremental a Compose
El dashboard de jugador utiliza Jetpack Compose + Material 3. Las demás pantallas conservan la implementación Android View/XML hasta fases posteriores. Ver `GUIA_EVALUACION_4_ETAPA_04.txt`.


## EP4 Etapa 05: pruebas
Se agregaron pruebas JVM en Android (`app/src/test`) y pruebas de integración y reporte JaCoCo en backend (`backend/src/test`, `mvn clean verify`). **La cobertura mínima del 80% todavía debe comprobarse con mediciones**, especialmente para Android. Consultar `GUIA_EVALUACION_4_ETAPA_05.txt`.

## EP4 Etapa 06: firma y documentación
La guía `docs/GUIA_APK_FIRMADO_EP4.md` explica cómo generar una versión release firmada usando Android Studio y una llave privada creada por el estudiante. El archivo `.jks` y el APK de release **no están incluidos ni generados** en esta distribución.

Para la entrega, utilizar `docs/PLAN_PRUEBAS_EP4.md` y `docs/REGISTRO_ENTREGA_EP4.md`, completando solamente evidencias verificadas. Tener en cuenta que el proyecto sigue con migración parcial a Jetpack Compose y que la conexión a backend por HTTP solo se permite en debug.


## Etapa complementaria: tres microservicios Spring Boot independientes

Se incluyen `microservices/usuarios-service` (8081), `microservices/contenido-service` (8082) y `microservices/fotografias-service` (8083). Ver `microservices/README.md` y `GUIA_EP4_TRES_MICROSERVICIOS.txt`. **No están integrados todavía en las pantallas Android**; los servicios se prueban por separado.


## Arquitectura EP4: Eureka y Gateway (Etapa 01)

Se incorporan Eureka (8761), API Gateway (8090), un servicio basico de puntajes (8084) y otro de notificaciones (8085). Consulte `GUIA_ETAPA_01_EUREKA_GATEWAY.md`. Kafka y la conexion del Android al gateway estan pendientes.

## Etapa 04 Kafka
Consultar [GUIA_ETAPA_04_KAFKA.md](GUIA_ETAPA_04_KAFKA.md).


---

# Guía de ejecución completa — Android, Motorola y Spring Boot (EP4)

> Esta guía utiliza Windows PowerShell y la carpeta de trabajo local `C:\Users\groge\Downloads\AprendoIAJugandoSantiago-Git`. Si descargas el proyecto en otro computador, reemplaza esa ruta por la carpeta donde lo guardaste. **No se necesita Spring Boot para abrir las pantallas locales de Android; sí para las funciones que consultan el servidor.**

## 1. Requisitos previos

- Android Studio con Android SDK y `platform-tools` (ADB).
- Java 21 o una versión compatible con el `pom.xml` de los servicios; comprobar con `java -version`.
- Apache Maven instalado y accesible desde PowerShell; comprobar con `mvn -version`. **Este proyecto no contiene un `mvnw.cmd` dentro de `microservices/api-gateway`; si `mvn` no se reconoce, debes instalar/configurar Maven antes de seguir**. También se pueden ejecutar los servicios desde un IDE Java que tenga soporte Maven.
- Docker Desktop, **solo si se van a utilizar las funcionalidades que dependen de Kafka**.
- Motorola Moto G71 5G con depuración USB activada, cable de datos y autorización ADB aceptada.

### 1.1. Abrir el proyecto en Android Studio

1. Abrir Android Studio y seleccionar **Open**.
2. Elegir la carpeta raíz `C:\Users\groge\Downloads\AprendoIAJugandoSantiago-Git` (donde está `settings.gradle.kts`).
3. Pulsar **Sync Project with Gradle Files** si aparece el mensaje de que Gradle ha cambiado.
4. Seleccionar la configuración **app** y el teléfono `moto g71 5G` en la barra superior.
5. Presionar **Run (▶)** para instalar y ejecutar la app; si la instalación falla, seguir el apartado 2.3.

### 1.2. Compilar la aplicación

En PowerShell:

```powershell
cd C:\Users\groge\Downloads\AprendoIAJugandoSantiago-Git
.\gradlew.bat :app:assembleDebug
```

`BUILD SUCCESSFUL` confirma que se generó correctamente la compilación Debug. La APK resultante de prueba normalmente está en `app\build\outputs\apk\debug\app-debug.apk`.

## 2. Conectar y ejecutar en Motorola por USB

### 2.1. Comprobar ADB

Desbloquear el Motorola, conectarlo por cable, activar **Opciones de desarrollador → Depuración USB** y aceptar la ventana de autorización cuando aparezca.

```powershell
$adb = "$env:LOCALAPPDATA\Android\Sdk\platform-tools\adb.exe"
& $adb devices
```

Debe mostrar algo como `ZY22FXQC6S    device`. Si aparece `unauthorized`, autorizar la conexión desde el teléfono. Si no reconoce `adb`, usar **la ruta completa anterior**, no el comando `adb` a secas.

### 2.2. Instalar desde PowerShell

```powershell
cd C:\Users\groge\Downloads\AprendoIAJugandoSantiago-Git
.\gradlew.bat :app:installDebug
```

Si termina en `BUILD SUCCESSFUL`, abrir la aplicación desde el Motorola o presionar **Run** en Android Studio.

### 2.3. Error `INSTALL_FAILED_UPDATE_INCOMPATIBLE`

Este error ocurre cuando existe una APK con el mismo identificador `cl.triskeledu.aprendoia` pero **firmada con una clave distinta** (por ejemplo, Release frente a Debug). **No es un problema de cable ni de Spring Boot**.

**Advertencia:** desinstalar puede borrar usuarios, descubrimientos y otros datos locales de Room. Respaldar antes si son importantes. Solo si se acepta perder esos datos y se necesita sustituir la instalación por Debug:

```powershell
& "$env:LOCALAPPDATA\Android\Sdk\platform-tools\adb.exe" uninstall cl.triskeledu.aprendoia
.\gradlew.bat :app:installDebug
```

No ejecutar el comando de desinstalación como primera medida si se necesita conservar la información de la app.

## 3. Iniciar Spring Boot, Eureka, Kafka y los microservicios

**Cada `mvn spring-boot:run` ocupa su propia ventana de PowerShell**: mantenerla abierta mientras se utiliza el servicio. La ruta raíz del proyecto es `C:\Users\groge\Downloads\AprendoIAJugandoSantiago-Git`.

### 3.1. Comprobar Maven y Java

```powershell
java -version
mvn -version
```

Si `mvn` dice que «no se reconoce», instalar Apache Maven y agregar su carpeta `bin` al `PATH` de Windows. Cerrar y abrir PowerShell para verificar nuevamente; **`mvnw.cmd` no se puede ejecutar si ese archivo no está presente**. Para descargar Maven y consultar su instalación: https://maven.apache.org/download.cgi

### 3.2. Arranque recomendado

**Opcional: Kafka primero**, si se usan puntajes/notificaciones con mensajería. Abrir Docker Desktop y, en una terminal:

```powershell
cd C:\Users\groge\Downloads\AprendoIAJugandoSantiago-Git\microservices\kafka
docker compose up -d
```

**Ventana 1 — Eureka (8761):**

```powershell
cd C:\Users\groge\Downloads\AprendoIAJugandoSantiago-Git\microservices\eureka-server
mvn spring-boot:run
```

Comprobar en el navegador del PC: http://127.0.0.1:8761/

**Ventana 2 — Backend principal de lugares (8080):**

```powershell
cd C:\Users\groge\Downloads\AprendoIAJugandoSantiago-Git\backend
mvn spring-boot:run
```

**Ventana 3 — Usuarios (8081):**

```powershell
cd C:\Users\groge\Downloads\AprendoIAJugandoSantiago-Git\microservices\usuarios-service
mvn spring-boot:run
```

**Ventana 4 — Contenido (8082):**

```powershell
cd C:\Users\groge\Downloads\AprendoIAJugandoSantiago-Git\microservices\contenido-service
mvn spring-boot:run
```

**Ventana 5 — Fotografías (8083):**

```powershell
cd C:\Users\groge\Downloads\AprendoIAJugandoSantiago-Git\microservices\fotografias-service
mvn spring-boot:run
```

**Ventana 6 — Puntajes (8084):**

```powershell
cd C:\Users\groge\Downloads\AprendoIAJugandoSantiago-Git\microservices\puntajes-service
mvn spring-boot:run
```

**Ventana 7 — Notificaciones (8085):**

```powershell
cd C:\Users\groge\Downloads\AprendoIAJugandoSantiago-Git\microservices\notificaciones-service
mvn spring-boot:run
```

**Ventana 8 — API Gateway (8090):** iniciarlo después de Eureka y de los servicios que se utilizarán.

```powershell
cd C:\Users\groge\Downloads\AprendoIAJugandoSantiago-Git\microservices\api-gateway
mvn spring-boot:run
```

> Los puertos son los configurados en los archivos `application.properties` del proyecto. El Gateway está configurado con `server.address=127.0.0.1`; por ello no se accede directamente a ese puerto desde la IP Wi-Fi del computador sin cambiar la configuración. **Para el teléfono por USB, usar ADB Reverse**.

### 3.3. Verificar que los servidores estén escuchando

Abrir una nueva terminal de PowerShell:

```powershell
$puertos = [ordered]@{
    'Eureka' = 8761
    'Backend lugares' = 8080
    'Usuarios' = 8081
    'Contenido' = 8082
    'Fotografias' = 8083
    'Puntajes' = 8084
    'Notificaciones' = 8085
    'API Gateway' = 8090
}
foreach ($nombre in $puertos.Keys) {
    $puerto = $puertos[$nombre]
    $activo = Test-NetConnection 127.0.0.1 -Port $puerto -InformationLevel Quiet -WarningAction SilentlyContinue
    Write-Host "$nombre (puerto $puerto): $(if ($activo) {'ENCENDIDO'} else {'APAGADO'})"
}
```

`ENCENDIDO` significa que **alguien escucha en el puerto**. Para comprobar una ruta real del backend de lugares, probar:

```powershell
curl.exe -i --max-time 10 http://127.0.0.1:8090/api/v1/points
```

La consulta requiere que Eureka, el backend de lugares y el API Gateway estén funcionando. Una respuesta `200` con JSON confirma el funcionamiento del endpoint; una respuesta `503` suele indicar que el Gateway no logra llegar al servicio de destino.

## 4. Conectar el Motorola con Spring Boot mediante ADB Reverse

Con el celular conectado por USB y detectado con `device`, ejecutar:

```powershell
$adb = "$env:LOCALAPPDATA\Android\Sdk\platform-tools\adb.exe"
& $adb devices
& $adb reverse tcp:8090 tcp:8090
& $adb reverse --list
```

El comando `reverse` redirige el puerto **8090 del teléfono** al puerto **8090 del computador** a través del cable USB. La lista debe incluir `tcp:8090 tcp:8090`.

En la app, ingresar a **Gestionar lugares con Spring Boot** y utilizar esta URL base de Retrofit:

```text
http://127.0.0.1:8090/
```

Pulsar **Conectar / Actualizar** para consultar los lugares. **No usar `http://10.0.2.2:8090/` en el Motorola físico:** esa dirección especial es para el emulador de Android Studio. Al desconectar y reconectar el cable es posible que se deba ejecutar otra vez `adb reverse tcp:8090 tcp:8090`.

### 4.1. Demostrar error de conexión en la presentación

1. Confirmar que se muestran los lugares mientras el Gateway funciona.
2. Ir a **la terminal del API Gateway** y presionar **Ctrl + C** para detenerlo (no desconectar el teléfono).
3. Verificar `Test-NetConnection 127.0.0.1 -Port 8090`; debería indicar `False` si no hay otro servicio en ese puerto.
4. En el Motorola, pulsar **Actualizar / Conectar** para mostrar el manejo de error de conexión.
5. Volver a iniciar `mvn spring-boot:run` en `microservices\api-gateway` y actualizar nuevamente la pantalla.

Para **eliminar solo la redirección USB**, sin apagar Spring Boot:

```powershell
& "$env:LOCALAPPDATA\Android\Sdk\platform-tools\adb.exe" reverse --remove tcp:8090
```

## 5. ¿Dónde está Retrofit en el proyecto?

Desde la raíz del proyecto, abrir las carpetas en este orden:

`app` → `src` → `main` → `java` → `cl` → `triskeledu` → `aprendoia` → `data` → `remote`.

```text
app/src/main/java/cl/triskeledu/aprendoia/data/remote/
├── BackendApi.kt
└── BackendRepository.kt
```

- **`BackendApi.kt`**: define los endpoints REST para lugares, puntajes, notificaciones y fotografías (`GET`, `POST`, `PUT`, `DELETE` y carga de imágenes).
- **`BackendRepository.kt`**: crea/configura el cliente Retrofit, guarda la dirección del servidor y ejecuta las solicitudes.
- **`app/build.gradle.kts`**: declara las dependencias:

```kotlin
implementation("com.squareup.retrofit2:retrofit:2.11.0")
implementation("com.squareup.retrofit2:converter-gson:2.11.0")
```

> Las líneas `implementation(...)` son código de Gradle Kotlin DSL; **no son comandos para escribir en PowerShell**.

Para abrir la carpeta directamente:

```powershell
explorer ".\app\src\main\java\cl\triskeledu\aprendoia\data\remote"
```

## 6. ¿Dónde está la APK Release firmada?

Desde la raíz, abrir `app` → `release` → `app-release.apk`.

```text
app/release/app-release.apk
```

Para comprobar su existencia:

```powershell
Test-Path ".\app\release\app-release.apk"
```

Para comprobar criptográficamente la firma, usar el `apksigner.bat` del SDK:

```powershell
$apk = ".\app\release\app-release.apk"
$apksigner = Get-ChildItem "$env:LOCALAPPDATA\Android\Sdk\build-tools" -Filter apksigner.bat -Recurse |
    Sort-Object FullName -Descending | Select-Object -First 1 -ExpandProperty FullName
& $apksigner verify --verbose $apk
```

En la verificación realizada durante EP4 se obtuvo `Verified using v2 scheme ... true` y `Number of signers: 1`. Esto valida la firma de **esa APK**. Comprobar que el archivo corresponda a la última versión de código antes de entregarlo; `assembleDebug` **no regenera ni actualiza** la APK Release firmada.

**Aviso de entrega:** si `app-release.apk` no está incluido en el repositorio (por ejemplo, por `.gitignore`), adjuntarlo por separado en la entrega.

## 7. Errores frecuentes y solución

| Mensaje o síntoma | Causa probable | Acción recomendada |
|---|---|---|
| `adb` no se reconoce | ADB no está en `PATH` | Usar `& "$env:LOCALAPPDATA\Android\Sdk\platform-tools\adb.exe" devices` |
| `unauthorized` al ejecutar `adb devices` | Autorización USB pendiente | Desbloquear Motorola y aceptar la autorización |
| `INSTALL_FAILED_UPDATE_INCOMPATIBLE` | Firmas Debug y Release diferentes | Respaldar datos; solo si se acepta perderlos, desinstalar la app anterior e instalar Debug |
| `mvn` no se reconoce | Maven no instalado/configurado | Instalar Apache Maven, configurar `PATH` y comprobar `mvn -version` |
| `mvnw.cmd` no se reconoce | Archivo wrapper inexistente | Usar Maven instalado o soporte Maven del IDE |
| `No se pudo conectar con Spring Boot` | Gateway apagado o ADB Reverse inactivo | Iniciar Gateway, verificar puerto 8090, ejecutar `adb reverse tcp:8090 tcp:8090` |
| Gateway responde pero no carga lugares (`503`) | Backend o Eureka apagados/no registrados | Encender Eureka y `backend`, esperar registro y probar `/api/v1/points` |
| Botón Run de Android Studio deshabilitado | Gradle sin sincronizar o configuración inválida | **Sync Project with Gradle Files**; revisar configuración `app` |

## 8. Apagar los servicios al finalizar

- Presionar **Ctrl + C** en cada ventana PowerShell donde corre `mvn spring-boot:run`.
- Si se inició Kafka con Docker Compose, detenerlo sin eliminar datos con:

```powershell
cd C:\Users\groge\Downloads\AprendoIAJugandoSantiago-Git\microservices\kafka
docker compose stop
```

- Desconectar el Motorola **no elimina** la app ni los datos de Room, pero puede requerir reactivar ADB Reverse al conectarlo de nuevo.
