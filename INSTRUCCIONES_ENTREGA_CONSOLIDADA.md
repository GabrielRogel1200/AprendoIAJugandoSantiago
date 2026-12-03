# Proyecto consolidado para copiar y pegar — EP4

Este paquete se reconstruyó a partir de la versión completa del proyecto y los ZIP de pruebas compartidos en esta conversación. **No se extrajo directamente de tu carpeta local actual**, y no se ha ejecutado Gradle con el Motorola desde aquí. Por ello, verifica que no haya modificaciones locales más recientes antes de reemplazar.

## Instalación segura

1. Conserva una copia de respaldo de `C:\Users\groge\Downloads\AprendoIAJugandoSantiago-Git`.
2. Extrae este ZIP. Abre `AprendoIAJugandoSantiago-Git` dentro del ZIP y copia SU CONTENIDO a la carpeta local del mismo nombre. Acepta combinar/reemplazar archivos de código.
3. **Nunca borres tu carpeta `.git`**, ni las carpetas `data/` con H2, ni el archivo JKS de firma. El ZIP no incluye esas bases, `.git` ni claves privadas.
4. Pegar el ZIP encima no elimina automáticamente archivos sobrantes del destino. Eso es intencional para no perder información local.
5. Verifica la configuración de `app/build.gradle.kts` y sincroniza Gradle.

## Verificación Android

En PowerShell desde la raíz del repositorio:

```powershell
.\gradlew.bat :app:testDebugUnitTest
.\gradlew.bat :app:createDebugAndroidTestCoverageReport
```

Para el segundo comando, conecta el Motorola mediante USB, habilita depuración y comprueba `adb devices`.

```powershell
Start-Process ".\app\build\reports\tests\testDebugUnitTest\index.html"
Start-Process ".\app\build\reports\androidTests\connected\debug\index.html"
Start-Process ".\app\build\reports\coverage\androidTest\debug\connected\index.html"
```

El último resultado JaCoCo instrumentado confirmado en la conversación era **71,25 %**. Este ZIP **no asegura 80 %**; sólo un nuevo informe posterior a una ejecución exitosa permite afirmarlo. Los reportes de pruebas JVM e instrumentadas son distintos y no se suman manualmente.

## Mostrar la API y la firma

- Retrofit: `app/src/main/java/cl/triskeledu/aprendoia/data/remote/BackendApi.kt` y `BackendRepository.kt`; dependencia Retrofit en `app/build.gradle.kts`.
- APK release firmada: en el equipo del estudiante, `app/release/app-release.apk`; la última firma fue validada usando `apksigner verify --verbose`, pero ese APK local puede ser anterior a los últimos cambios. **No se incluye en este ZIP reconstruido.** Volver a generar la APK firmada con la clave original JKS y comprobar fecha/firma si se necesita distribuir la versión actual.
- JaCoCo backend principal (97 %, según comprobación previa) es distinto del JaCoCo Android.

El ZIP no contiene un proyecto Git nuevo; está pensado para copiar archivos dentro del clon Git existente. No hagas nuevos commits fuera del plazo indicado por el docente.
