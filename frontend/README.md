# GLOWLAB Skincare · Frontend React conectado al backend

El frontend conserva la estructura, las páginas, los componentes React-Bootstrap y los estilos de la migración del curso. La carpeta `src/api/` consume ahora el API Gateway de los microservicios Spring Boot.

**Requisito:** Node.js 22.18 o superior (o Node.js 24.11 o superior) y Docker Compose.

## 1. Iniciar el backend

Desde la raíz del repositorio:

1. Copia `.env.example` a `.env`.
2. Configura `DB_PASSWORD` y `JWT_SECRET`. `JWT_SECRET` debe tener al menos 32 bytes.
3. Opcionalmente configura `GLOWLAB_DEMO_PASSWORD` para crear las cuentas de demostración.
4. Inicia los servicios:

```powershell
docker compose up --build -d
```

El API Gateway queda disponible en `http://localhost:8080`. La documentación OpenAPI se publica en `http://localhost:8080/swagger-ui.html`.

Si cambias la URL del gateway, copia `frontend/.env.example` a `frontend/.env.local` y modifica `VITE_API_URL`.

## 2. Iniciar React

Desde otra terminal:

```powershell
cd frontend
npm.cmd install
npm.cmd run dev
```

Abre `http://localhost:5173`.

Las imágenes de React se sirven desde `frontend/public/static/img` y se utilizan desde `/static/img/...`.

## 3. Integración implementada

| Funcionalidad | Endpoint |
|---|---|
| Login y renovación JWT | `POST /auth/login`, `POST /auth/refresh` |
| Perfil autenticado | `GET /usuarios/perfil`, `PUT /usuarios/perfil` |
| Registro y administración de usuarios | `/usuarios` |
| Catálogo y mantenimiento de productos | `/catalogo/productos` |
| Categorías | `/catalogo/categorias` |
| Regiones y comunas | `/usuarios/regiones`, `/usuarios/regiones/{id}/comunas` |
| Blog | `/contenido/articulos` |
| Contacto | `POST /contenido/mensajes` |
| Crear y consultar pedidos | `/pedidos`, `/pedidos/usuario/{id}` |
| Dashboard de ventas | `GET /pedidos` (administrador/vendedor) |

El detalle de rutas, formatos y mapeos se encuentra en `../docs/INTEGRACION-REACT-BACKEND.md`.

## 4. Datos y sesión

- Productos, categorías, usuarios, artículos, mensajes y pedidos se consultan y guardan en los microservicios y MySQL.
- El carrito permanece en `localStorage` del navegador hasta que se registra el pedido.
- El token JWT y el resumen del usuario autenticado se conservan en `localStorage` para mantener la sesión al recargar. Es una configuración académica; para producción se recomienda una estrategia de sesión con cookies `HttpOnly`, `Secure` y protección CSRF.
- El backend calcula el total del pedido, aplica las ofertas 2x1/porcentaje y descuenta el stock.
- El pago continúa siendo simulado; no hay cobro real ni integración con una pasarela.
- La carpeta `src/storage/` se conserva para las pruebas unitarias y la lógica local histórica; las páginas de la aplicación utilizan los adaptadores HTTP de `src/api/`.

## 5. Cuentas de demostración

El backend crea las cuentas iniciales solo cuando `GLOWLAB_DEMO_PASSWORD` está configurada y la tabla de usuarios está vacía:

- Administrador: `admin@gmail.com`
- Vendedor: `vendedor@gmail.com`
- Cliente: `camila@gmail.com`
- Cliente: `diego@duoc.cl`

La contraseña de las cuentas de demostración es el valor configurado en `GLOWLAB_DEMO_PASSWORD` y debe tener entre 4 y 10 caracteres, sin ser solo espacios, igual que la validación del frontend. No se incluye una contraseña fija en el repositorio.

### Recuperar las cuentas demo sin borrar MySQL

Cambiar `.env` por sí solo no modifica contraseñas ya guardadas. Para restablecer exclusivamente las cuatro cuentas demo, desde la raíz del repositorio y con MySQL iniciado, ejecuta en PowerShell:

```powershell
docker compose build ms-usuarios
$clave = Read-Host "Nueva clave demo (4 a 10 caracteres)"
docker compose run --rm --no-deps -e "GLOWLAB_DEMO_PASSWORD=$clave" ms-usuarios --glowlab.reset-demo-password=true
```

El contenedor temporal termina después de guardar las claves con BCrypt. Si una cuenta demo falta, se crea; si el correo o RUN corresponde a otra identidad o rol, la operación se cancela sin cambios parciales. No altera roles, estados, perfiles, pedidos ni productos existentes. Una cuenta previamente inactiva conserva su estado.

Después de una ejecución exitosa, configura esa misma clave en la variable `GLOWLAB_DEMO_PASSWORD` de tu archivo local `.env` y ejecuta `docker compose up -d --no-deps ms-usuarios`. No uses `docker compose down -v`. El modo de restablecimiento no se ejecuta durante un arranque normal, no abre un servidor HTTP y no se registra en Eureka.

## 6. Pruebas y compilación

Desde `frontend`:

```powershell
npm.cmd test
npm.cmd run build
```

La suite Jasmine/Karma existente sigue probando los componentes, validaciones y módulos de persistencia local conservados para la evaluación. Además, se deben realizar pruebas manuales con el backend iniciado para verificar login, registro, CRUD, checkout, historial y permisos.

## 7. Seguridad y alcance

Este proyecto es académico. Los pagos son simulados. No reutilices contraseñas reales ni publiques secretos en Git. No subas `.env`, `.env.local`, `node_modules`, `dist` ni informes de cobertura.
