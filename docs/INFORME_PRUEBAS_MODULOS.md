# Informe de Pruebas por Módulo y Resultados

**Proyecto:** Sistema de Gestión de Reservas – Escuela Gastronómica SENA Risaralda  
**Evidencia:** `AA1-EV02` – Módulos integrados  
**Aprendiz:** Mariana Toro

---

## 1. Resumen Ejecutivo

Se ejecutaron pruebas automatizadas sobre los módulos integrados del frontend (servicios, gestión de reservas, catálogo, carta gastronómica, control de acceso RBAC e integraciones externas), se validó la compilación de producción con Vite y se codificó la suite de pruebas unitarias del backend con **JUnit 5 + Mockito** para las reglas de negocio de los tres módulos de dominio (`reservas`, `catalogo`, `carta`).

---

## 2. Pruebas Ejecutadas en Frontend y Servicios (`frontend/tests/modulos.test.mjs`)

**Comando ejecutado:** `npm test` (`node --test tests/modulos.test.mjs`) en Node.js `v26.13.1`  
**Resultado global:** **5 de 5 pruebas aprobadas (0 fallos)** — Duración total: `1736.29 ms`

| ID | Módulo Probado | Caso de Prueba | Entrada | Resultado Esperado | Resultado Obtenido | Estado |
| :--- | :--- | :--- | :--- | :--- | :--- | :--- |
| **PF-01** | Catálogo | Exposición de turnos y mesas base | `MOCK_TURNOS`, `MOCK_MESAS` | 3 turnos y 8 mesas con `capacidad >= 2` y `ubicacion` definida | 3 turnos y 8 mesas validados (`3.48 ms`) | **APROBADA** |
| **PF-02** | Reservas | Ciclo de vida completo: crear, detectar mesa ocupada, filtrar, check-in, cancelar y bloquear doble cancelación | Reserva para `"Laura Pérez"`, tel. `"3112223344"`, fecha `"2026-12-20"`, turno `2`, mesa `4` | Estado inicial `CONFIRMADA`, mesa `4` en ocupadas, transición a `COMPLETADA` y `CANCELADA`, rechazo al cancelar de nuevo | Todas las transiciones y validaciones cumplidas (`3.29 ms`) | **APROBADA** |
| **PF-03** | Carta Gastronómica | Catálogo inicial y formato monetario COP | `PLATOS_INICIALES`, `formatearPrecioCOP(32000)` | 9 platos en catálogo y formato monetario con `32.000` / `32,000` | 9 platos validados y formato COP correcto (`63.82 ms`) | **APROBADA** |
| **PF-04** | Panel Admin (RBAC y Cupos) | Validación de roles, rechazo de PIN inválido, inicio/cierre de sesión y cupo diario | Rol `INSTRUCTOR_LIDER` con PIN `"0000"` (inválido) y `"2026"` (válido); cupo `65` | Error con PIN erróneo, sesión activa con PIN correcto, `null` al cerrar sesión, cupo actualizado a `65` | Control de acceso y cupos validados (`1.64 ms`) | **APROBADA** |
| **PF-05** | Integraciones y Constantes | Generación de enlaces WhatsApp, Google Calendar y diccionario de estados | Objeto reserva de ejemplo (`id: 15`, mesa `3`) | URL válida de `api.whatsapp.com` con `phone=573001234567`, URL de `calendar.google.com` y estados definidos | Enlaces y estados validados (`3.68 ms`) | **APROBADA** |

---

## 3. Validación de Compilación Ejecutable del Frontend

**Comando ejecutado:** `npm run build` (`vite build`)  
**Resultado obtenido:**
- `1083` módulos transformados sin errores en `24.27 s`.
- Artefactos generados en `frontend/dist/`:
  - `dist/index.html` (`1.07 kB`)
  - `dist/assets/index-xOvsTPeE.js` (`680.13 kB`)

---

## 4. Suite de Pruebas Unitarias Codificadas en Backend (`backend/src/test/`)

Se implementaron **12 pruebas unitarias** con **JUnit 5 + Mockito** cubriendo los servicios de negocio de cada módulo:

| Archivo de Prueba | Módulo | Casos Cubiertos |
| :--- | :--- | :--- |
| [ReservaServiceTest.java](../backend/src/test/java/co/edu/sena/reservas/reservas/service/ReservaServiceTest.java) | `reservas` | Creación exitosa (`CONFIRMADA`), rechazo de fecha pasada (`ReservaException`), rechazo de capacidad excedida, rechazo de mesa ocupada en mismo turno/fecha, cancelación y bloqueo de doble cancelación, `ResourceNotFoundException` al completar inexistente, consulta de mesas ocupadas. |
| [CatalogoServiceTest.java](../backend/src/test/java/co/edu/sena/reservas/catalogo/service/CatalogoServiceTest.java) | `catalogo` | Listado de mesas ordenadas por número y mapeo `MesaDTO`; listado de turnos ordenados por hora de inicio y mapeo `TurnoDTO`. |
| [PlatoServiceTest.java](../backend/src/test/java/co/edu/sena/reservas/carta/service/PlatoServiceTest.java) | `carta` | Creación de plato con normalización de texto y disponibilidad por defecto, cambio de disponibilidad (`toggleDisponibilidad`), `ResourceNotFoundException` al eliminar inexistente. |

> **Ejecución en el entorno del aprendiz:** en el entorno automatizado no estaba disponible el binario CLI `mvn` en el `PATH` para correr la suite Java desde consola. Para ejecutarla en tu equipo y capturar el reporte verde en el documento final, abre la pestaña **Testing** de VS Code (ícono de matraz) y pulsa **Run All Tests**, o ejecuta `mvn test` dentro de `backend/` desde un entorno con Maven configurado.

---

## 5. Lista de Verificación Manual de Integración End-to-End (Frontend ↔ Backend ↔ MySQL)

Al levantar MySQL (XAMPP), el backend (`ReservasSenaApplication` en `:8080`) y el frontend (`npm run dev` en `:5173`):
1. **Carga inicial de catálogos:** `GET /api/mesas` retorna `8` mesas, `GET /api/turnos` retorna `3` turnos y `GET /api/platos` retorna `9` platos semilla desde MySQL.
2. **Creación de reserva en tiempo real:** al enviar el formulario en `/reservar`, `POST /api/reservas` responde `201 Created`, la mesa queda marcada como `Ocupada` al recargar el turno y el registro aparece en `GET /api/reservas` y en `/mis-reservas`.
3. **Gestión administrativa de carta y check-in:** desde `/admin`, crear/editar/pausar un plato invoca `POST/PUT/PATCH /api/platos`, reflejándose inmediatamente en `/menu`; las acciones **Check-In** y **Cancelar** actualizan el estado en MySQL vía `PATCH /api/reservas/{id}/completar` y `PATCH /api/reservas/{id}/cancelar`.
