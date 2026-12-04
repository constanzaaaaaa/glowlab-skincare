# Integración React + API Gateway — GLOWLAB

## Objetivo

Conectar el frontend React de `frontend/` con el API Gateway Spring Boot de `http://localhost:8080/api/v1`, sin reemplazar las páginas ni el diseño de GLOWLAB.

## Configuración

El cliente Axios está en `frontend/src/api/axiosClient.js`.

- Base URL: `VITE_API_URL`; valor local por defecto: `http://localhost:8080/api/v1`.
- Cada solicitud adjunta `Authorization: Bearer <token>` cuando existe una sesión.
- El token se guarda bajo `glowlab_access_token_v1`.
- El perfil de la sesión se guarda bajo `glowlab_usuario_v1`.
- El API Gateway permite orígenes Vite `localhost:5173` y `localhost:4173`.

## Adaptadores de datos

| Módulo | Responsabilidad |
|---|---|
| `api/authApi.js` | Login, refresh JWT, logout local y registro |
| `api/productosApi.js` | Catálogo, detalle y CRUD de productos |
| `api/usuariosApi.js` | Perfil, consulta y CRUD de usuarios |
| `api/masterDataApi.js` | Categorías, regiones, comunas y roles |
| `api/blogApi.js` | Listado y detalle de artículos |
| `api/contactoApi.js` | Registro de mensajes de contacto |
| `api/carritoApi.js` | Carrito local y envío del pedido al backend |
| `api/pedidosApi.js` | Historial personal e informes de ventas |

Los adaptadores normalizan nombres y enumeraciones del backend para mantener la interfaz React existente (`correo`, `rolId`, estados `Activo`/`Inactivo`, etc.).

## Contratos principales

### Autenticación

- `POST /auth/login` — `{ "email": "...", "password": "..." }`
- `POST /auth/refresh` — `{ "token": "..." }`
- `GET /usuarios/perfil` — obtiene los datos completos de la sesión.
- `PUT /usuarios/perfil` — actualiza nombre, apellidos y dirección.

El perfil requiere JWT. El API Gateway elimina cabeceras de usuario enviadas por el cliente y establece `X-Usuario-Id` y `X-Usuario-Rol` desde los claims del token.

### Productos y categorías

- `GET /catalogo/productos?soloActivos=true`
- `GET /catalogo/productos?soloActivos=false` para administración.
- `GET /catalogo/productos/codigo/{codigo}`
- `POST`, `PUT` y `DELETE /catalogo/productos`
- `GET`, `POST`, `PUT` y `DELETE /catalogo/categorias`

El producto contiene `id`, `codigo`, `nombre`, `descripcion`, `precio`, `stock`, `stockCritico`, `categoriaId`, `imagen`, `estado`, `ofertaTipo` y `descuentoPorcentaje`.

### Usuarios y ubicación

- `POST /usuarios` — registro público; el backend fuerza rol `CLIENTE`.
- `GET /usuarios` — administrador.
- `PUT /usuarios/{id}` y `DELETE /usuarios/{id}` — administrador.
- `GET /usuarios/regiones`
- `GET /usuarios/regiones/{id}/comunas`
- `GET /usuarios/comunas`

El formulario de administración solicita contraseña inicial al crear un usuario. En una edición, si la contraseña llega vacía, el servicio conserva la existente.

### Blog y contacto

- `GET /contenido/articulos`
- `GET /contenido/articulos/{slug}`
- `POST /contenido/mensajes` — el frontend envía `mensaje` y el adaptador lo traduce a `comentario`, que es el nombre del campo del backend.

El frontend transforma `slug` en el identificador de ruta y separa el contenido del artículo en párrafos.

### Pedidos

El frontend conserva el carrito en `localStorage`, pero no mantiene una copia local del catálogo. Al confirmar la compra:

```json
{
  "items": [
    { "productoId": 1, "cantidad": 2 }
  ],
  "simularRechazo": false,
  "entrega": {
    "nombre": "Nombre",
    "apellidos": "Apellidos",
    "correo": "cliente@gmail.com",
    "telefono": "+56912345678",
    "direccion": "Calle y número",
    "departamento": "",
    "referencia": "",
    "regionId": 1,
    "region": "Región Metropolitana",
    "comunaId": 1,
    "comuna": "Santiago"
  }
}
```

El backend obtiene el usuario desde el JWT, vuelve a consultar los precios y el stock, calcula descuentos, registra el pedido y descuenta stock. El navegador no puede decidir el precio final.

- `POST /pedidos` — cliente o administrador.
- `GET /pedidos/usuario/{id}` — historial propio del cliente/administrador.
- `GET /pedidos` — administrador o vendedor, para el dashboard.

El estado `PAGADO` indica que el pago simulado fue aprobado; no representa un cobro real. El estado `RECHAZADO` no se incluye en los totales del dashboard.

## Cambios de compatibilidad del backend

Para que la interfaz existente pueda operar con los contratos disponibles se agregaron:

1. `GET/PUT /usuarios/perfil`, protegido por JWT, para consultar y actualizar el perfil propio.
2. Compatibilidad de correo `@duocuc.cl`, además de los dominios ya aceptados por el servicio de usuarios.
3. Campos de oferta en productos y cálculo de promociones en el servicio de pedidos.
4. Datos de entrega en el pedido para que el checkout y el historial compartan la misma información.
5. CORS para Vite en `localhost:5173` y `localhost:4173`.

## Límites

- Los pagos son simulados.
- El carrito y el token se guardan localmente en el navegador.
- El backend semilla tres regiones y siete comunas de demostración; el formulario muestra las ubicaciones que devuelve el servicio, no el catálogo territorial completo del archivo local anterior.
- No se ha configurado una pasarela de pagos ni una publicación productiva.
