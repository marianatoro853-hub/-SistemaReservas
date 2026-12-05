# Arquitectura de Módulos, Paquetes y Frameworks por Capa

**Proyecto:** Sistema de Gestión de Reservas – Escuela Gastronómica SENA Risaralda  
**Evidencia:** `GA7-220501096-AA4-EV03`

---

## 1. Frameworks Seleccionados por Capa de la Aplicación

La aplicación implementa una arquitectura desacoplada **Cliente–Servidor (SPA + API REST)** con separación explícita de responsabilidades en cada capa:

| Capa | Nivel | Framework / Librería | Versión | Función en el Proyecto |
| :--- | :--- | :--- | :--- | :--- |
| **Presentación** | Frontend | React | `^18.2.0` | Construcción de vistas reactivas basadas en componentes |
| **Diseño UI** | Frontend | Material UI (`@mui/material`, `@mui/icons-material`, Emotion) | `^5.15.11` | Sistema de diseño institucional SENA, grillas responsivas y diálogos |
| **Enrutamiento SPA** | Frontend | React Router DOM | `^6.22.0` | Navegación sin recarga entre `/`, `/reservar`, `/mis-reservas`, `/menu` y `/admin` |
| **Cliente HTTP** | Frontend | Axios | `^1.6.7` | Peticiones REST hacia `/api/*` e interceptor unificado de errores |
| **Empaquetador** | Frontend | Vite (`@vitejs/plugin-react`) | `^5.1.4` | Servidor de desarrollo con HMR y proxy `/api` → `:8080` |
| **Exposición Web / REST** | Backend | Spring Boot Starter Web | `3.3.5` | Controladores `@RestController`, serialización JSON (Jackson) y Tomcat embebido |
| **Validación de Entrada** | Backend | Spring Boot Starter Validation (Jakarta Bean Validation) | `3.3.5` | Reglas `@NotBlank`, `@Pattern`, `@FutureOrPresent`, `@Min`, `@Max`, `@Email` en DTOs |
| **Lógica de Negocio** | Backend | Spring Framework (`@Service`, `@Transactional`) + Lombok | `3.3.5` | Reglas de negocio de reservas, catálogos y carta; reducción de boilerplate |
| **Persistencia / ORM** | Backend | Spring Data JPA + Hibernate | `3.3.5` | Interfaces `JpaRepository`, consultas derivadas y migración automática (`ddl-auto=update`) |
| **Motor de Datos** | Datos | MySQL 8 (`mysql-connector-j`) | `8.x` | Persistencia relacional de tablas `reservas`, `mesas`, `turnos` y `platos` |

---

## 2. División del Código Fuente por Módulos y Paquetes

### 2.1 Backend (`backend/src/main/java/co/edu/sena/reservas`)

El código Java se organiza primero por **módulo de negocio** (`reservas`, `catalogo`, `carta`, `configuracion`) y dentro de cada módulo por **capa arquitectónica**:

```text
co.edu.sena.reservas
├── ReservasSenaApplication.java              # Punto de entrada @SpringBootApplication
├── reservas/                                 # MÓDULO 1: Gestión de Reservas
│   ├── controller/
│   │   └── ReservaController.java            # Endpoints REST /api/reservas
│   ├── dto/
│   │   ├── ReservaRequestDTO.java            # Datos de entrada validados
│   │   └── ReservaResponseDTO.java           # Datos de salida enriquecidos
│   ├── model/
│   │   ├── Reserva.java                      # Entidad JPA tabla "reservas"
│   │   └── EstadoReserva.java                # Enum: CONFIRMADA, CANCELADA, COMPLETADA, NO_ASISTIO
│   ├── repository/
│   │   └── ReservaRepository.java            # Consultas JPA y verificación de disponibilidad
│   └── service/
│       └── ReservaService.java               # Reglas de negocio (fecha, capacidad, conflicto, cancelación, check-in)
├── catalogo/                                 # MÓDULO 2: Catálogo de Mesas y Turnos
│   ├── controller/
│   │   ├── MesaController.java               # GET /api/mesas
│   │   └── TurnoController.java              # GET /api/turnos
│   ├── dto/
│   │   ├── MesaDTO.java
│   │   └── TurnoDTO.java
│   ├── model/
│   │   ├── Mesa.java                         # Entidad JPA tabla "mesas"
│   │   └── Turno.java                        # Entidad JPA tabla "turnos"
│   ├── repository/
│   │   ├── MesaRepository.java
│   │   └── TurnoRepository.java
│   └── service/
│       ├── MesaService.java
│       └── TurnoService.java
├── carta/                                    # MÓDULO 3: Carta Gastronómica
│   ├── controller/
│   │   └── PlatoController.java              # CRUD /api/platos y toggle de disponibilidad
│   ├── dto/
│   │   └── PlatoDTO.java
│   ├── model/
│   │   └── Plato.java                        # Entidad JPA tabla "platos"
│   ├── repository/
│   │   └── PlatoRepository.java
│   └── service/
│       └── PlatoService.java
└── configuracion/                            # MÓDULO 4: Configuración y Excepciones
    ├── config/
    │   ├── CorsConfig.java                   # Política CORS global
    │   └── DataInitializer.java              # Datos semilla al primer arranque
    └── exception/
        ├── GlobalExceptionHandler.java       # @RestControllerAdvice centralizado
        ├── ReservaException.java             # Errores de regla de negocio (HTTP 400)
        └── ResourceNotFoundException.java    # Recursos inexistentes (HTTP 404)
```

### 2.2 Frontend (`frontend/src`)

El código React se divide por **responsabilidad funcional** en paquetes fáciles de mantener:

```text
frontend/src/
├── main.jsx                   # Arranque React, BrowserRouter y ThemeProvider MUI
├── App.jsx                    # Definición de rutas SPA
├── theme.js                   # Paleta institucional SENA y estilos globales MUI
├── constants/
│   └── index.js               # Estados visuales de reserva (ESTADOS_RESERVA)
├── hooks/
│   └── useSnackbar.js         # Hook reutilizable para notificaciones Toast
├── components/                # Componentes UI reutilizables
│   ├── Layout.jsx             # Estructura general (Navbar + contenido + Footer)
│   ├── Navbar.jsx             # Barra de navegación superior y drawer móvil
│   ├── SenaLogo.jsx           # Logotipo vectorial SENA
│   ├── ReservaCard.jsx        # Tarjeta de reserva con PDF, WhatsApp, Calendar y cancelación
│   ├── LoadingSpinner.jsx     # Indicador de carga
│   └── SnackbarAlert.jsx      # Alerta flotante
├── pages/                     # Módulos / Vistas principales de la aplicación
│   ├── PanelCliente.jsx       # Inicio: estado operativo en vivo y platos destacados
│   ├── CrearReserva.jsx       # Creación de reserva con croquis interactivo de mesas
│   ├── MisReservas.jsx        # Consulta por teléfono, paginación y cancelación
│   ├── MenuDiario.jsx         # Carta gastronómica filtrada por categorías
│   └── AdminReservas.jsx      # Panel administrativo RBAC (4 roles), aforo, reportes y carta
├── services/                  # Capa de acceso a API REST y respaldo local/mock
│   ├── api.js                 # Instancia Axios e interceptor de errores
│   ├── reservaService.js      # Consumo de /api/reservas
│   ├── mesaService.js         # Consumo de /api/mesas
│   ├── turnoService.js        # Consumo de /api/turnos
│   ├── menuService.js         # Gestión de carta gastronómica (localStorage + datos iniciales)
│   ├── authService.js         # Control de acceso por roles (RBAC) en panel administrativo
│   └── mockData.js            # Datos simulados y configuración de cupos diarios
└── utils/                     # Utilidades especializadas
    ├── pdfReportGenerator.js  # Generación de comprobantes y reportes oficiales PDF
    ├── excelExport.js         # Exportación a CSV compatible con Microsoft Excel
    └── integraciones.js       # Enlaces de confirmación para WhatsApp y Google Calendar
```

---

## 3. Contrato de Endpoints REST del Backend

| Módulo | Método | Ruta | Descripción |
| :--- | :--- | :--- | :--- |
| **Reservas** | `GET` | `/api/reservas?page=0&size=10&clienteTelefono=...` | Lista reservas paginadas con filtro opcional por teléfono |
| **Reservas** | `POST` | `/api/reservas` | Crea una nueva reserva validando reglas de negocio |
| **Reservas** | `PATCH` / `PUT` | `/api/reservas/{id}/cancelar` | Cancela una reserva activa |
| **Reservas** | `PATCH` | `/api/reservas/{id}/completar` | Registra check-in (`COMPLETADA`) |
| **Reservas** | `GET` | `/api/reservas/mesas-ocupadas?fecha=YYYY-MM-DD&turnoId=1` | Retorna los IDs de mesas ocupadas |
| **Catálogo** | `GET` | `/api/mesas` | Lista las 8 mesas ordenadas por número |
| **Catálogo** | `GET` | `/api/turnos` | Lista los 3 turnos ordenados por hora de inicio |
| **Carta** | `GET` | `/api/platos` | Lista los platos registrados en base de datos |
| **Carta** | `POST` | `/api/platos` | Crea un nuevo plato |
| **Carta** | `PUT` | `/api/platos/{id}` | Actualiza información o precio de un plato |
| **Carta** | `PATCH` | `/api/platos/{id}/disponibilidad` | Alterna disponibilidad de un plato |
| **Carta** | `DELETE` | `/api/platos/{id}` | Elimina un plato de la carta |
