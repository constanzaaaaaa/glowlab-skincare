# GLOWLAB React

El frontend consume el API Gateway Spring Boot en `http://localhost:8080/api/v1`.

## Requisitos

Node.js 22.18 o superior (o 24.11+), npm y Docker Compose para iniciar el backend.

## Iniciar

1. Configura el archivo `.env` de la raíz con `DB_PASSWORD` y `JWT_SECRET`.
2. Desde la raíz del repositorio ejecuta `docker compose up --build -d`.
3. En otra terminal:

```powershell
cd frontend
npm.cmd install
npm.cmd run dev
```

4. Abre `http://localhost:5173`.

Copia `.env.example` a `.env.local` si necesitas cambiar la URL del API.

## Datos

Productos, categorías, usuarios, blog, contacto y pedidos se guardan/consultan en los microservicios. El carrito y el token JWT se conservan en `localStorage`. Los pagos son simulados. La carpeta `src/storage/` se mantiene para las pruebas de persistencia local; las pantallas de la aplicación utilizan adaptadores HTTP en `src/api/`.

Revisa `../docs/INTEGRACION-REACT-BACKEND.md` para los endpoints y payloads. El paquete actualizado de React debe aplicarse en la carpeta `frontend/` antes de iniciar la aplicación.
