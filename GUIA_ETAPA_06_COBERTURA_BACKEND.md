# Etapa 06 — Pruebas HTTP para cobertura del backend

## Objetivo

Incrementar la cobertura de instrucciones del **backend principal** (punto de partida informado en el equipo del estudiante: 77 %, y 75 % en ramas) al menos hasta el 80 %, sin modificar el comportamiento funcional de la aplicación.

## Cambios incluidos

Se añadió `backend/src/test/java/cl/triskeledu/aprendoia/backend/ControllerHttpCoverageTest.java` con **9 pruebas de integración HTTP** de controladores Spring MVC usando MockMvc.

Casos: listado de puntos, detalle y 404, edición y eliminación, creación con estado 201, validación de campos y error 400, QR duplicado y error 409, actualización con QR duplicado y error 409, escaneo repetido y consulta de historial, escaneo de QR desconocido y petición inválida.

El test usa **H2 en memoria**, configurado por `backend/src/test/resources/application.properties`. No modifica las fotografías, los QR ni los datos H2 locales del usuario.

## Cómo comprobar el resultado en Windows PowerShell

1. Abre Android Studio con `C:\Users\groge\Downloads\AprendoIAJugandoSantiago-Git`.
2. En una terminal nueva:

```powershell
cd C:\Users\groge\Downloads\AprendoIAJugandoSantiago-Git\backend
& "C:\Maven\apache-maven-3.10.1\bin\mvn.cmd" clean verify
```

3. Si aparece `BUILD SUCCESS`, abre el informe:

```powershell
Start-Process ".\target\site\jacoco\index.html"
```

4. Comprueba la fila **Total**, columna **Cov.** correspondiente a instrucciones. El objetivo es **80 % o más**. Anota también la cobertura de ramas. Si no llega, conserva el informe y envía una captura de las filas por paquete para reforzar nuevas pruebas.

**Importante:** no confundir el porcentaje de pruebas aprobadas con el porcentaje de líneas/instrucciones cubiertas. Este informe corresponde solamente al backend principal; los microservicios y Android necesitan sus propios informes si la evaluación exige cobertura global.

## Verificación del ZIP

El paquete incluye el proyecto completo de la Etapa 5 más las pruebas nuevas y esta guía. No incluye `.git` ni `local.properties`: conserva ambos en tu copia local y no reemplaces ni elimines tu carpeta de repositorio. Los archivos temporales de compilación y las bases de datos locales no están incluidos.

Esta versión no se ha ejecutado con Maven en el entorno de elaboración; se debe validar con el comando anterior en el computador donde ya están instaladas las dependencias. No hagas un nuevo commit hasta comprobar resultados y confirmar que el profesor permite commits adicionales.
