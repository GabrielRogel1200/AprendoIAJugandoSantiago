# Tres microservicios independientes - EP4

Estos servicios se añaden al **backend original (8080)**. Cada uno tiene `pom.xml`, aplicación Spring Boot, base H2, endpoints REST y tests.

| Servicio | Puerto | Endpoint | Función |
|---|---:|---|---|
| Usuarios | 8081 | `/api/v1/users` | CRUD de perfiles académicos, sin contraseñas |
| Contenido | 8082 | `/api/v1/content` | CRUD de actividades, videos y lecturas |
| Fotografías | 8083 | `/api/v1/photos` | Subida multipart, consulta y eliminación de imágenes demo |

Ejecutar **cada uno en su terminal** desde su carpeta con `mvn test` y `mvn spring-boot:run`. Ver detalles en `GUIA_EP4_TRES_MICROSERVICIOS.txt`.

**Alcance:** son servicios backend independientes. Todavía no están conectados a las pantallas Android existentes. No hay autenticación entre servicios; usarlos solamente en localhost para demostración académica. La selfie de Android todavía NO se sube a este microservicio de forma automática. Para datos reales hace falta autenticación, autorización y controles de privacidad. No exponer el almacenamiento a Internet.
