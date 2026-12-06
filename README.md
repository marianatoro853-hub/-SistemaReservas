# Sistema de Gestión de Reservas – Escuela Gastronómica SENA Risaralda

**Evidencia:** `GA7-220501096-AA4-EV03` – Codificación de módulos del proyecto orientado a la web  
**Aprendiz:** Mariana Toro  
**Repositorio:** https://github.com/marianatoro853-hub/-SistemaReservas

---

## 1. Descripción del Proyecto

Aplicación web full-stack para gestionar las reservas de mesas, turnos de servicio, carta gastronómica y operación administrativa del restaurante escuela de la **Escuela Gastronómica SENA Regional Risaralda**.

| Componente | Carpeta | Lenguaje | Stack Principal | Puerto |
| :--- | :--- | :--- | :--- | :--- |
| **Backend (API REST)** | `backend/` | Java 21 | Spring Boot 3.3.5, Spring Data JPA, Bean Validation, MySQL | `8080` |
| **Frontend (SPA)** | `frontend/` | JavaScript (JSX) | React 18.2, Vite 5.1, Material UI 5.15, React Router 6, Axios | `5173` |
| **Documentación** | `docs/` | Markdown | Arquitectura modular, frameworks por capa, Git y ambientes | — |

---

## 2. Módulos Codificados y Organización de Paquetes

### Backend (`backend/src/main/java/co/edu/sena/reservas/`)

Cada módulo agrupa sus componentes por dominio funcional y se subdivide internamente por capa (`model`, `dto`, `repository`, `service`, `controller`, `config`, `exception`):

- **`reservas/` (Módulo de Gestión de Reservas)**
  - `model/`: `Reserva`, `EstadoReserva` (`CONFIRMADA`, `CANCELADA`, `COMPLETADA`, `NO_ASISTIO`)
  - `dto/`: `ReservaRequestDTO`, `ReservaResponseDTO`
  - `repository/`: `ReservaRepository`
  - `service/`: `ReservaService` (validación de fecha futura/actual, existencia de mesa y turno, capacidad de comensales, no doble reserva en fecha/turno, cancelación y check-in)
  - `controller/`: `ReservaController` (`/api/reservas`)
- **`catalogo/` (Módulo de Mesas y Turnos)**
  - `model/`: `Mesa`, `Turno`
  - `dto/`: `MesaDTO`, `TurnoDTO`
  - `repository/`: `MesaRepository`, `TurnoRepository`
  - `service/`: `MesaService`, `TurnoService`
  - `controller/`: `MesaController` (`/api/mesas`), `TurnoController` (`/api/turnos`)
- **`carta/` (Módulo de Carta Gastronómica)**
  - `model/`: `Plato`
  - `dto/`: `PlatoDTO`
  - `repository/`: `PlatoRepository`
  - `service/`: `PlatoService`
  - `controller/`: `PlatoController` (`/api/platos`)
- **`configuracion/` (Módulo Transversal de Configuración y Errores)**
  - `config/`: `CorsConfig`, `DataInitializer` (carga inicial de 3 turnos, 8 mesas y platos base)
  - `exception/`: `GlobalExceptionHandler`, `ReservaException`, `ResourceNotFoundException`

### Frontend (`frontend/src/`)

- **`pages/`**: `PanelCliente.jsx` (`/`), `CrearReserva.jsx` (`/reservar`), `MisReservas.jsx` (`/mis-reservas`), `MenuDiario.jsx` (`/menu`), `AdminReservas.jsx` (`/admin`).
- **`components/`**: `Layout.jsx`, `Navbar.jsx`, `SenaLogo.jsx`, `ReservaCard.jsx`, `LoadingSpinner.jsx`, `SnackbarAlert.jsx`.
- **`services/`**: `api.js`, `reservaService.js`, `mesaService.js`, `turnoService.js`, `menuService.js`, `authService.js`, `mockData.js`.
- **`hooks/`**: `useSnackbar.js`.
- **`utils/`**: `pdfReportGenerator.js`, `excelExport.js`, `integraciones.js`.
- **`constants/`**: `index.js` (`ESTADOS_RESERVA`).

---

## 3. Frameworks por Capa

| Capa | Tecnología / Framework | Responsabilidad |
| :--- | :--- | :--- |
| **Presentación (UI)** | React 18 + Material UI 5 + React Router 6 + Vite 5 | Interfaz SPA responsiva, enrutamiento, validaciones en cliente y exportación PDF/CSV |
| **Comunicación HTTP** | Axios 1.6 | Consumo de la API REST e interceptores de errores |
| **API REST / Controladores** | Spring Web (Spring Boot 3.3.5) + Jakarta Validation | Exposición de endpoints JSON y validación declarativa de DTOs |
| **Lógica de Negocio** | Spring Service (`@Service`, `@Transactional`) + Lombok | Reglas de negocio, control de aforo/ocupación y mapeo DTO |
| **Persistencia (ORM)** | Spring Data JPA + Hibernate | Repositorios declarativos y mapeo objeto-relacional |
| **Base de Datos** | MySQL 8 (`mysql-connector-j`) | Almacenamiento relacional de mesas, turnos, platos y reservas |

> El detalle completo de módulos, endpoints y diagramas se encuentra en [docs/ARQUITECTURA_MODULOS.md](docs/ARQUITECTURA_MODULOS.md).

---

## 4. Documentación de Ambientes y Control de Versiones

- **Guía completa de ambientes de desarrollo (Local, Mock y Producción/Docker):** [docs/AMBIENTES_DESARROLLO.md](docs/AMBIENTES_DESARROLLO.md)
- **Guía de arquitectura por módulos y capas:** [docs/ARQUITECTURA_MODULOS.md](docs/ARQUITECTURA_MODULOS.md)
- **Documentación por módulo y componente (entradas y salidas):** [docs/DOCUMENTACION_MODULOS_ENTRADA_SALIDA.md](docs/DOCUMENTACION_MODULOS_ENTRADA_SALIDA.md)
- **Informe de pruebas por módulo y resultados:** [docs/INFORME_PRUEBAS_MODULOS.md](docs/INFORME_PRUEBAS_MODULOS.md)
- **Guía de ejecutables y despliegue (Vercel + Railway/Render):** [docs/GUIA_DESPLIEGUE_EJECUTABLES.md](docs/GUIA_DESPLIEGUE_EJECUTABLES.md)

### Inicio rápido en entorno local

1. **Base de datos:** Inicia MySQL desde **XAMPP** en el puerto `3306` (la base `reservas_sena` se crea automáticamente).
2. **Backend:**
   ```bash
   cd backend
   mvn spring-boot:run
   ```
3. **Frontend:**
   ```bash
   cd frontend
   npm install
   copy .env.example .env   # Linux/macOS: cp .env.example .env
   npm run dev
   ```
4. **Acceso:** Abre `http://localhost:5173`. Para probar solo el frontend sin servidor Java, configura `VITE_USE_MOCK=true` en `frontend/.env`.

### Flujo de control de versiones (Git)

```bash
git init
git branch -M main
git add .
git commit -m "feat: estructura modular completa para evidencia AA4-EV03"
git remote add origin https://github.com/marianatoro853-hub/-SistemaReservas.git
git push -u origin main
```
