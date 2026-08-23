# Juicios Evaluativos

Aplicación web para importar, consultar y analizar juicios evaluativos, competencias y resultados de aprendizaje. Permite reemplazar la consulta manual del reporte de Excel por vistas filtrables, perfiles de aprendices y analítica académica.

## Componentes

- **Frontend:** React, TypeScript, Vite, ECharts y Nginx.
- **Backend:** Spring Boot, Spring Security, JPA y Apache POI.
- **Base de datos:** PostgreSQL.
- **Producción:** Docker Compose preparado para Dokploy.

## Desarrollo local

Requisitos: Java 25, Maven, Node.js 24 y PostgreSQL.

```bash
cd backend
mvn spring-boot:run
```

En otra terminal:

```bash
cd frontend
npm ci
npm run dev
```

Abre `http://localhost:5173`. Vite redirige las peticiones `/api` al backend local.

## Producción con Docker

1. Copia `.env.example` como `.env` y reemplaza todas las claves.
2. Ejecuta `docker compose up -d --build`.
3. Abre el dominio configurado para el servicio `frontend` en el puerto `80`.

La base de datos usa el volumen persistente `postgres_data`. No publiques archivos `.env` ni reportes Excel.

La guía completa para VPS y Dokploy está en [docs/despliegue-dokploy.md](docs/despliegue-dokploy.md).

## Datos académicos

Los archivos Excel están excluidos de Git porque contienen datos personales. Una vez desplegado el sistema, inicia sesión y utiliza **Importaciones** para cargar el reporte desde tu equipo.
