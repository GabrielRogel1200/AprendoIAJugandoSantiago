# Arquitectura de la Etapa 01

- Registro de descubrimiento: **Eureka** puerto 8761.
- Entrada de API: **Spring Cloud Gateway** puerto 8090 con rutas `lb://` y Eureka.
- Seis servicios de negocio independientes: backend existente, usuarios, contenido, fotografias, puntajes y notificaciones.
- Cada servicio usa sus datos separados (H2 en disco); solo los nuevos servicios puntajes y notificaciones contienen funcionalidades basicas en esta etapa.
- El cliente Android aun consulta el backend original. Migracion al Gateway queda para la etapa siguiente.
- No hay Kafka en esta etapa, ni autentificacion entre servicios.

El proyecto esta orientado a demostracion educativa local; no es una solucion segura para produccion.
