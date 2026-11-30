# Integración React + API Gateway — GLOWLAB

## Configuración

El cliente Axios utiliza `VITE_API_URL`; por defecto: `http://localhost:8080/api/v1`. Cada solicitud adjunta `Authorization: Bearer <token>` cuando existe una sesión. El API Gateway acepta los orígenes Vite `localhost:5173` y `localhost:4173`.

## Adaptadores del frontend

| Módulo | Responsabilidad |
|---|---|
| `api/axiosClient.js` | Axios, token JWT y rutas de imágenes |
| `api/authApi.js` | Login, refresh JWT, logout y registro |
| `api/productosApi.js` | Catálogo, detalle y CRUD de productos |
| `api/usuariosApi.js` | Perfil y CRUD de usuarios |
| `api/masterDataApi.js` | Categorías, regiones, comunas y roles |
| `api/blogApi.js` | Listado y detalle de artículos |
| `api/contactoApi.js` | Mensajes de contacto |
| `api/carritoApi.js` | Carrito local y creación de pedido |
| `api/pedidosApi.js` | Historial personal e informes de ventas |

Los adaptadores normalizan los nombres y enumeraciones del backend para conservar los componentes actuales (`correo`, `rolId`, estados `Activo`/`Inactivo`, etc.).

## Endpoints utilizados

- Login: `POST /auth/login` con `{ email, password }`.
- Renovación de sesión: `POST /auth/refresh` con `{ token }`.
- Perfil propio: `GET/PUT /usuarios/perfil`.
- Registro: `POST /usuarios`; el backend fuerza rol `CLIENTE`.
- Productos: `GET /catalogo/productos?soloActivos=true`, `GET /catalogo/productos/codigo/{codigo}` y CRUD de administración.
- Categorías: `/catalogo/categorias`.
- Ubicación: `/usuarios/regiones`, `/usuarios/regiones/{id}/comunas`.
- Blog: `GET /contenido/articulos` y `/contenido/articulos/{slug}`.
- Contacto: `POST /contenido/mensajes`; el adaptador traduce `mensaje` a `comentario`.
- Pedidos: `POST /pedidos`, `GET /pedidos/usuario/{id}` y `GET /pedidos` para el dashboard.

## Pedido

El navegador envía IDs numéricos de producto, cantidades y datos de despacho. El backend deriva el usuario desde el JWT, vuelve a consultar precios y stock, calcula descuentos y total, registra el pedido y descuenta inventario. El carrito permanece en `localStorage` hasta que el pedido queda confirmado.

Los productos admiten ofertas `2x1` y `porcentaje`; los descuentos se calculan en el backend. El estado `PAGADO` significa que el pago simulado fue aprobado, no que exista un cobro real.

## Cambios de contrato backend

1. `GET/PUT /usuarios/perfil` para leer/actualizar el perfil autenticado.
2. Compatibilidad con correos `@duocuc.cl`, además de dominios ya aceptados.
3. Campos de oferta en productos y cálculo de promociones en pedidos.
4. Campos de despacho persistidos en el pedido.
5. CORS para Vite en `localhost:5173` y `localhost:4173`.

## Puesta en marcha

Configura el backend en la raíz con `.env` (no subir secretos), ejecuta `docker compose up --build -d`; después, desde `frontend`, ejecuta `npm.cmd install` y `npm.cmd run dev`. Se requiere Node.js 22.18 o superior con las dependencias fijadas en el lockfile.

## Límites

- Pagos y boletas simulados, sin pasarela real.
- El carrito y el token JWT permanecen en el navegador.
- El backend incluye un conjunto reducido de regiones/comunas de demostración.
- No utilizar con datos personales ni transacciones de producción.
