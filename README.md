# VitalTrack v1.5

VitalTrack es una aplicación Android desarrollada para el monitoreo físico mediante el acelerómetro del dispositivo, la gestión de pacientes y el registro de reportes mediante almacenamiento local y comunicación REST.

## Integrantes

- José Miguel Zambrano Carmona
- Maicol Stevan Alzate Muñoz

## Objetivo del proyecto

Desarrollar una aplicación móvil utilizando la arquitectura MVVM, integrando sensores físicos, persistencia de datos y comunicación con servicios web mediante una interfaz moderna y funcional.

## Funcionalidades

### Monitoreo físico

- Lectura del acelerómetro en tiempo real.
- Visualización de los ejes X, Y y Z en m/s².
- Cálculo de la magnitud de aceleración.
- Gráfica dinámica de las últimas 100 muestras.
- Controles para pausar y limpiar las gráficas.
- Liberación automática del sensor al cambiar de pestaña o minimizar la aplicación.

### Gestión de pacientes

- Registro de pacientes mediante un formulario.
- Almacenamiento persistente con Room y SQLite.
- Consulta reactiva de pacientes mediante Flow.
- Eliminación de registros.
- Actualización automática de la interfaz.

### Reportes en red

- Creación y almacenamiento local de reportes.
- Solicitudes GET y POST mediante Retrofit.
- Comunicación con la API JSONPlaceholder.
- Manejo de estados de carga, éxito y error.
- Almacenamiento local sin conexión a internet.
- Consulta y eliminación de reportes locales.

## Tecnologías utilizadas

| Tecnología | Aplicación |
|---|---|
| Kotlin | Lenguaje de programación |
| Jetpack Compose | Interfaz gráfica |
| Material 3 | Diseño visual |
| MVVM | Arquitectura de software |
| Navigation Compose | Navegación entre pantallas |
| Room y SQLite | Persistencia local |
| Retrofit y Gson | Comunicación REST |
| Coroutines | Operaciones asíncronas |
| Flow y StateFlow | Estados reactivos |
| SensorManager | Gestión del acelerómetro |
| JSONPlaceholder | API REST de pruebas |
| Git y GitHub | Control de versiones |

## Arquitectura MVVM

La aplicación implementa el patrón Model-View-ViewModel, separando la interfaz gráfica, la lógica de presentación y el acceso a los datos.

```mermaid
flowchart TD
    N["AppNavigation"]

    N --> S["SensorScreen"]
    N --> P["PacienteScreen"]
    N --> R["ReporteScreen"]

    SM["Acelerómetro"] --> S

    S <--> SV["SensorViewModel"]
    P <--> PV["PacienteViewModel"]
    R <--> RV["ReporteViewModel"]

    PV <--> PR["PacienteRepository"]
    RV <--> RR["ReporteRepository"]

    PR <--> PD["PacienteDao"]
    RR <--> RD["ReporteDao"]

    PD <--> DB[("Room / SQLite")]
    RD <--> DB

    RR <--> API["Retrofit / Gson"]
    API <--> WEB["JSONPlaceholder"]

    classDef view fill:#15283B,stroke:#60A5FA,color:#FFFFFF
    classDef vm fill:#164E43,stroke:#43D9A0,color:#FFFFFF
    classDef repo fill:#40351C,stroke:#FBBF24,color:#FFFFFF
    classDef data fill:#243447,stroke:#94A3B8,color:#FFFFFF

    class N,S,P,R view
    class SV,PV,RV vm
    class PR,RR repo
    class SM,PD,RD,DB,API,WEB data
```

### Distribución de responsabilidades

- **View:** presenta la información y recibe las acciones del usuario.
- **ViewModel:** gestiona la lógica de presentación y los estados de la interfaz.
- **Model:** representa las entidades y estructuras de datos.
- **Repository:** coordina el acceso a los datos locales y remotos.
- **Data:** implementa la persistencia mediante Room y la comunicación mediante Retrofit.

## Estructura del proyecto

```text
com.example.vitaltrack/
├── data/
│   └── local/
│       ├── remote/
│       │   ├── ApiService.kt
│       │   └── RetrofitClient.kt
│       ├── repository/
│       │   ├── PacienteRepository.kt
│       │   └── ReporteRepository.kt
│       ├── AppDatabase.kt
│       ├── PacienteDao.kt
│       └── ReporteDao.kt
├── model/
│   ├── PacienteEntity.kt
│   ├── Reporte.kt
│   ├── ReporteEntity.kt
│   └── SensorData.kt
├── navigation/
│   ├── AppNavigation.kt
│   └── Screen.kt
├── ui/
│   └── theme/
├── view/
│   ├── components/
│   │   └── SensorChart.kt
│   ├── PacienteScreen.kt
│   ├── ReporteScreen.kt
│   └── SensorScreen.kt
├── viewmodel/
│   ├── NetworkState.kt
│   ├── PacienteViewModel.kt
│   ├── ReporteViewModel.kt
│   └── SensorViewModel.kt
└── MainActivity.kt
```

## Navegación

La aplicación utiliza NavHost, Scaffold y NavigationBar de Material 3 para integrar tres módulos principales:

- Monitoreo.
- Pacientes.
- Reportes.

La navegación implementa saveState, restoreState y launchSingleTop para conservar los estados y evitar destinos duplicados.

## Evidencias de funcionamiento

### Pantallas principales

| Monitoreo | Pacientes | Reportes |
| :---: | :---: | :---: |
| ![Monitoreo](docs/imagenes/02_monitoreo.png) | ![Pacientes](docs/imagenes/03_pacientes.png) | ![Reportes](docs/imagenes/05_post_exitoso.png) |

### Monitoreo dinámico y comunicación REST

| Acelerómetro | GET exitoso | Error de conexión |
| :---: | :---: | :---: |
| ![Gráfica dinámica](docs/imagenes/01_monitoreo.png) | ![GET exitoso](docs/imagenes/04_get_exitoso.png) | ![Sin conexión](docs/imagenes/06_error_conexion.png) |

### Gestión del ciclo de vida del acelerómetro

Mediante DisposableEffect y la observación del ciclo de vida, el sensor se registra cuando se necesita y se libera cuando deja de utilizarse.

La siguiente evidencia de Logcat demuestra el registro y la liberación del acelerómetro.

![Logcat del acelerómetro](docs/imagenes/07_logcat_sensor.png)

### Comunicación REST y almacenamiento local

La siguiente evidencia demuestra la ejecución de solicitudes GET y POST, junto con el almacenamiento de reportes mediante Room.

![Logcat de Retrofit](docs/imagenes/08_logcat_retrofit.png)

## Pruebas funcionales

| Prueba | Resultado |
|---|---|
| Lectura del acelerómetro | Exitosa |
| Gráficas en tiempo real | Exitosa |
| Registro y liberación del sensor | Exitosa |
| Registro de pacientes | Exitosa |
| Eliminación de pacientes | Exitosa |
| Persistencia de datos | Exitosa |
| GET con internet | 100 reportes recibidos |
| POST con internet | ID remoto 101 |
| GET sin internet | Error controlado |
| POST sin internet | Almacenamiento local exitoso |
| Recuperación de conexión | Exitosa |
| Eliminación de reportes | Exitosa |

## Comunicación con la API

URL base:

https://jsonplaceholder.typicode.com/

| Método | Endpoint | Función |
|---|---|---|
| GET | /posts | Consultar reportes remotos |
| POST | /posts | Enviar un nuevo reporte |

Las solicitudes se ejecutan mediante funciones suspend y corrutinas, evitando bloquear la interfaz gráfica.

Los estados de comunicación se representan mediante una sealed interface denominada NetworkState, que contempla:

- Loading.
- Success.
- Error.

## Instalación y ejecución

### Requisitos

- Android Studio.
- SDK de Android compatible con el proyecto.
- Dispositivo Android o emulador.
- Android API 26 o superior.
- Conexión a internet para las pruebas REST.

### Procedimiento

1. Clonar el repositorio:

```bash
git clone https://github.com/zambrajm05/VitalTrack.git
```

2. Abrir el proyecto en Android Studio.
3. Sincronizar las dependencias de Gradle.
4. Seleccionar un dispositivo o emulador.
5. Ejecutar el módulo app.
6. Utilizar los controles de sensores virtuales del emulador para probar el acelerómetro.

## Control de versiones

El desarrollo del proyecto se organizó mediante Git y GitHub, utilizando mensajes de commit basados en Conventional Commits.

| Versión | Implementación |
|---|---|
| v1.0 | Configuración inicial |
| v1.1 | Arquitectura y navegación |
| v1.2 | Monitoreo del acelerómetro |
| v1.3 | Persistencia local con Room |
| v1.4 | Comunicación REST con Retrofit |
| v1.5 | Integración y documentación |

## Alcance y limitaciones

JSONPlaceholder es una API de pruebas que simula las operaciones POST sin almacenar permanentemente los recursos enviados al servidor.

La persistencia real de los pacientes y reportes se realiza mediante Room y SQLite en el dispositivo.

Los reportes almacenados sin conexión no se sincronizan automáticamente con el servidor.

VitalTrack es un proyecto académico y no constituye un dispositivo médico ni un sistema clínico de producción. Se deben utilizar exclusivamente datos ficticios.

## Conclusiones

VitalTrack integra el monitoreo de sensores, la persistencia local y la comunicación REST dentro de una aplicación Android basada en MVVM.

Las pruebas realizadas permitieron comprobar el funcionamiento de los módulos, la conservación de datos, el manejo de errores de conexión y la gestión adecuada del ciclo de vida del acelerómetro.

---

**VitalTrack v1.5 — Proyecto académico de Ingeniería Electrónica — 2026**