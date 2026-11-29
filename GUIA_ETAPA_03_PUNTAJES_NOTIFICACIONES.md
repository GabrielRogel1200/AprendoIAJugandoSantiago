# EP4 — Etapa 03: sincronización QR, puntajes y notificaciones

## Cambios incluidos

- Se conserva la versión funcional de selfie → Gateway → fotografias-service, probada anteriormente.
- Android utiliza el Gateway configurado y registra un QR mediante `POST /api/v1/scores/scan`.
- El microservicio Puntajes impide duplicados por `(playerId, pointCode)`.
- Si el puntaje es nuevo en backend, Android intenta crear la notificación remota mediante `POST /api/v1/notifications`.
- Pantalla «Mi puntaje y progreso»: muestra **por separado** total local Room y puntos QR remotos, permite sincronizar los descubrimientos existentes y actualizar los datos.
- Pantalla «Notificaciones»: consulta el microservicio y distingue lo local de lo remoto.
- Con el servidor desconectado, se conserva la información Room y se muestra un error recuperable: no se inventan datos del backend.

## Pruebas recomendadas

1. Con todos los servicios UP, mantener USB y ejecutar `adb reverse tcp:8090 tcp:8090`.
2. Confirmar URL en «Lugares del servidor REST»: `http://127.0.0.1:8090/`.
3. Build > Assemble Project, Run en Motorola (no borrar datos existentes).
4. Abrir «Puntaje y progreso» > «Sincronizar mis QR descubiertos con el backend».
5. Consultar `http://localhost:8090/api/v1/scores/3` sustituyendo 3 por el ID del usuario.
6. Abrir «Notificaciones» y verificar el listado; comprobar `http://localhost:8090/api/v1/notifications/3`.
7. Repetir sincronización: no se deben añadir puntajes duplicados.
8. Apagar puntajes-service y comprobar el aviso recuperable; reiniciarlo y actualizar.

## Limitaciones actuales

- La sincronización se inicia con el QR o con el botón; **no es una cola automática persistente en segundo plano**.
- El backend registra puntajes QR en su propia base. El historial local Room no se modifica automáticamente.
- La notificación se crea tras la confirmación de registro del QR, con peticiones HTTP separadas. **Kafka aún no está implementado** y se trabajará en la siguiente etapa.
- Los usuarios del microservicio y los usuarios locales Room todavía no tienen un flujo centralizado de autenticación.
- La validación automática de cara y QR en selfie NO está implementada; no hay bonificación automática de 100 puntos.
- Con H2 basado en archivos, revisa backups y cierre correcto antes de modificar rutas o servicios.

## Git

Conservar `.git` del clon; no incluir `*.mv.db`, `target/`, `*.jks` ni `*.keystore`. Verificar `git status` y las condiciones del plazo de la evaluación antes de hacer commit.
