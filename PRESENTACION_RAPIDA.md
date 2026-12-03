# Aprendo IA Jugando en Santiago — Presentación rápida

## Qué mostrar
1. Iniciar Docker Desktop y Kafka: `cd microservices/kafka` y `docker compose up -d`.
2. Iniciar Eureka (`microservices/eureka-server`, puerto 8761) antes de los demás procesos Spring Boot.
3. Iniciar API Gateway (`microservices/api-gateway`, 8090), backend (`backend`, 8080), y los servicios usuarios (8081), contenido (8082), fotografías (8083), puntajes (8084) y notificaciones (8085) mediante `mvn spring-boot:run` dentro de cada carpeta.
4. Comprobar en http://localhost:8761 las instancias `UP`.
5. Para Motorola conectado por USB: `adb reverse tcp:8090 tcp:8090`, y configurar la app con `http://127.0.0.1:8090/`.
6. Demostrar QR, colección y puntos locales, selfies subidas al backend, y notificación Kafka.
7. Revisar endpoints en http://localhost:8090/api/v1/points , /api/v1/photos , /api/v1/scores/3 y /api/v1/notifications/3.

## Evidencia de pruebas
- Backend principal: desde `backend`, ejecutar `mvn clean verify`; luego abrir `target/site/jacoco/index.html` (último informe confirmado en el equipo: 97 % instrucciones y 87 % ramas).
- Android instrumentadas: desde la raíz, `./gradlew.bat connectedDebugAndroidTest`; revisar `app/build/reports/androidTests/connected/debug/index.html` (último resultado: 7/7).
- Comprobar manejo de error desconectando únicamente el Gateway y usando la pantalla REST; Room debe conservar los descubrimientos.

## Cuidados
- No eliminar la carpeta `.git` de tu clon de GitHub ni las bases H2 locales.
- Este ZIP contiene código fuente y configuración; **no** incluye tu APK firmada ni tu clave JKS privada. Verifica la firma y la última APK en tu equipo antes de entregar.
- Kafka se detiene sin eliminar datos usando `docker compose stop` dentro de `microservices/kafka`.
- No hacer commits después del plazo académico si está prohibido.
