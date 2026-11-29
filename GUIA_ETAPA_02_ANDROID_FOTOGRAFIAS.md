# Etapa 02 — Android hacia API Gateway y subida real de selfies

Este proyecto contiene el código Android y todos los servicios de la etapa anterior. Copia **el contenido** de `AprendoIAJugandoSantiago-main` dentro de tu copia Git `AprendoIAJugandoSantiago-Git` y acepta reemplazar. **No borres ni reemplaces `.git`**. No pegues encima datos H2 de un servicio en ejecución.

## Comprobación en el Motorola

1. Inicia Eureka 8761, Gateway 8090, Backend 8080 y Fotografías 8083 desde la carpeta Git. Los otros microservicios pueden continuar ejecutándose.
2. Conecta el Motorola con depuración USB y ejecuta en PowerShell:

   `& "$env:LOCALAPPDATA\Android\Sdk\platform-tools\adb.exe" -s ZY22FXQC6S reverse tcp:8090 tcp:8090`

3. Abre el proyecto nuevo en Android Studio y compila e instala la variante **debug** (`Run app` en el dispositivo). La variante debug permite HTTP local; la variante release requiere HTTPS, así que no uses la release para este ensayo sin configurar transporte seguro.
4. En el panel del servidor, confirma dirección `http://127.0.0.1:8090/` y comprueba los cuatro lugares.
5. Entra como jugador, abre un punto turístico, selecciona Selfie y toma una foto. Debe aparecer una confirmación `Foto guardada en el backend. ID: ...`. Este flujo usa la cámara de vista previa; la imagen enviada puede tener resolución reducida.
6. Verifica desde Chrome del ordenador `http://localhost:8090/api/v1/photos` (debe aparecer un registro JSON con `usuarioId`, `puntoId`, `filename`, `bytes`). El servicio también admite GET `/api/v1/photos/{id}/file` para descargarla.
7. Si se desconecta el backend, la foto podrá conservarse en el teléfono y aparecerá un mensaje de fallo de subida. No hay todavía reintento automático ni sincronización garantizada: no afirmes que llegó al servidor si falla.

### Alcance y pendientes

- El endpoint ya existente de fotografías recibe `multipart/form-data` con archivo JPEG y dos parámetros (`usuarioId`, `puntoId`). La respuesta incluye el ID almacenado.
- Android sigue guardando usuarios, descubrimientos y puntajes del juego en Room. Esta etapa **no sincroniza automáticamente** esos registros con los servicios nuevos.
- La subida no equivale a validación facial ni comprobación del QR; **no** se asignan automáticamente 100 puntos.
- Aún faltan Kafka, pruebas instrumentadas en celular, cobertura de código y seguridad/autenticación del backend.
- Antes de hacer commits, verificar las fechas límites de la evaluación y ejecutar las pruebas del proyecto.
