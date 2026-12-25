# Hogar Verde — Sistema de Venta de Plantas

Proyecto académico de venta de plantas desarrollado con **Angular** (frontend) y **Spring Boot** (backend) con base de datos **MySQL**.

---

## 📁 Estructura del Proyecto

```
Proyecto Hogar Verde/
├── ProyectoLP2-frontend/          # Frontend Angular 22
│   ├── src/
│   ├── package.json
│   ├── vercel.json                # Configuración de despliegue en Vercel
│   └── angular.json
├── ProyectoLP2-backend/           # Backend Spring Boot 4.0.6 (Java 21)
│   ├── src/
│   ├── pom.xml
│   ├── script_bd.txt              # Script de base de datos MySQL
│   └── src/main/resources/application.properties
├── .github/workflows/deploy.yml   # CI/CD: despliega backend, luego frontend
├── DESPLIEGUE.md                  # Guía detallada de despliegue
└── README.md                      # Este archivo
```

---

## 🚀 Despliegue en Producción

### Arquitectura

```
Navegador
   │  https://tu-app.vercel.app
   ▼
Vercel (Angular estático + rewrites /api y /img)
   │  proxy transparente hacia Railway
   ▼
Railway · Backend Spring Boot (Java 21, puerto 8080)
   │  red privada de Railway
   ▼
Railway · MySQL (bd_venta_plantas)
```

### Servicios desplegados

| Servicio | Plataforma | URL | Despliegue automático |
|----------|-----------|-----|----------------------|
| Frontend Angular | Vercel | `https://hogar-verde-frontend.vercel.app` | ✅ Sí (push a `main`) |
| Backend Spring Boot | Railway | `https://backend-production-82d68beb.up.railway.app` | ✅ Sí (push a `main`) |
| Base de datos MySQL | Railway | Red privada interna | ❌ No (importar manualmente) |

### Flujo de despliegue automático

Este proyecto incluye un archivo de CI/CD en `.github/workflows/deploy.yml` que garantiza el siguiente orden:

1. **Primero se despliega el backend** en Railway (`ProyectoLP2-backend/`)
2. **Luego se despliega el frontend** en Vercel (`ProyectoLP2-frontend/`)

Esto asegura que el backend esté disponible antes de que el frontend intente consumir sus APIs.

---

## 🔧 Tecnologías

### Frontend (`ProyectoLP2-frontend/`)
- **Angular 22** con TypeScript
- Rutas relativas para APIs: `/api/v1` y `/img`
- Autenticación por sesión HTTP (`JSESSIONID`)
- Desplegado en **Vercel** (plan Hobby, gratis)

### Backend (`ProyectoLP2-backend/`)
- **Spring Boot 4.0.6** con **Java 21**
- Spring Data JPA, Spring Security, Springdoc OpenAPI (Swagger)
- Reportes con JasperReports (`.jasper` embebidos)
- Desplegado en **Railway** (plan Free)

### Base de datos
- **MySQL 9** en Railway
- Esquema: `ProyectoLP2-backend/script_bd.txt`
- Modo `validate` (no crea tablas automáticamente)

---

## 🔑 Credenciales de prueba (datos de ejemplo)

| Usuario | Correo | Contraseña | Rol |
|---------|--------|------------|-----|
| Carlos Ruiz | carlos@gmail.com | 123456 | Administrador |
| Juan Perez | juan@gmail.com | 123456 | Cliente |

> ⚠️ Para producción, cambia las contraseñas de los usuarios de ejemplo.

---

## 🛠️ Cómo desplegar manualmente

### 1. Base de datos MySQL en Railway
1. Crear proyecto en [railway.com](https://railway.com)
2. Añadir base de datos MySQL
3. Importar `ProyectoLP2-backend/script_bd.txt`
4. Activar Public Networking solo durante la importación, luego desactivar

### 2. Backend en Railway
1. Conectar repositorio GitHub en Railway
2. Root Directory: `ProyectoLP2-backend`
3. Configurar variables de entorno:
   - `DB_URL`
   - `DB_USERNAME`
   - `DB_PASSWORD`
   - `CORS_ALLOWED_ORIGIN`
   - `JAVA_TOOL_OPTIONS`
4. Generar dominio en Settings → Networking

### 3. Frontend en Vercel
1. Importar repositorio en [vercel.com](https://vercel.com)
2. Root Directory: `ProyectoLP2-frontend`
3. Build Command: `npm run build`
4. Output Directory: `dist/frontend-angular/browser`
5. Node.js Version: 24.x

---

## 🤖 Sobre el despliegue

El despliegue de este proyecto fue realizado conectando los **MCP (Model Context Protocol)** de **Vercel** y **Railway** en el entorno de OpenCode, permitiendo gestionar ambos servicios desde la terminal. La configuración MCP está definida en `opencode.json`.

**Asistente de IA:** Nemotron 3.5 Super VL (modelo de NVIDIA) actuó como agente de ayuda durante todo el proceso de configuración y despliegue.

---

## 📋 Checklist antes de poner en producción

- [ ] Cambiar contraseña del admin (`carlos@gmail.com` / `123456`)
- [ ] No usar datos personales reales en la BD de demo
- [ ] Desactivar Public Networking de MySQL en Railway tras importar el esquema
- [ ] Mantener 1 sola réplica del backend (sesiones en memoria)
- [ ] Configurar `CORS_ALLOWED_ORIGIN` exactamente con la URL de Vercel (sin barra final)

---

## 📞 Contacto

Repositorio: https://github.com/Patric-Axel/Proyecto-Hogar-Verde
