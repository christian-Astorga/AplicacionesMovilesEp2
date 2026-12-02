
# VITAIROS-M — Aplicación Móvil de Bienestar Emocional

## 1. Información del proyecto

- Institución: Duoc UC
- Asignatura: Desarrollo de Aplicaciones Móviles
- Código: DSY1105
- Evaluaciones: EP4 y EP5
- Proyecto: VITAIROS-M

## 2. Integrantes y contribuciones

| Integrante | Contribuciones |
|---|---|
| Christian Astorga | Desarrollo Android, Kotlin, Jetpack Compose, Room, Retrofit, integración y verificación de microservicios, generación del APK firmado. |
| Benjamín Leiva | Preparación y presentación del video pitch del proyecto, pruebas unitarias y CRUD. | 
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
- H2 Database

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

Jetpack Compose → ViewModel → Repository → Retrofit → Spring Boot → H2

Room funciona como almacenamiento local y caché.

Spring Boot actúa como fuente de verdad para los check-ins y las citas.

## 7. Microservicios

| Microservicio | Puerto | Base de datos |
|---|---:|---|
| checkin-service | 8081 | checkindb |
| appointment-service | 8082 | appointmentdb |
| professional-service | 8083 | professionaldb |

Cada microservicio funciona de manera independiente y dispone de su propia base de datos H2.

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

El consumo fue comprobado mediante Network Inspector de Android Studio, obteniendo una respuesta HTTP 200 con contenido JSON.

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

## 12. Consolas de bases de datos

| Servicio | Consola H2 |
|---|---|
| Check-ins | http://localhost:8081/h2-console |
| Citas | http://localhost:8082/h2-console |
| Profesionales | http://localhost:8083/h2-console |

Configuración:

- Driver: org.h2.Driver
- Usuario: sa
- Contraseña: vacía

URLs JDBC correspondientes:

- jdbc:h2:file:./data/checkindb
- jdbc:h2:file:./data/appointmentdb
- jdbc:h2:file:./data/professionaldb

Consultas de comprobación:

```sql
SELECT * FROM CHECKINS;
SELECT * FROM APPOINTMENTS;
SELECT * FROM PROFESSIONALS;
```

Ejecutar cada consulta en su base de datos correspondiente.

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

Fecha: 01/12/2026.

| Indicador | Resultado |
|---|---:|
| Pruebas ejecutadas | 38 |
| Pruebas exitosas | 38 |
| Pruebas fallidas | 0 |
| Pruebas ignoradas | 0 |
| Tasa de éxito | 100% |
| Duración | 10,169 segundos |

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

La ejecución de koverVerify finalizó con BUILD SUCCESSFUL, cumpliendo el mínimo configurado del 80%.

La cobertura corresponde a las clases de lógica de negocio incluidas en los filtros de Kover, no a la totalidad de la interfaz ni al backend Spring Boot.

Informe:

app/build/reports/kover/html/index.html

## 17. APK firmado
### Evidencia del APK firmado y almacén JKS
<img width="1075" height="766" alt="image" src="https://github.com/user-attachments/assets/62c2c3ec-a22c-4870-b7f8-35d8b3046b34" />


Generar el APK Release:

```powershell
.\gradlew.bat assembleRelease
```

Ruta de generación:

app/build/outputs/apk/release/app-release.apk

### Resultados de firma

| Indicador | Resultado |
|---|---|
| Compilación Release | Exitosa |
| Firma digital | Verificada |
| Esquema de firma | APK Signature Scheme v2 |
| Número de firmantes | 1 |
| Algoritmo | RSA |
| Tamaño de clave | 2048 bits |
| Certificado | VitairosM |
| Alias | vitairos |
| Vencimiento | 18/04/2054 |

La firma fue comprobada mediante apksigner y el certificado del almacén JKS mediante keytool.

### Configuración de firma

El proyecto utiliza signingConfigs dentro de app/build.gradle.kts.

El archivo JKS y las credenciales de firma deben mantenerse fuera del repositorio público y entregarse por un medio privado autorizado.

Variables de entorno para las contraseñas:

- VITAIROS_STORE_PASS
- VITAIROS_KEY_PASS

Para generar el APK firmado se necesita disponer del almacén de claves correspondiente.

## 18. Archivos de entrega

La carpeta de entrega académica contiene:

- VITAIROS-M-release.apk
- vitairos-release.jks
- README.md

El APK y el JKS fueron generados y comprobados el 01/12/2026.

## 19. Verificación funcional

| Funcionalidad | Resultado |
|---|---|
| Inicio de sesión demo | Comprobado |
| Ejecución de tres microservicios | Comprobado |
| Conexión a tres bases H2 | Comprobado |
| Crear check-in | Comprobado |
| Consultar check-in | Comprobado |
| Actualizar check-in | Comprobado |
| Eliminar check-in | Comprobado |
| Crear cita | Comprobado |
| Consultar cita | Comprobado |
| Reprogramar cita | Comprobado |
| Eliminar cita | Comprobado |
| Consultar profesionales | Comprobado |
| Sincronización con backend | Comprobado |
| API externa HTTP 200 | Comprobado |
| Persistencia Room | Comprobado |
| Pruebas unitarias | 38 exitosas |
| Cobertura mínima | Cumplida |
| Generación APK | Comprobada |
| Firma digital APK | Verificada |
| Certificado JKS | Verificado |

## 20. GitHub y trabajo colaborativo

**Repositorio:** https://github.com/christian-Astorga/AplicacionesMovilesEp2

**Rama de entrega EP4-EP5:** https://github.com/christian-Astorga/AplicacionesMovilesEp2/tree/EP4-EP5

El proyecto se encuentra publicado en la rama EP4-EP5, conservando el historial anterior del repositorio.

Commit de integración EP4-EP5:

`7b678461c5a332c2b2b30903818c80c691578c95`

## 21. Video pitch

**Responsable:** Benjamin Leiva.

Benjamin Leiva estará a cargo de preparar, grabar y subir el video pitch del proyecto para su presentación académica.

El enlace del video se incorporará una vez que esté publicado.

## 22. Evidencias

Se incorporarán capturas reales correspondientes a:

- Ejecución de los microservicios.
- Consolas H2.
- Operaciones CRUD.
- API externa mediante Network Inspector.
- Database Inspector de Room.
- Informe de pruebas unitarias.
- Cobertura inicial y final.
- Verificación automática de Kover.
- Generación del APK.
- Verificación de firma digital.
- Certificado JKS.

## 23. Conclusión

VITAIROS-M integra una aplicación Android desarrollada con Kotlin y Jetpack Compose, tres microservicios Spring Boot independientes, persistencia local mediante Room y consumo de una API externa mediante Retrofit.

La aplicación cuenta con operaciones CRUD verificadas, 38 pruebas unitarias exitosas, cobertura de líneas del 81,3% y un APK con firma digital válida.

El proyecto se encuentra publicado en GitHub y contempla la presentación del video pitch como parte de la evaluación académica.
## 24. Conclusión

VITAIROS-M integra una aplicación Android desarrollada con Kotlin y Jetpack Compose, tres microservicios Spring Boot independientes, persistencia local mediante Room y consumo de una API externa mediante Retrofit.

La aplicación cuenta con operaciones CRUD verificadas, 38 pruebas unitarias exitosas, cobertura de líneas del 81,3% y un APK con firma digital válida.


