# Guía de Archivos Ejecutables y Despliegue (URLs)

**Proyecto:** Sistema de Gestión de Reservas – Escuela Gastronómica SENA Risaralda  
**Evidencia:** `AA1-EV02` – Módulos integrados  
**Aprendiz:** Mariana Toro

---

## 1. Archivos Ejecutables del Proyecto

| Componente | Archivo / Carpeta Ejecutable | Cómo Generarlo | Cómo Ejecutarlo |
| :--- | :--- | :--- | :--- |
| **Frontend (SPA)** | `frontend/dist/` (`index.html` + `assets/index-*.js`) | `cd frontend && npm run build` *(ya generado y verificado)* | Servir `frontend/dist/` en Vercel, Netlify, Nginx o localmente con `npm run preview` (`http://localhost:4173`) |
| **Backend (API REST)** | `backend/target/reservas-1.0.0.jar` | En VS Code: panel **Maven → `reservas-sena` → Lifecycle → `package`** (o `mvn clean package -DskipTests`) | `java -jar backend/target/reservas-1.0.0.jar` |
| **Contenedor Backend** | `backend/Dockerfile` (imagen Docker multi-etapa Java 21) | `docker build -t reservas-sena-backend ./backend` | `docker run -p 8080:8080 -e DATABASE_URL=... reservas-sena-backend` |

---

## 2. Registro de URLs de Despliegue

| Entorno | Componente | URL | Estado |
| :--- | :--- | :--- | :--- |
| **Local** | Frontend Web (React + Vite) | `http://localhost:5173` | Activo en desarrollo |
| **Local** | Backend API REST (Spring Boot) | `http://localhost:8080/api` | Activo en desarrollo |
| **Local** | Base de Datos MySQL (XAMPP) | `jdbc:mysql://localhost:3306/reservas_sena` | Activo en desarrollo |
| **Nube (Producción)** | Frontend Web (Vercel) | `https://<tu-proyecto>.vercel.app` | Por publicar siguiendo Sección 3 |
| **Nube (Producción)** | Backend API REST (Railway / Render) | `https://<tu-backend>.up.railway.app/api` | Por publicar siguiendo Sección 3 |

*(Cuando publiques en Vercel y Railway/Render, reemplaza los dos enlaces de arriba con las URLs reales asignadas).*

---

## 3. Paso a Paso para Desplegar en la Nube (Gratis / Estudiantil)

### Paso 1 — Base de Datos MySQL + Backend en **Railway** (o **Render** con Docker)
El backend ya incluye [backend/Dockerfile](../backend/Dockerfile) y [application-prod.properties](../backend/src/main/resources/application-prod.properties) listos para la nube:

1. Crea una cuenta en **Railway** (`https://railway.app`) con tu cuenta de GitHub.
2. Crea un proyecto nuevo (**New Project**):
   - Agrega un servicio **MySQL** (`+ New → Database → MySQL`).
   - Agrega otro servicio desde tu repositorio de GitHub `marianatoro853-hub/-SistemaReservas` (`+ New → GitHub Repo`), indicando como **Root Directory** la carpeta `backend`.
3. En las variables de entorno (**Variables**) del servicio backend, configura:
   ```env
   PORT=8080
   DATABASE_URL=jdbc:mysql://<MYSQLHOST>:<MYSQLPORT>/<MYSQLDATABASE>?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=America/Bogota
   DATABASE_USERNAME=<MYSQLUSER>
   DATABASE_PASSWORD=<MYSQLPASSWORD>
   ```
4. En **Settings → Networking**, pulsa **Generate Domain** para obtener tu URL pública del backend (ej. `https://reservas-sena-production.up.railway.app`).
5. Verifica en el navegador abriendo `https://<tu-dominio-backend>/api/mesas`: debes ver el JSON con las 8 mesas creadas automáticamente.

### Paso 2 — Frontend React en **Vercel**
El frontend ya incluye [frontend/vercel.json](../frontend/vercel.json) para que las rutas de React Router (`/reservar`, `/mis-reservas`, `/menu`, `/admin`) funcionen sin error 404 al recargar:

1. Entra a **Vercel** (`https://vercel.com`) e inicia sesión con GitHub.
2. Haz clic en **Add New → Project** e importa `marianatoro853-hub/-SistemaReservas`.
3. En la configuración del proyecto:
   - **Root Directory:** `frontend`
   - **Framework Preset:** `Vite`
   - **Build Command:** `npm run build`
   - **Output Directory:** `dist`
4. En **Environment Variables**, agrega:
   ```env
   VITE_API_URL=https://<tu-dominio-backend>/api
   VITE_USE_MOCK=false
   ```
5. Haz clic en **Deploy**. Al finalizar, Vercel te entregará tu URL pública `https://...vercel.app`.
