# Despliegue en un VPS con Dokploy

## 1. Requisitos del VPS

- Dokploy instalado y operativo.
- Un dominio o subdominio apuntando a la IP pública del VPS.
- Puertos 80 y 443 disponibles para Traefik.
- Recomendado para esta aplicación: 2 vCPU, 4 GB de RAM y 25 GB de disco.

## 2. Crear el proyecto

1. En Dokploy crea un **Project** y utiliza el ambiente `production`.
2. Añade un servicio de tipo **Docker Compose**.
3. En **General**, selecciona GitHub como proveedor y el repositorio del proyecto.
4. Selecciona la rama `main` y configura `compose.yml` como ruta del archivo Compose.
5. Usa el modo **Docker Compose**, no Docker Stack, porque las imágenes se construyen desde el repositorio mediante `build`.

## 3. Variables de producción

En la pestaña **Environment** pega valores equivalentes a los siguientes. No reutilices los ejemplos literalmente.

```dotenv
POSTGRES_DB=juicios_evaluativos
POSTGRES_USER=juicios_admin
POSTGRES_PASSWORD=una-clave-muy-larga-y-unica
APP_ADMIN_NAME=Administrador
APP_ADMIN_EMAIL=tu-correo@dominio.com
APP_ADMIN_PASSWORD=otra-clave-muy-larga-y-unica
APP_URL=https://juicios.tu-dominio.com
SESSION_COOKIE_SECURE=true
```

`APP_URL` debe coincidir exactamente con el dominio público, incluido `https://` y sin `/` final.

## 4. Dominio y HTTPS

1. Crea un registro DNS tipo `A`: `juicios.tu-dominio.com` → IP del VPS.
2. En el servicio Docker Compose abre **Domains** y pulsa **Add Domain**.
3. Selecciona el servicio `frontend`.
4. Configura **Container Port** en `80` y **Path** en `/`.
5. Activa HTTPS y solicita el certificado de Let's Encrypt.

No publiques los servicios `database` ni `backend`; Nginx recibe `/api` y lo envía al backend por la red privada de Compose.

## 5. Primer despliegue

1. Pulsa **Deploy**.
2. Espera a que `database`, `backend` y `frontend` aparezcan saludables.
3. Abre `https://juicios.tu-dominio.com` e inicia sesión con `APP_ADMIN_EMAIL` y `APP_ADMIN_PASSWORD`.
4. En **Importaciones**, carga el reporte Excel desde tu equipo.

El usuario administrador solo se crea cuando la base no tiene usuarios. Cambiar `APP_ADMIN_PASSWORD` más adelante no reemplaza automáticamente una contraseña almacenada.

## 6. Actualizaciones automáticas

En Dokploy activa **Auto Deploy** o copia el webhook del servicio y agrégalo al repositorio de GitHub. Cada actualización de `main` reconstruirá los contenedores sin eliminar el volumen de PostgreSQL.

## 7. Copias de seguridad

- Configura en Dokploy un backup periódico del volumen `postgres_data`.
- Conserva al menos una copia fuera del VPS.
- Antes de una actualización importante, ejecuta un backup manual y verifica que pueda restaurarse.
- El Excel original debe mantenerse fuera del repositorio.

## 8. Diagnóstico

- Interfaz: `https://tu-dominio/healthz` debe responder `ok`.
- Backend: desde la red Compose, `http://backend:8080/api/salud` debe responder con estado `activo`.
- Si falla la base, revisa `POSTGRES_*` y los logs de `database`.
- Si el inicio de sesión no conserva la sesión, confirma `APP_URL`, HTTPS y `SESSION_COOKIE_SECURE=true`.
