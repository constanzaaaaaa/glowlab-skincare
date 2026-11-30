# Aplicar la integración React + backend

1. Descarga el ZIP actualizado de GLOWLAB y descomprímelo en la raíz del repositorio, combinando/sobrescribiendo archivos.
2. No reemplaces tu `.env` local ni publiques secretos.
3. Configura `.env` a partir de `.env.example` con `DB_PASSWORD` y `JWT_SECRET`.
4. Ejecuta `docker compose up --build -d`.
5. En otra terminal ejecuta `cd frontend`, `npm.cmd install` y `npm.cmd run dev`.
6. Abre `http://localhost:5173`.

Los cambios backend ya están en la rama `backend-microservicios-glowlab`. El ZIP contiene el frontend React completo y los mismos archivos backend para que puedas aplicar el paquete sobre tu copia local.

Se revisó la sintaxis de JavaScript y JSX. No se ejecutó `npm test`, `npm run build`, Maven ni Docker en este entorno; ejecuta esas validaciones localmente con Node 22.18+ y los servicios iniciados.
