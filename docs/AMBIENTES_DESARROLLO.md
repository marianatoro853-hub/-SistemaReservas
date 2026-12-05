# Documentación de Ambientes de Desarrollo y Control de Versiones

**Proyecto:** Sistema de Gestión de Reservas – Escuela Gastronómica SENA Risaralda  
**Evidencia:** `GA7-220501096-AA4-EV03`

---

## 1. Requisitos Previos del Entorno (Herramientas Base)

Para compilar, ejecutar y versionar el proyecto completo se requieren las siguientes herramientas:

| Herramienta | Versión Recomendada | Uso en el Proyecto |
| :--- | :--- | :--- |
| **Java JDK** | `21` (Eclipse Temurin / Oracle JDK) | Compilación y ejecución del backend Spring Boot |
| **Apache Maven** | `3.9+` | Gestión de dependencias y empaquetado (`pom.xml`) |
| **Node.js y npm** | Node `20 LTS` / `24.x`, npm `10+` | Instalación de dependencias y servidor Vite del frontend |
| **MySQL / XAMPP** | MySQL `8.0` o MariaDB (XAMPP) | Base de datos relacional `reservas_sena` en puerto `3306` |
| **Git** | `2.40+` | Control de versiones distribuido y sincronización con GitHub |
| **IDE / Editor** | IntelliJ IDEA (backend) + VS Code (frontend) | Desarrollo, depuración y refactorización |

---

## 2. Ambientes Configurados

El proyecto contempla **tres ambientes** claramente definidos:

### 2.1 Ambiente 1: Desarrollo Local Full-Stack (Backend + Frontend + MySQL)

Es el ambiente principal de desarrollo y pruebas integradas.

#### Paso A — Base de datos (XAMPP / MySQL)
1. Abrir el Panel de Control de **XAMPP** e iniciar el servicio **MySQL** (puerto `3306`).
2. Verificar la configuración en [backend/src/main/resources/application.properties](../backend/src/main/resources/application.properties):
   ```properties
   spring.application.name=reservas-sena
   server.port=8080
   spring.datasource.url=jdbc:mysql://localhost:3306/reservas_sena?createDatabaseIfNotExist=true&useSSL=false&serverTimezone=America/Bogota&allowPublicKeyRetrieval=true
   spring.datasource.username=root
   spring.datasource.password=
   spring.jpa.hibernate.ddl-auto=update
   ```
   > Si tu usuario `root` en MySQL tiene contraseña, actualiza `spring.datasource.password`. La base `reservas_sena` y las tablas se crean automáticamente al iniciar el backend.

#### Paso B — Backend Spring Boot (`http://localhost:8080`)
```bash
cd backend
mvn clean spring-boot:run
```
Al iniciar, `DataInitializer` inserta automáticamente si las tablas están vacías:
- **3 turnos:** Desayuno Gourmet (`07:00–10:00`), Almuerzo Degustación (`12:00–15:00`), Cena Pedagógica (`18:00–21:00`).
- **8 mesas:** distribuidas en Terraza Panorámica, Salón Principal, Jardín Interior, Zona Gourmet y Zona VIP.
- **3 platos base:** en la tabla `platos`.

#### Paso C — Frontend React + Vite (`http://localhost:5173`)
```bash
cd frontend
npm install
copy .env.example .env      # En Linux/macOS: cp .env.example .env
npm run dev
```
Contenido de `frontend/.env` para desarrollo local conectado al backend:
```env
VITE_API_URL=http://localhost:8080/api
VITE_USE_MOCK=false
```
Adicionalmente, [frontend/vite.config.js](../frontend/vite.config.js) configura un proxy `/api` → `http://localhost:8080`.

---

### 2.2 Ambiente 2: Desarrollo / Demostración Frontend Independiente (Modo Mock)

Permite probar toda la interfaz gráfica, validaciones, generación de PDF/CSV, croquis de mesas y panel administrativo **sin tener MySQL ni el backend encendidos**.

1. Editar `frontend/.env`:
   ```env
   VITE_API_URL=http://localhost:8080/api
   VITE_USE_MOCK=true
   ```
2. Ejecutar `npm run dev` dentro de `frontend/`.
3. Los servicios (`reservaService.js`, `mesaService.js`, `turnoService.js`) redirigen automáticamente las operaciones hacia `mockData.js`.

---

### 2.3 Ambiente 3: Producción / Contenedores (Docker + Despliegue Web)

#### Backend con Docker (`backend/Dockerfile`)
El archivo [backend/Dockerfile](../backend/Dockerfile) implementa compilación multi-etapa con Maven 3.9 + Temurin 21 Alpine y activa el perfil `prod`:
```bash
cd backend
docker build -t reservas-sena-backend .
docker run -p 8080:8080 \
  -e PORT=8080 \
  -e DATABASE_URL="jdbc:mysql://<host>:3306/reservas_sena" \
  -e DATABASE_USERNAME="<usuario>" \
  -e DATABASE_PASSWORD="<clave>" \
  reservas-sena-backend
```
Variables usadas en [backend/src/main/resources/application-prod.properties](../backend/src/main/resources/application-prod.properties):
- `PORT`: puerto HTTP del servidor (por defecto `8080`).
- `DATABASE_URL`: cadena JDBC de conexión a MySQL en la nube.
- `DATABASE_USERNAME` y `DATABASE_PASSWORD`: credenciales de acceso.

#### Frontend para Producción (`npm run build`)
```bash
cd frontend
npm run build
```
Genera la carpeta estática `frontend/dist/`. Incluye:
- [frontend/vercel.json](../frontend/vercel.json) para reescritura de rutas SPA en **Vercel**.
- [frontend/public/_redirects](../frontend/public/_redirects) para reescritura de rutas SPA en **Netlify**.

En producción, define la variable `VITE_API_URL` apuntando a la URL pública de la API y `VITE_USE_MOCK=false`.

---

## 3. Control de Versiones con Git

### 3.1 Repositorio y Reglas de Ignorado
- **Repositorio remoto:** `https://github.com/marianatoro853-hub/-SistemaReservas`
- **Archivos excluidos** en [.gitignore](../.gitignore): artefactos compilados (`backend/target/`), dependencias (`frontend/node_modules/`), compilación de producción (`frontend/dist/`), archivos de entorno locales (`frontend/.env`, `frontend/.env.local`), configuración de IDE (`.idea/`, `.vscode/`) y logs.

### 3.2 Estrategia de Ramas y Commits Convencionales
Se recomienda trabajar con ramas por funcionalidad y mensajes bajo el estándar **Conventional Commits**:
- `main`: versión estable lista para entrega/despliegue.
- `develop`: integración de módulos terminados.
- `feature/<modulo>`: desarrollo aislado (ej. `feature/modulo-reservas`, `feature/modulo-carta`).

Prefijos de commit recomendados:
- `feat:` nueva funcionalidad o módulo
- `fix:` corrección de errores
- `refactor:` reorganización de paquetes o código sin cambiar comportamiento
- `docs:` documentación de arquitectura, ambientes o README

### 3.3 Comandos para Inicializar y Publicar en GitHub
```bash
git init
git branch -M main
git add .
git commit -m "feat: codificación modular backend Spring Boot y frontend React (AA4-EV03)"
git remote add origin https://github.com/marianatoro853-hub/-SistemaReservas.git
git push -u origin main
```
