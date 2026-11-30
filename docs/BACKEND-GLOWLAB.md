# Backend GLOWLAB Skincare
Arquitectura basada en el proyecto de referencia indicado: https://github.com/JoaquinR0jas/proyecto-tienda-microservicios-backup (rama main). Se reimplementa la estructura y los flujos con el dominio de GLOWLAB; no se trasladan los datos de ropa. El Control 1 sigue intacto: Flask, templates y JavaScript. La API todavía no está conectada a las pantallas existentes.

## Módulos
Eureka (8761), API Gateway (8080), auth-service (8091), ms-usuarios (8090), ms-catalogo (8081), ms-pedidos (8087), ms-pagos (8086), ms-contenido (8083). Java 21, Spring Boot 3.5.14, Spring Cloud 2025.0.2, Maven, JPA, MySQL, OpenFeign, JWT, Swagger. Cada servicio de datos usa una base glowlab separada. El carrito permanece en el navegador como en el ejemplo. No se agregan envíos, cobros reales ni nuevos productos.

## Ejecutar
1. Copiar .env.example a .env, asignar DB_PASSWORD y JWT_SECRET (mínimo 32 bytes aleatorios; no compartir). Opcionalmente asignar GLOWLAB_DEMO_PASSWORD para cargar las cuatro cuentas de prueba con una contraseña elegida localmente.
2. docker compose up --build -d
3. Verificar servicios en http://localhost:8761 y Swagger en http://localhost:8080/swagger-ui.html.
4. Con Java 21 y Maven: mvn test (las pruebas de integración con MySQL requieren configuración adicional). Se incluyen pruebas unitarias de catálogo, JWT y pagos simulados. No se han ejecutado las pruebas, la compilación ni los contenedores en este entorno.

## Rutas
- POST /api/v1/auth/login con email y password, GET /api/v1/auth/validate?token=..., POST /api/v1/auth/refresh con token
- GET/POST /api/v1/usuarios; GET/PUT/DELETE /api/v1/usuarios/{id}; GET /api/v1/usuarios/regiones, /comunas, /regiones/{id}/comunas.
- GET/POST /api/v1/catalogo/productos; GET/PUT/DELETE /api/v1/catalogo/productos/{id}; GET /api/v1/catalogo/productos/codigo/{codigo}, /criticos. CRUD categorías en /api/v1/catalogo/categorias.
- GET /api/v1/contenido/articulos y /articulos/{slug}; POST/GET /api/v1/contenido/mensajes; DELETE /mensajes/{id}.
- POST /api/v1/pedidos con {"items":[{"productoId":1,"cantidad":1}],"simularRechazo":false}; GET /api/v1/pedidos, /{id}, /usuario/{id}.
- GET /api/v1/pagos/pedido/{id}, /usuario/{id}, /boletas, /boletas/{id}, /boletas/pedido/{id}.
- En rutas protegidas enviar Authorization: Bearer TOKEN. El Gateway bloquea rutas internas de autenticación de usuarios, descuento de stock y proceso de pago.
- Los contratos de la API usan email, rol (ADMIN/VENDEDOR/CLIENTE), estado (ACTIVO/INACTIVO) e IDs numéricos, como el ejemplo. El frontend original usa correo, rolId y códigos: se debe adaptar al consumir la API.
- Pagos y boletas son exclusivamente simulados, sin validez tributaria. Falta recuperación distribuida si un servicio falla tras descontar stock; no utilizar para pagos reales.

## Datos iniciales
Se conservan 7 categorías, 8 productos, 3 regiones, 7 comunas, 3 artículos de blog y las cuentas de prueba (activadas solo con la variable indicada). Las imágenes mantienen las rutas del frontend original.
## Integración con React (Vite)

El API Gateway permite CORS desde `http://localhost:5173` y `http://127.0.0.1:5173` (Vite dev), además de `http://localhost:4173` y `http://127.0.0.1:4173` (preview). Configura `VITE_API_URL=http://localhost:8080/api/v1` en el frontend. El código fuente React (`frontend/src` y `frontend/index.html`) no está presente en esta rama del repositorio; solo se encuentran `package.json`, configuración antigua y reportes de cobertura. Por eso no se pueden enlazar de forma segura las páginas y componentes existentes hasta incorporar esos archivos.

### Contratos para el cliente React
- Login: `POST /auth/login` con `{ email, password }`; respuesta `{ token, tipo, usuario: { id, run, nombre, apellidos, email, rol, estado } }`.
- Catálogo: `GET /catalogo/productos?soloActivos=true` y `GET /catalogo/categorias`. La API devuelve `estado` como `ACTIVO`/`INACTIVO`, y usa `id` numérico además de `codigo`.
- Blog: `GET /contenido/articulos`.
- Registro: `POST /usuarios` con `run`, `nombre`, `apellidos`, `email`, `password`, `fechaNacimiento`, `regionId`, `comunaId`, `direccion`.
- Pedido: `POST /pedidos` con `{ items: [{ productoId, cantidad }], simularRechazo: false }`; requiere token de un rol autorizado. El carrito del navegador se debe convertir de `codigo` a `productoId` antes de enviar.

No enviar contraseñas ni tokens al repositorio. Los pagos de este backend son simulados.
