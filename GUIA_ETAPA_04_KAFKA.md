# ETAPA 04 - Kafka real entre Puntajes y Notificaciones

## Qué contiene este ZIP
Proyecto Android completo, backend original, Eureka, Gateway y 6 microservicios. El único cambio del flujo de notificaciones es que Android ya NO hace POST directamente después de registrar un QR. Ahora:

Android -> Gateway 8090 -> Puntajes 8084 (crea puntaje + evento pendiente en la misma transacción H2) -> Kafka 9092 -> Notificaciones 8085 (consume y guarda). La consulta GET de Android a Notificaciones sigue por el Gateway.

## Requisitos
- JDK 17+ y Maven instalados (igual que antes).
- Docker Desktop con Docker Compose **iniciado** en Windows 11 para levantar Kafka.
- Puerto local 9092 libre.
- Sigue usando `adb reverse tcp:8090 tcp:8090` y en Android `http://127.0.0.1:8090/`.

## 1. Instalar/encender Docker Desktop
Si Docker Desktop no está instalado, instálalo desde https://www.docker.com/products/docker-desktop/ y habilita WSL2 cuando se solicite. Puede requerir reiniciar Windows. Si no puedes instalarlo, no sigas con los comandos de Kafka: lo demás puede arrancar sin Kafka, pero no enviará notificaciones nuevas.

## 2. Encender Kafka (PowerShell desde raíz del repositorio)
```
cd C:\Users\groge\Downloads\AprendoIAJugandoSantiago-Git\microservices\kafka
docker compose up -d
docker compose ps
```
Debe aparecer el contenedor `aprendoia-kafka` ejecutándose. Si no, revisa `docker compose logs --tail=80 kafka`.

## 3. IMPORTANTE: reiniciar los servicios para cargar el código nuevo
- Cierra con Ctrl+C puntajes-service y notificaciones-service viejos (los que estaban abiertos desde antes de reemplazar el ZIP).
- Mantén Eureka, API Gateway, backend y los demás servicios si están funcionando.
- Ejecuta en nuevas terminales, cada una en su directorio:
```
cd C:\Users\groge\Downloads\AprendoIAJugandoSantiago-Git\microservices\puntajes-service
& "C:\Maven\apache-maven-3.10.1\bin\mvn.cmd" clean test
& "C:\Maven\apache-maven-3.10.1\bin\mvn.cmd" spring-boot:run
```
```
cd C:\Users\groge\Downloads\AprendoIAJugandoSantiago-Git\microservices\notificaciones-service
& "C:\Maven\apache-maven-3.10.1\bin\mvn.cmd" clean test
& "C:\Maven\apache-maven-3.10.1\bin\mvn.cmd" spring-boot:run
```
Se necesitan dos terminales abiertas: una para Puntajes y otra para Notificaciones. Si falla Maven, guarda el error y no hagas commit.

## 4. Compilar y ejecutar Android
Android Studio: File > Sync Project with Gradle Files, Build > Assemble Project, luego Run con el Motorola. Configuración del backend en el Motorola: `http://127.0.0.1:8090/` y ejecutar `adb reverse tcp:8090 tcp:8090`.

## 5. Prueba REAL (importante: QR NUEVO)
Ya hay 2 QR del usuario 3 sincronizados. Volver a pulsar Sincronizar debe devolver `0 nuevos, 2 existentes, 0 fallidos` y NO generar notificaciones nuevas. Para probar Kafka, usa un QR no registrado en el backend, por ejemplo `TRISKEL-PARQUE-FORESTAL` (si existe en la app) o crea un usuario de prueba con otro ID. El primer registro crea un evento; Puntajes lo publica; Notificaciones lo consume automáticamente.

Verifica:
- `http://localhost:8090/api/v1/scores/3` contiene el nuevo punto.
- `http://localhost:8090/api/v1/notifications/3` tiene UNA notificación para ese evento.
- Volver a sincronizar no duplica puntaje ni aviso.
- Logs de Puntajes: `Kafka: QR publicado`.
- Logs de Notificaciones: `Kafka: notificación creada`.

## 6. Resistencia a caídas
Si Kafka está apagado, Puntajes sigue registrando QR y guarda un evento pendiente en H2. Cuando Kafka vuelva, el publicador reintenta enviarlo; el consumidor evita notificaciones duplicadas mediante `eventId`. El mensaje del cliente de sincronización confirma el puntaje, NO la entrega inmediata de la notificación Kafka.

Nota: las fotos se siguen guardando en el microservicio de Fotografías, sin cambios. El ZIP NO incluye datos H2 ni claves privadas ni `target`/`build`.

## 7. No hagas commit hasta comprobar
Primero confirma Maven `BUILD SUCCESS` en Puntajes y Notificaciones, Android `BUILD SUCCESSFUL` y Kafka en ejecución. Verifica con QR nuevo antes del siguiente commit.
