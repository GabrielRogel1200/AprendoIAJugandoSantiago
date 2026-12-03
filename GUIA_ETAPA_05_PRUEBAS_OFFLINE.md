# EP4 — Etapa 05: pruebas sin backend y pruebas instrumentadas

## Cambios incluidos

- Verificación de contraseña vacía sin excepción al iniciar sesión (corrige un fallo antiguo observado en Logcat).
- Las pantallas REST existentes siguen mostrando errores recuperables cuando no está disponible el Gateway; no se incorporan lugares ficticios de respaldo.
- Pruebas **instrumentadas** de Android: respuestas HTTP 200/503 mediante MockWebServer y validación de contraseñas; se ejecutan sobre el dispositivo sin modificar el backend real.
- Se conserva toda la Etapa 04 de Eureka, Gateway, Kafka, fotografías, puntajes y notificaciones.

## Prueba manual con el backend desconectado

1. Con el Motorola conectado por USB y `adb reverse tcp:8090 tcp:8090`, abre **Lugares del servidor REST** y verifica la lista real.
2. Detén solo **API Gateway** con Ctrl+C en su consola. Mantén la app abierta.
3. Presiona **Consultar lugares (GET)**. Debe aparecer **No se pudo conectar al servidor**. No debe mostrarse una lista de lugares inventada ni cerrarse la app.
4. En **Puntaje y progreso** y **Notificaciones**, confirma que se conserva la vista local y se indica que el backend no está disponible.
5. Vuelve a iniciar Gateway desde `microservices/api-gateway` con `mvn spring-boot:run`, y repite GET. Los lugares deben reaparecer.
6. No elimines las bases de datos H2 ni los volúmenes de Kafka durante la prueba.

## Pruebas automatizadas desde la raíz del repositorio

Pruebas unitarias Android:

```powershell
.\gradlew.bat testDebugUnitTest
```

Pruebas instrumentadas **en Motorola** (requiere depuración USB, instalación y conexión ADB):

```powershell
& "$env:LOCALAPPDATA\Android\Sdk\platform-tools\adb.exe" devices
.\gradlew.bat connectedDebugAndroidTest
```

Informes generados por Android Gradle Plugin (al terminar la ejecución):

- `app/build/reports/androidTests/connected/` — instrumentadas en dispositivo.
- `app/build/reports/tests/testDebugUnitTest/` — unitarias JVM.

Pruebas Maven por separado: abrir cada carpeta con `pom.xml` y ejecutar `mvn test`. Alternativamente, ejecutar `PRUEBAS_ETAPA_05.ps1` desde PowerShell para una secuencia de pruebas de backend y Android.

## Qué NO está comprobado todavía

- El ZIP contiene las pruebas, pero debes ejecutarlas en tu notebook para ver si pasan.
- La exigencia de **80% de cobertura global** no se considera cumplida automáticamente. Debemos generar y revisar informes de JaCoCo para todos los servicios y una medición de cobertura Android apropiada.
- Las pruebas instrumentadas con MockWebServer simulan HTTP 200 y 503 en **entorno controlado** y no sustituyen la prueba manual de caída real de Gateway.
- No genera una nueva APK firmada ni modifica el historial Git por sí mismo.
