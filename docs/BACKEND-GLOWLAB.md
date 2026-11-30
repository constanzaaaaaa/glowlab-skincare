# Backend GLOWLAB Skincare

Arquitectura de microservicios con Java 21, Spring Boot, Spring Cloud, Maven, JPA, MySQL, OpenFeign, JWT y Swagger. El Control 1 (Flask, templates y JavaScript) se conserva como versión separada. El frontend React de `frontend/` consume ahora el API Gateway.

## Módulos

- Eureka: 8761
- API Gateway: 8080
- auth-service: 8091
- ms-usuarios: 8090
- ms-catalogo: 8081
- ms-pedidos: 8087
- ms-pagos: 8086
- ms-contenido: 8083

Cada microservicio de datos utiliza una base MySQL separada.

## Ejecutar

1. Copiar `.env.example` a `.env`.
2. Configurar `DB_PASSWORD` y `JWT_SECRET` (mínimo 32 bytes aleatorios). Opcionalmente configurar `GLOWLAB_DEMO_PASSWORD` para crear las cuentas iniciales con una contraseña elegida localmente.
3. Ejecutar `docker compose up --build -d`.
4. Verificar Eureka en `http://localhost:8761` y Swagger en `http://localhost:8080/swagger-ui.html`.
5. En otra terminal, iniciar React siguiendo `frontend/README.md`.

Con Java 21 y Maven se pueden ejecutar pruebas del backend con `mvn test`. Las pruebas que requieren MySQL necesitan los servicios configurados. No se declara aquí una ejecución que no haya sido comprobada en el entorno de desarrollo.

## Rutas principales

- Autenticación: `POST /api/v1/auth/login`, `POST /api/v1/auth/refresh`, `GET /api/v1/auth/validate`.
- Perfil autenticado: `GET/PUT /api/v1/usuarios/perfil`.
- Usuarios: `GET/POST /api/v1/usuarios`, `GET/PUT/DELETE /api/v1/usuarios/{id}`.
- Ubicación: `GET /api/v1/usuarios/regiones`, `/comunas`, `/regiones/{id}/comunas`.
- Productos: `GET/POST /api/v1/catalogo/productos`, `GET/PUT/DELETE /api/v1/catalogo/productos/{id}`, `GET /api/v1/catalogo/productos/codigo/{codigo}`.
- Categorías: CRUD en `/api/v1/catalogo/categorias`.
- Blog: `GET /api/v1/contenido/articulos`, `GET /api/v1/contenido/articulos/{slug}`.
- Contacto: `POST/GET /api/v1/contenido/mensajes`.
- Pedidos: `POST /api/v1/pedidos`, `GET /api/v1/pedidos`, `GET /api/v1/pedidos/usuario/{id}`.
- Pagos simulados: endpoints en `/api/v1/pagos`.

En las rutas protegidas se debe enviar `Authorization: Bearer TOKEN`. El API Gateway deriva `X-Usuario-Id` y `X-Usuario-Rol` de los claims JWT y elimina valores enviados directamente por el navegador.

## Contrato React

El frontend utiliza `VITE_API_URL=http://localhost:8080/api/v1` por defecto. Sus adaptadores HTTP están en `frontend/src/api/` y traducen los campos/enumeraciones del backend a la forma que ya utilizan las páginas React.

- El carrito permanece en el navegador; el catálogo y el stock siempre se consultan en el backend.
- Los pedidos se crean con IDs numéricos de producto y datos de entrega. El backend vuelve a calcular precios y promociones, registra la orden y descuenta stock.
- El servicio de pedidos admite ofertas `2x1` y `porcentaje`; el total se calcula en el servidor.
- El perfil propio dispone de `GET/PUT /usuarios/perfil`; el acceso se basa en el JWT.
- Se habilitó CORS para Vite en `localhost:5173` y `localhost:4173`.

Los detalles de los payloads y el mapeo están en `docs/INTEGRACION-REACT-BACKEND.md`.

## Datos iniciales y límites

Se conservan 7 categorías, 8 productos, 3 regiones, 7 comunas y 3 artículos de blog. Las cuentas de prueba se crean solo si `GLOWLAB_DEMO_PASSWORD` está configurada y la tabla de usuarios está vacía.

Los pagos y boletas son simulados, sin validez tributaria. El sistema no integra una pasarela de pago real y no debe utilizarse para transacciones o datos personales de producción.
