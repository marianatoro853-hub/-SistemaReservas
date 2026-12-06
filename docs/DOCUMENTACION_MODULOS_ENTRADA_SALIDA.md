# Documentación por Módulo y Componente (Datos de Entrada y Salida)

**Proyecto:** Sistema de Gestión de Reservas – Escuela Gastronómica SENA Risaralda  
**Evidencia:** `AA1-EV02` – Módulos integrados  
**Aprendiz:** Mariana Toro

---

## 1. Módulo de Gestión de Reservas (`reservas`)

### 1.1 Backend (`co.edu.sena.reservas.reservas`)
- **Componentes:** `ReservaController`, `ReservaService`, `ReservaRepository`, `Reserva`, `EstadoReserva`, `ReservaRequestDTO`, `ReservaResponseDTO`.

#### Endpoint `POST /api/reservas` — Crear reserva
- **Datos de Entrada (`ReservaRequestDTO` JSON):**
  | Campo | Tipo | Obligatorio | Reglas de Validación |
  | :--- | :--- | :--- | :--- |
  | `clienteNombre` | `String` | Sí | `@NotBlank`, longitud `2–100` caracteres |
  | `clienteTelefono` | `String` | Sí | `@NotBlank`, patrón `^[0-9]{10}$` (10 dígitos) |
  | `clienteEmail` | `String` | No | `@Email` si se envía |
  | `fecha` | `LocalDate` | Sí | `@NotNull`, `@FutureOrPresent` (`YYYY-MM-DD`, hora `America/Bogota`) |
  | `turnoId` | `Long` | Sí | `@NotNull`, ID existente en `turnos` |
  | `mesaId` | `Long` | Sí | `@NotNull`, ID existente en `mesas` |
  | `comensales` | `Integer` | Sí | `@NotNull`, mínimo `1`, máximo `20` y `<= mesa.capacidad` |
  | `tipoConsumo` | `String` | No | `"En Sitio"` (por defecto) o `"Para Llevar"` |
  | `preferenciaDietaria` | `String` | No | Ej. `"Estándar (Sin restricciones)"`, `"Dieta Vegetariana"`, alergias |
  | `menuSeleccionado` | `String` | No | Nombre del plato elegido de la carta (máx. 150 caracteres) |
  | `observaciones` | `String` | No | `@Size(max = 500)` |

- **Datos de Salida (`ReservaResponseDTO` JSON):**
  - **Éxito (`HTTP 201 Created`):** objeto con `id`, `clienteNombre`, `clienteTelefono`, `clienteEmail`, `fecha`, `turno` (`TurnoDTO`), `mesa` (`MesaDTO`), `comensales`, `tipoConsumo`, `preferenciaDietaria`, `menuSeleccionado`, `observaciones`, `estado` (`"CONFIRMADA"`), `createdAt`, `updatedAt`.
  - **Error de validación (`HTTP 400 Bad Request`):** `{"status": 400, "error": "Validación de Datos", "message": "Existen campos inválidos en la solicitud", "errors": { ... }}`.
  - **Error de regla de negocio (`HTTP 400 Bad Request`):** `{"status": 400, "error": "Regla de Negocio", "message": "..."}` (fecha pasada, capacidad excedida, mesa ya ocupada).
  - **Recurso inexistente (`HTTP 404 Not Found`):** `{"status": 404, "error": "Recurso No Encontrado", "message": "..."}`.

#### Endpoint `GET /api/reservas` — Listar reservas paginadas
- **Entrada (Query Params):** `page` (`0`), `size` (`10`), `clienteTelefono` (opcional).
- **Salida (`HTTP 200 OK`):** objeto `Page<ReservaResponseDTO>` (`content`, `totalElements`, `totalPages`, `number`, `size`).

#### Endpoint `GET /api/reservas/mesas-ocupadas` — Consultar disponibilidad de mesas
- **Entrada (Query Params):** `fecha` (`YYYY-MM-DD`, obligatorio), `turnoId` (`Long`, obligatorio).
- **Salida (`HTTP 200 OK`):** arreglo JSON de IDs de mesas ocupadas (ej. `[1, 3, 5]`).

#### Endpoints `PATCH /api/reservas/{id}/cancelar` (y `PUT`) / `PATCH /api/reservas/{id}/completar`
- **Entrada (Path Variable):** `id` (`Long`, identificador de la reserva).
- **Salida (`HTTP 200 OK`):** `ReservaResponseDTO` con estado actualizado a `CANCELADA` o `COMPLETADA`.
- **Error (`HTTP 400` / `404`):** si la reserva no existe o ya estaba cancelada.

### 1.2 Frontend (`CrearReserva.jsx`, `MisReservas.jsx`, `ReservaCard.jsx`, `reservaService.js`)
- **Entrada de UI:** datos del formulario en `/reservar` (modalidad, datos del comensal, fecha, turno, plato, dieta, mesa en croquis 2D, número de comensales, observaciones y consentimiento de datos) o filtro por teléfono en `/mis-reservas`.
- **Salida de UI:** diálogo de confirmación con código `#SENA-0000X`, enlaces generados para WhatsApp/Google Calendar (`integraciones.js`), tarjeta de reserva con estado visual (`ESTADOS_RESERVA`) y comprobante descargable/imprimible en PDF (`pdfReportGenerator.js`).

---

## 2. Módulo de Catálogo de Mesas y Turnos (`catalogo`)

### 2.1 Backend (`co.edu.sena.reservas.catalogo`)
- **Componentes:** `MesaController`, `TurnoController`, `MesaService`, `TurnoService`, `MesaRepository`, `TurnoRepository`, `Mesa`, `Turno`, `MesaDTO`, `TurnoDTO`.

| Endpoint | Entrada | Salida (`HTTP 200 OK`) |
| :--- | :--- | :--- |
| `GET /api/mesas` | Sin parámetros | `List<MesaDTO>` ordenada por `numero` (`id`, `numero`, `capacidad`, `ubicacion`) |
| `GET /api/turnos` | Sin parámetros | `List<TurnoDTO>` ordenada por `horaInicio` (`id`, `nombre`, `horaInicio`, `horaFin`) |

### 2.2 Frontend (`mesaService.js`, `turnoService.js`)
- **Entrada:** invocación al cargar `CrearReserva.jsx` o `AdminReservas.jsx`.
- **Salida:** listas de mesas para dibujar las 4 zonas del croquis 2D (Terraza Panorámica, Salón Principal, Jardín Interior, Zona VIP) y selector de franjas horarias. En modo `VITE_USE_MOCK=true`, retorna `MOCK_MESAS` y `MOCK_TURNOS`.

---

## 3. Módulo de Carta Gastronómica (`carta`)

### 3.1 Backend (`co.edu.sena.reservas.carta`)
- **Componentes:** `PlatoController`, `PlatoService`, `PlatoRepository`, `Plato`, `PlatoDTO`.

| Endpoint | Entrada | Salida |
| :--- | :--- | :--- |
| `GET /api/platos` | Sin parámetros | `HTTP 200 OK` con `List<PlatoDTO>` (`id`, `nombre`, `categoria`, `descripcion`, `precio`, `disponible`, `badge`, `imagen`) |
| `POST /api/platos` | `PlatoDTO` JSON (`nombre`, `categoria`, `precio > 0`, opcionales `descripcion`, `disponible`, `badge`, `imagen`) | `HTTP 201 Created` con `PlatoDTO` persistido en MySQL |
| `PUT /api/platos/{id}` | Path `id` + `PlatoDTO` JSON validado | `HTTP 200 OK` con `PlatoDTO` actualizado (`404` si no existe) |
| `PATCH /api/platos/{id}/disponibilidad` | Path `id` | `HTTP 200 OK` con `PlatoDTO` alternando `disponible` (`true`/`false`) |
| `DELETE /api/platos/{id}` | Path `id` | `HTTP 204 No Content` (`404` si no existe) |

### 3.2 Frontend (`MenuDiario.jsx`, `PanelCliente.jsx`, `AdminReservas.jsx`, `menuService.js`)
- **Entrada:** categoría seleccionada (`Todos`, `Entradas de Autor`, `Platos Fuertes`, `Repostería & Postres`, `Cafetería & Bebidas`) en `/menu`, o formulario de creación/edición de plato en `/admin`.
- **Salida:** tarjetas de platos con precio formateado en COP (`formatearPrecioCOP`), preselección del plato hacia `/reservar` (`sena_plato_preseleccionado`) y actualización sincronizada contra `/api/platos` (con respaldo automático en `localStorage` cuando `VITE_USE_MOCK=true` o sin conexión).

---

## 4. Módulo Administrativo, Control de Acceso y Reportes (`AdminReservas.jsx`, `authService.js`, `utils/`)

- **Control de Acceso RBAC (`authService.js`):**
  - **Entrada:** `rolId` (`INSTRUCTOR_LIDER`, `JEFE_COCINA`, `CAPITAN_RESTAURANTE`, `ENCARGADO_RESERVAS`) y `pinIngresado`.
  - **Salida:** objeto de perfil autorizado con lista de `permisos` persistido en `localStorage` (`sena_sesion_rol`), o `Error` si el PIN es inválido.
- **Gestión Operativa y Aforo (`AdminReservas.jsx`):**
  - **Entrada:** filtros (`fecha`, `turno`, `estado`, texto de búsqueda), acciones de Check-in (`completarReserva`), cancelación (`cancelarReserva`) y ajuste de límite diario de cupos (`setCuposDiariosConfig`).
  - **Salida:** indicadores KPI en tiempo real, consolidado de alergias para cocina, tabla operativa y control de aforo.
- **Exportación de Reportes (`pdfReportGenerator.js`, `excelExport.js`):**
  - **Entrada:** listado filtrado de reservas + filtros aplicados.
  - **Salida:** documento HTML imprimible / PDF con código QR de verificación y métricas (`generarReportePDF`), o archivo descargable `.csv` UTF-8 con BOM separado por `;` (`exportarReservasAExcel`).

---

## 5. Módulo Transversal de Configuración y Errores (`configuracion`)

- **`CorsConfig.java`:** permite orígenes web (`allowedOriginPatterns("*")`) y métodos HTTP `GET`, `POST`, `PUT`, `PATCH`, `DELETE`, `OPTIONS`.
- **`DataInitializer.java`:** al iniciar la aplicación inserta automáticamente si las tablas están vacías: `3` turnos, `8` mesas y `9` platos de la carta.
- **`GlobalExceptionHandler.java`:** intercepta `ReservaException` (`400`), `ResourceNotFoundException` (`404`), `MethodArgumentNotValidException` (`400` con mapa de campos) y excepciones generales (`500`), devolviendo siempre JSON estructurado con `timestamp`, `status`, `error` y `message`.
