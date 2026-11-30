# GLOWLAB Skincare — complemento ERS React (Evaluación Parcial 2)

Este documento complementa `docs/Especificacion-GLOWLAB.md`, el ERS original.
Describe la versión de React en la rama `migracion-react-profesor`, siguiendo los ejemplos 027, 033, 034, 037, 040 y 047 del profesor.

## Objetivo

Migrar las páginas HTML/Jinja a componentes React reutilizables con Bootstrap responsivo, gestión de props/estado, navegación, administración, carrito y pruebas unitarias Jasmine/Karma.

## Arquitectura

- **Frontend:** Vite + React + React Router + React-Bootstrap, contextos Auth/Cart y páginas públicas/administrativas.
- **Datos simulados:** `frontend/src/data/datosIniciales.js` representa la fuente inicial de datos del anexo 040.
- **Persistencia CRUD:** `frontend/src/storage/persistencia.js` guarda colecciones como JSON en `localStorage`; `storage/productos.js` y `storage/usuarios.js` implementan alta, consulta, edición y eliminación.
- **Otras funciones:** `storage/carrito.js` registra pedidos de demostración, descuenta stock y vacía carrito; `storage/pedidos.js` calcula estadísticas y filtra el historial por RUN. `storage/otros.js` ofrece blog, contacto y catálogos.
- **Componentes React:** `src/api/` expone las mismas funciones usadas por las páginas, ahora conectadas a la capa JavaScript simulada en vez de Axios/Flask. Los contextos se actualizan con los cambios del almacenamiento.
- **Referencia a los RAR reales 033 y 034:** la estructura general de `src/` permanece equivalente a Nexo Gaming; el catálogo se divide en `atoms/` → `molecules/` → `organisms/`, siguiendo `ListaRecetas` del ejemplo 034. La comparación por carpetas y archivos se documenta en `docs/Comparacion-Ejemplos-Profesor.md`.
- **Recursos visuales:** `frontend/public/static/img` contiene copias de las imágenes originales. React se inicia solo con Vite, sin ejecutar Python.
- **Código preservado:** `app.py`, `templates/`, `static/`, `run_react_api.py`, `glowlab_api/` y SQLite se conservan sin borrarlos; **no se utilizan como fuente de datos por defecto del frontend React**.
- **Pruebas:** Jasmine/Karma + Webpack/Babel/ChromeHeadless. `karma-coverage` procede del material 037.

## Requisitos funcionales

| ID | Requisito | Implementación |
|---|---|---|
| RF-01 | Mostrar productos y filtrar catálogo | `pages/Productos.jsx`, `storage/productos.js` |
| RF-02 | Ver detalles y stock | `pages/ProductoDetalle.jsx` |
| RF-03 | Agregar, modificar, retirar productos del carrito | `context/CartContext.jsx`, `storage/carrito.js` |
| RF-04 | Confirmar una compra simulada | `pages/Carrito.jsx`, `storage/carrito.js` |
| RF-05 | Registrar e iniciar/cerrar sesión | `pages/Registro.jsx`, `pages/Login.jsx`, `storage/usuarios.js` |
| RF-06 | Restringir menú y rutas por rol simulado | `ProtectedRoute.jsx`, `AuthContext.jsx`, funciones de CRUD |
| RF-07 | CRUD de productos como administrador | `pages/admin/AdminProductos.jsx`, `AdminProductoForm.jsx`, `storage/productos.js` |
| RF-08 | CRUD de usuarios como administrador | `pages/admin/AdminUsuarios.jsx`, `AdminUsuarioForm.jsx`, `storage/usuarios.js` |
| RF-09 | Blog y detalle | `pages/Blog.jsx`, `BlogDetalle.jsx`, `storage/otros.js` |
| RF-10 | Contacto con persistencia local | `pages/Contacto.jsx`, `storage/otros.js` |
| RF-11 | Navegación y visualización responsiva | `NavBar.jsx`, componentes React-Bootstrap |
| RF-12 | Conservación de datos al recargar | `storage/persistencia.js` y `localStorage` |
| RF-13 | Registrar una compra vinculada al usuario, con fecha, ítems, total y descuento de stock | `storage/carrito.js`, `storage/persistencia.js` |
| RF-14 | Consultar únicamente el historial de compras del usuario autenticado | `pages/MisCompras.jsx`, `storage/pedidos.js`, `ProtectedRoute.jsx` |
| RF-15 | Generar indicadores y reporte CSV de ventas simuladas por período | `pages/admin/AdminPanel.jsx`, `storage/pedidos.js` |

## Requisitos no funcionales y límites

- **RNF-01:** Interfaz responsiva mediante componentes Bootstrap y clases `Row`/`Col`/`Container`.
- **RNF-02:** Componentes con responsabilidad clara, `props` y estado React; evitar manipulación manual del DOM.
- **RNF-03:** Operaciones CRUD y sesión simuladas en el cliente para fines académicos; **no usar para datos personales reales, autenticación segura ni producción**. Los hashes en navegador no equivalen a seguridad de servidor.
- **RNF-04:** `localStorage` persiste en el navegador/perfil actual, pero no se sincroniza con SQLite ni otros usuarios/dispositivos. Los informes y el historial reflejan únicamente ventas simuladas de ese navegador; no es un servicio backend.
- **RNF-05:** Las pruebas automatizadas verifican lógica, componentes y persistencia. La cobertura depende de los archivos realmente instrumentados.

## Criterios de aceptación y evidencias en Windows

1. **Verificado parcialmente:** React se observa funcionando en `localhost:5173` (pantalla inicial).
2. **Verificado en la portada:** se ven las imágenes de cuatro productos destacados de `frontend/public/static/img`.
3. El catálogo, detalle, carrito, registro, login y panel administrativo siguen funcionando.
4. Crear/editar/borrar un producto y un usuario conserva el resultado al recargar.
5. Una cuenta no administradora no puede realizar CRUD administrativo mediante las funciones JS.
6. El diseño se adapta a móvil y escritorio.
7. **Verificado históricamente:** `npm.cmd test` aprobó **35/35 casos** en ChromeHeadless 155 / Windows 10 (captura del 18-10-2026). La suite actual se redujo a **10 casos** según la rúbrica 049. **Pendiente:** ejecutar esos diez y documentar el resultado actual.
8. `npm.cmd run test:coverage` debe generar una medición nueva para las **10 pruebas**, sin reutilizar los porcentajes históricos de 35 casos.

## Validación manual adicional pendiente

- Iniciar sesión y realizar una compra: confirmar que aparece una orden `PED-...` en `/mis-compras` y que el stock disminuye.
- Cambiar a una segunda cuenta: comprobar que solo se visualiza su propio historial.
- Iniciar sesión como administrador: revisar dashboard, filtro de períodos, venta acumulada, ranking y descarga CSV; con cero pedidos debe mostrar cero y no inventar ventas.
- Probar registro con datos inválidos, correo duplicado, RUN inválido y cuenta válida.
- Ejecutar exactamente **10 pruebas Jasmine** sin aumentar la cantidad acordada, y generar una nueva cobertura.

**Estado:** funcionalidades implementadas a nivel de código en la rama de migración; todavía no se han ejecutado manualmente en Windows después de estos cambios. No declarar como verificados los criterios que no se han observado.

## Fuera de alcance

Pagos reales, autenticación segura para producción, sincronización con SQLite, bases de datos multiusuario compartidas y la publicación en la rama `main`.


---

# Addendum: integración con microservicios

La versión React se conecta ahora al API Gateway de Spring Boot. Los microservicios son la fuente de verdad para productos, categorías, usuarios, artículos, mensajes y pedidos.

- El frontend utiliza Axios desde `src/api/` y `VITE_API_URL`.
- La sesión se valida con JWT; el perfil propio se consulta y actualiza mediante el endpoint protegido `/usuarios/perfil`.
- El carrito continúa en el navegador hasta confirmar la compra.
- El backend calcula el total, aplica las ofertas y descuenta stock al registrar el pedido.
- El pago sigue siendo una simulación académica.

Los módulos `src/storage/` se conservan para las pruebas y la versión local histórica, pero las páginas de la tienda consumen los adaptadores HTTP.
Consulta `INTEGRACION-REACT-BACKEND.md` para rutas, payloads y puesta en marcha.
