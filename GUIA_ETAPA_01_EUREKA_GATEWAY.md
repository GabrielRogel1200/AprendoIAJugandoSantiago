# Etapa 01 - Eureka, Gateway y seis servicios de negocio

## Importante

Este es un avance de arquitectura, NO la entrega final. Se conserva la app Android y los cuatro proyectos backend de la version anterior. La app Android sigue conectandose al backend original (8080) hasta la etapa de migracion a API Gateway. Kafka aun NO esta implementado. El servicio de puntajes nuevo aun NO reemplaza los QR del backend original.

**No copies el archivo `.git` ni borres datos locales.** Haz una copia de respaldo antes de reemplazar. Si tu repositorio de GitHub tiene cambios posteriores a la version base de este ZIP, compara los archivos antes de sobrescribirlos.

## Puertos

- Eureka: 8761
- Gateway: 8090
- Lugares y descubrimientos (backend): 8080
- Usuarios: 8081
- Contenido: 8082
- Fotografias: 8083
- Puntajes: 8084
- Notificaciones: 8085

Los proyectos se ejecutan por separado, cada uno con su archivo pom.xml. Maven y Java 17+ deben estar instalados.

## Instrucciones (PowerShell en Android Studio)

**1. Abre terminal en la raiz del proyecto y prueba Eureka:**

```powershell
cd microservices/eureka-server
& "C:\Maven\apache-maven-3.10.1\bin\mvn.cmd" test
& "C:\Maven\apache-maven-3.10.1\bin\mvn.cmd" spring-boot:run
```

Mantén esta terminal abierta. Abre http://localhost:8761 para ver el panel de Eureka. La tabla de instancias estara vacia hasta iniciar los servicios.

**2. Abre OTRA terminal y ejecuta el backend existente desde su carpeta:**

```powershell
cd backend
& "C:\Maven\apache-maven-3.10.1\bin\mvn.cmd" spring-boot:run
```

Si ya tienes ese backend ejecutandose, DETEN la instancia anterior primero o no intentes abrir una segunda en el mismo puerto. Espera hasta ver su registro en Eureka. El endpoint directo sigue siendo http://localhost:8080/api/v1/points .

**3. Abre una tercera terminal para el Gateway:**

```powershell
cd microservices/api-gateway
& "C:\Maven\apache-maven-3.10.1\bin\mvn.cmd" spring-boot:run
```

Visita http://localhost:8090/api/v1/points y comprueba que ves los mismos cuatro lugares. Es el test esencial de esta etapa. Si aparece 503, comprueba en Eureka que el backend este registrado con el nombre `APRENDOIA-BACKEND` y que el Gateway tenga Eureka disponible.

**4. Para iniciar otros servicios usa una terminal por servicio** y ejecuta desde las carpetas `microservices/usuarios-service`, `contenido-service`, `fotografias-service`, `puntajes-service`, `notificaciones-service` los comandos `mvn test` y `mvn spring-boot:run` usando la ruta completa de Maven si Windows no reconoce `mvn`.

Prueba: http://localhost:8090/api/v1/users ; http://localhost:8090/api/v1/content ; http://localhost:8090/api/v1/photos . Los endpoints vacios pueden responder `[]` segun su API. `GET /api/v1/scores/{playerId}` y `GET /api/v1/notifications/{recipientId}` funcionan con identificadores de demostracion.

## Etapas posteriores

- Etapa 02: eventos Kafka con productores/consumidores entre servicios, no solamente un broker iniciado.
- Etapa 03: mover la consulta de Android al Gateway y mantener QR/Room funcionales.
- Etapa 04: selfie enviada realmente al servicio de fotos; verificar persistencia luego del reinicio.
- Etapa 05: pruebas instrumentadas Android, unitarias y cobertura real (80% se mide, no se presume).

## Seguridad

Ambiente de demostracion local. No exponer los puertos de los servicios a Internet: estan ligados a 127.0.0.1. No hay autenticacion centralizada aun, ni TLS. No publicar `.jks`, contrasenas o fotografias de personas sin autorizacion. No hacer commits despues del plazo de evaluacion sin permiso del profesor.
