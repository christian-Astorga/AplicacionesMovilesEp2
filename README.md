
# VITAIROS-M — Aplicación Móvil de Bienestar Emocional

**Actualización SQLite · 03/12/2026**

## 1. Información del proyecto

- Institución: Duoc UC
- Asignatura: Desarrollo de Aplicaciones Móviles
- Código: DSY1105
- Evaluaciones: EP4 y EP5
- Proyecto: VITAIROS-M

## 2. Integrantes y contribuciones

| Integrante | Contribuciones |
|---|---|
| Christian Astorga | Desarrollo Android, Kotlin, Jetpack Compose, Room, Retrofit, integración y verificación de microservicios, pruebas unitarias, cobertura y generación del APK firmado. |
| Benjamín Leiva | Responsable de la preparación y presentación del video pitch,pruebas unitarias, cobertura y generación del APK firmado.
## 3. Descripción

VITAIROS-M es una aplicación móvil de bienestar emocional que permite registrar estados de ánimo, consultar profesionales, gestionar citas y acceder a herramientas de orientación emocional.

Es un proyecto académico de demostración y no sustituye la atención médica o psicológica profesional.

## 4. Tecnologías utilizadas

### Aplicación móvil

- Kotlin
- Jetpack Compose
- Material Design 3
- MVVM
- Room
- Retrofit
- OkHttp
- Gson
- Kotlin Coroutines
- StateFlow

### Backend

- Java
- Spring Boot
- Maven
- API REST
- Spring Data JPA
- SQLite (Xerial JDBC y Hibernate SQLiteDialect)

### Testing

- JUnit 4
- MockK
- Kotlin Coroutines Test
- Kover 0.9.1

## 5. Funcionalidades

- Registro e inicio de sesión.
- Autenticación local con hash SHA-256.
- Roles de usuario y profesional.
- PIN de privacidad.
- Registro emocional con estado de ánimo, energía, categorías, etiquetas y notas.
- CRUD completo de check-ins emocionales.
- Exploración de profesionales.
- Solicitud, consulta, reprogramación y eliminación de citas.
- Chat orientativo y protocolo de crisis.
- Acceso a recursos nativos: cámara, galería, llamadas y SMS.
- Frases de bienestar obtenidas desde ZenQuotes API.
- Sincronización entre Spring Boot y Room.

## 6. Arquitectura

La aplicación utiliza el patrón MVVM.

Flujo principal de información:

Jetpack Compose → ViewModel → Repository → Retrofit → Spring Boot → SQLite

Room funciona como almacenamiento local y caché.

Spring Boot actúa como fuente de verdad para los check-ins y las citas.

## 7. Microservicios

| Microservicio | Puerto | Base de datos |
|---|---:|---|
| checkin-service | 8081 | `checkindb.sqlite` |
| appointment-service | 8082 | `appointmentdb.sqlite` |
| professional-service | 8083 | `professionaldb.sqlite` |

Cada microservicio funciona de manera independiente y dispone de su propia base de datos SQLite.

## 8. Endpoints REST

### Check-in Service — Puerto 8081

| Método | Endpoint | Descripción |
|---|---|---|
| GET | /api/checkins | Listar registros |
| GET | /api/checkins/user/{userId} | Consultar registros por usuario |
| POST | /api/checkins | Crear registro |
| PUT | /api/checkins/{id} | Actualizar registro |
| DELETE | /api/checkins/{id} | Eliminar registro |

### Appointment Service — Puerto 8082

| Método | Endpoint | Descripción |
|---|---|---|
| GET | /api/appointments/user/{userId} | Consultar citas |
| POST | /api/appointments | Crear cita |
| PUT | /api/appointments/{id} | Actualizar o reprogramar cita |
| DELETE | /api/appointments/{id} | Eliminar cita |

### Professional Service — Puerto 8083

| Método | Endpoint | Descripción |
|---|---|---|
| GET | /api/professionals | Consultar profesionales disponibles |

## 9. API externa

Se utiliza ZenQuotes API mediante Retrofit.

GET https://zenquotes.io/api/random

La aplicación obtiene una frase y su autor para mostrarlos en la pantalla de inicio.

El consumo se comprobó mediante Network Inspector en la versión anterior (HTTP 200 y JSON). El 03/12/2026 se verificó de nuevo la integración visual: el botón actualizó la frase y el autor. No se repitió la captura de Network Inspector en esta versión.

![Frase antes](docs/evidencias/zenquotes-1.png) ![Frase después](docs/evidencias/zenquotes-2.png)

## 10. Requisitos de ejecución

- Android Studio.
- Android SDK 35.
- JDK compatible con el proyecto.
- Apache Maven.
- Emulador Android API 26 o superior.
- Conexión a Internet para la API externa.

Entorno utilizado durante la verificación:

- Java 21.0.11.
- Maven 3.9.16.
- Gradle 8.13.
- Emulador Pixel 7 Pro con Android 15.

## 11. Ejecutar los microservicios

Abrir tres terminales independientes desde la raíz del proyecto.

### Terminal 1

```powershell
cd microservices/checkin-service
mvn spring-boot:run
```

### Terminal 2

```powershell
cd microservices/appointment-service
mvn spring-boot:run
```

### Terminal 3

```powershell
cd microservices/professional-service
mvn spring-boot:run
```

Mantener las tres terminales abiertas durante la ejecución de la aplicación.

Java y Maven deben estar correctamente configurados en PATH.

## 12. Bases de datos SQLite

Cada servicio crea su archivo SQLite en su propia carpeta al arrancar. Se usa Xerial SQLite JDBC 3.46.1.0, Hibernate community dialects, `org.sqlite.JDBC`, `org.hibernate.community.dialect.SQLiteDialect`, `ddl-auto=update` y pool máximo de 1 conexión. Los archivos son: `checkindb.sqlite`, `appointmentdb.sqlite` o `professionaldb.sqlite`. No existe consola H2 ni usuario o contraseña SQLite. Para inspeccionar los datos, abrir el archivo con DB Browser for SQLite y ejecutar `SELECT * FROM CHECKINS;`, `SELECT * FROM APPOINTMENTS;` o `SELECT * FROM PROFESSIONALS;` según corresponda.

Los archivos H2 anteriores no se convierten automáticamente. Esta versión inicia bases nuevas y conserva la inicialización de profesionales demo.

## 13. Ejecutar la aplicación Android

1. Abrir la carpeta raíz en Android Studio.
2. Esperar la sincronización de Gradle.
3. Iniciar los tres microservicios.
4. Seleccionar un emulador Android.
5. Presionar Run.
6. Iniciar sesión con una cuenta demo.
7. Presionar sincronizar desde la pantalla de inicio.

El emulador utiliza 10.0.2.2 para conectarse al computador anfitrión.

Para utilizar un dispositivo físico se requiere configurar la IP local del servidor y permitir la conexión de red correspondiente.

## 14. Credenciales de demostración

### Usuario

- Correo: demo@vitairos.cl
- Contraseña: demo1234

### Profesional

- Correo: pro@vitairos.cl
- Contraseña: demo1234

Estas cuentas utilizan datos ficticios para fines académicos.

## 15. Pruebas unitarias

Ejecutar desde la raíz del proyecto:

```powershell
.\gradlew.bat testDebugUnitTest
```

### Resultados verificados

Fecha: 03/12/2026.

| Indicador | Resultado |
|---|---:|
| Pruebas ejecutadas | 38 |
| Pruebas exitosas | 38 |
| Pruebas fallidas | 0 |
| Pruebas ignoradas | 0 |
| Tasa de éxito | 100% |
| Duración | 16,125 segundos |

### Distribución de pruebas

| Clase | Pruebas |
|---|---:|
| AuthViewModelTest | 13 |
| VitairosRepositoryTest | 13 |
| DomainTest | 5 |
| UtilsTest | 3 |
| ViewModelTest | 3 |
| ExampleUnitTest | 1 |
| Total | 38 |

Las pruebas evalúan validaciones, autenticación, registro, gestión de sesiones, operaciones CRUD, sincronización y manejo de errores.

Informe HTML:

app/build/reports/tests/testDebugUnitTest/index.html

## 16. Cobertura de código

Generar el informe:

```powershell
.\gradlew.bat koverHtmlReport
```

Verificar el mínimo exigido:

```powershell
.\gradlew.bat koverVerify
```

### Resultados obtenidos

| Métrica | Cobertura |
|---|---:|
| Clases | 75,7% |
| Métodos | 68,7% |
| Ramas | 71,9% |
| Líneas | 81,3% |
| Instrucciones | 80,9% |

### Cobertura de líneas por componente

| Componente | Cobertura |
|---|---:|
| Repository | 93,4% |
| Domain | 100% |
| ViewModels | 78% |
| Utils | 36,8% |

La cobertura inicial de líneas fue de 60,7%.

Después de incorporar nuevas pruebas de autenticación, aumentó a 81,3%, equivalente a una mejora de 20,6 puntos porcentuales.

El informe actualizado muestra 308 de 379 líneas cubiertas (81,3%), por encima del mínimo del 80%. Ejecutar `koverVerify` para comprobar el umbral automáticamente; la salida de esa tarea en la nueva versión no fue compartida.

La cobertura corresponde a las clases de lógica de negocio incluidas en los filtros de Kover, no a la totalidad de la interfaz ni al backend Spring Boot.

Informe:

app/build/reports/kover/html/index.html

## 17. APK firmado (03/12/2026)

La migración del backend no exige cambiar la clave de firma Android. Se reutilizó el JKS original del proyecto.

1. Copiar el almacén original `vitairos-release.jks` a `app/` por un canal privado.
2. Configurar las contraseñas de firma en la terminal PowerShell, sin escribirlas en el repositorio:

## Evidencia del APK firmado y JKS

APK Release firmado digitalmente utilizando
la llave original del proyecto VITAIROS-M.

![APK firmado y JKS](docs/evidencias/apk-jks.png)
```powershell
$env:VITAIROS_STORE_PASS = [System.Net.NetworkCredential]::new("", (Read-Host "Contraseña del JKS" -AsSecureString)).Password
$env:VITAIROS_KEY_PASS = $env:VITAIROS_STORE_PASS
.\gradlew.bat assembleRelease --no-daemon
```

3. Verificar `app/build/outputs/apk/release/app-release.apk` con apksigner (ajustar ruta SDK si corresponde):

```powershell
& "$env:LOCALAPPDATA\Android\Sdk\build-tools\35.0.0\apksigner.bat" verify --verbose --print-certs ".\app\build\outputs\apk\release\app-release.apk"
Remove-Item Env:VITAIROS_STORE_PASS, Env:VITAIROS_KEY_PASS -ErrorAction SilentlyContinue
```

Firma configurada en `app/build.gradle.kts`, `signingConfigs`, alias `vitairos`. La clave privada y sus credenciales no se publican en GitHub. La entrega privada de la llave requiere aceptación del docente conforme a la rúbrica.

![Compilación Release exitosa](docs/evidencias/apk-compilacion.png)

| Indicador | Resultado comunicado por el estudiante |
|---|---|
| Compilación | BUILD SUCCESSFUL, 2 min 3 s |
| Firma | Verifies; APK Signature Scheme v2: true |
| Firmantes | 1 |
| Certificado | CN=VitairosM, OU=DuocUC, O=DSY1105, L=Valparaiso, ST=Valparaiso, C=CL |
| Clave | RSA 2048 bits |
| SHA-256 del certificado | `84a9a74a4ea24e9c8d2a3b9a5886a1a071b0e4d77bd3991406458467f835a554` |
| APK en entrega | VITAIROS-M-release.apk · 11.789.623 bytes |
| JKS en entrega | vitairos-release.jks · 2.748 bytes |

La huella coincide con la firma de la versión anterior. La instalación y prueba funcional del APK Release está pendiente; la compilación y firma no equivalen a una prueba de instalación.

**Captura requerida por la rúbrica:** añadir `docs/evidencias/apk-jks-entrega.png` tras capturar ambos archivos en la carpeta `entrega`. La salida textual compartida confirma su presencia, pero no sustituye esa captura. No mostrar contraseñas.

## 18. Validación funcional actualizada

Comprobaciones efectuadas por el estudiante el 03/12/2026 en su equipo Windows:

| Comprobación | Resultado |
|---|---|
| Tres servicios Spring Boot | Iniciados en 8081, 8082, 8083 |
| SQLite | Tres archivos de 8192 bytes al inicio |
| Profesionales | Cuatro perfiles demo en tabla y endpoint |
| Check-ins | Crear, consultar, editar y eliminar desde Android; cambios en SQLite |
| Citas | Crear, consultar, reprogramar y eliminar; cambios en SQLite |
| Persistencia | Check-in conservado tras reiniciar servicio 8081 |
| ZenQuotes | Frase y autor cambiaron en Inicio |
| Pruebas unitarias Android | 38 exitosas, 0 fallos, 0 ignoradas |
| Cobertura de lógica Android | 81,3% de líneas, 80,9% de instrucciones |
| APK Release | Compilado, copiado y firma verificada |
| Prueba de instalación Release | Pendiente |
| Revisión exhaustiva de todas las pantallas y recursos nativos | No repetida tras la migración |

Estas verificaciones no implican cobertura de pruebas unitarias del backend. Las bases SQLite se inicializaron desde cero: no se migraron los datos históricos de H2. La persistencia tras reinicio se probó específicamente en check-ins.

### Evidencia de profesionales

![Profesionales en SQLite](docs/evidencias/profesionales.png)
![Endpoint de profesionales](docs/evidencias/endpoint-profesionales.png)

### CRUD de check-ins

![Creación](docs/evidencias/checkin-crear.png)
![Edición](docs/evidencias/checkin-editar.png)
![Eliminación](docs/evidencias/checkin-eliminar.png)

### CRUD de citas

![Creación](docs/evidencias/cita-crear.png)
![Reprogramación](docs/evidencias/cita-reprogramar.png)
![Eliminación](docs/evidencias/cita-eliminar.png)

### Persistencia tras reiniciar check-ins

![Antes](docs/evidencias/persistencia-antes.png)
![Reinicio con conexión SQLite](docs/evidencias/persistencia-reinicio.png)
![Después](docs/evidencias/persistencia-despues.png)

### Resultados de pruebas

![38 pruebas](docs/evidencias/pruebas.png)
![Cobertura del 81,3%](docs/evidencias/cobertura.png)

## 19. GitHub y colaboración

Repositorio existente: https://github.com/christian-Astorga/AplicacionesMovilesEp2

La entrega anterior se integró en `main`; el código de SQLite actualmente se está verificando localmente. Esta actualización de documentación no ha realizado commits ni publicaciones remotas. La rúbrica EP4 advierte que los cambios fuera del plazo pueden generar nota 1.0. Solicitar confirmación explícita del docente antes de publicar la nueva versión y acordar el canal privado para el JKS.

No se acredita evidencia de Trello ni commits técnicos de ambos integrantes con la información disponible. Adjuntar evidencia real si existe. Benjamín Leiva es responsable del video pitch; no se confirma su publicación. No inventar tareas, fechas, contribuciones ni enlaces.

## 20. Entrega conforme a EP4

La rúbrica EP4 (páginas 3–6) exige código fuente Android y de microservicios, README con integrantes, funcionalidades, endpoints, pasos de ejecución y captura APK/JKS, ejecutable firmado, llave, configuración, evidencia de GitHub y Trello y entrega por AVA.

La presentación actualizada se incluye en `docs/VITAIROS-M_Presentacion_SQLite.pptx` como apoyo adicional. La rúbrica EP4 no exige explícitamente un PowerPoint.

El script `Preparar_Entrega_SQLite.ps1` (si se extrae el paquete de actualización completo en la raíz del proyecto local) crea un ZIP privado con el código fuente real de esa carpeta, el APK Release, el JKS, la documentación y los informes HTML disponibles. No publica ni modifica GitHub. Los archivos `.sqlite`, credenciales, compilaciones y llaves se excluyen del ZIP de código fuente; la llave se copia por separado en el ZIP privado final.

Antes de entregar: comprobar instalación de Release; guardar la captura actual APK/JKS; adjuntar planificación y commits reales; confirmar pitch, autorización docente para actualización, canal de entrega grupal AVA y activación individual (nombre, apellido, equipo y proyecto). Ver `CHECKLIST_ENTREGA_EP4.txt`.

## 21. Conclusión

VITAIROS-M conserva su arquitectura MVVM, aplicación Android, integración por Retrofit, API externa y firma digital. Los tres microservicios ahora persisten en SQLite; las pruebas de CRUD y de reinicio de check-ins se completaron satisfactoriamente. Se mantuvieron las 38 pruebas unitarias exitosas y la cobertura de líneas del 81,3% en la lógica Android evaluada. La entrega académica completa queda sujeta a los elementos pendientes identificados anteriormente.
