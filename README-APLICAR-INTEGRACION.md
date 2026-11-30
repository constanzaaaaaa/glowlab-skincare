# GLOWLAB — React y microservicios integrados

La rama `backend-microservicios-glowlab` contiene el frontend React integrado, el API Gateway, los microservicios Spring Boot y Docker Compose para MySQL. No es necesario aplicar un ZIP ni combinar ramas.

## Puesta en marcha

1. Clona o actualiza esta rama en tu equipo.
2. En la raíz, copia `.env.example` a `.env` y configura `DB_PASSWORD` y `JWT_SECRET` (al menos 32 bytes). No publiques secretos.
3. Ejecuta `docker compose up --build -d`.
4. En otra terminal, ejecuta:

```powershell
cd frontend
npm.cmd ci
npm.cmd run dev
```

5. Abre `http://localhost:5173`. El Gateway está en `http://localhost:8080/api/v1`.

Requisitos: Docker Compose y Node.js 22.18 o superior (o Node.js 24.11 o superior).

Consulta `frontend/README.md` y `docs/INTEGRACION-REACT-BACKEND.md` para la configuración y los contratos. Los pagos siguen siendo simulados.

## Validación

La carpeta frontend se incorporó íntegramente desde el ZIP de integración, verificando la identidad de sus 103 archivos. Los microservicios y Docker Compose se conservan en la rama. La compilación y las pruebas de integración con Docker/MySQL quedan pendientes de ejecución local. Los módulos Python y la persistencia local histórica se conservan como referencia; React usa el API Gateway.

Las dependencias generadas (node_modules y cobertura) se excluyen del código versionado; se regeneran con npm.
