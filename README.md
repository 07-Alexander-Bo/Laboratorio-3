# Carrito de Compras — Spring Boot

API REST de carrito de compras con **gestión de órdenes** y **procesamiento de pagos** (patrón Strategy).
Construida con Spring Boot 3, Spring Data JPA y H2 (dev) / PostgreSQL (prod).

---

## Arquitectura

```
com.carrito/
├── model/
│   ├── Carrito, ItemCarrito, Producto   # Módulo carrito (original)
│   ├── Orden, EstadoOrden               # Módulo orden (nuevo)
│   ├── Pago, MetodoPago                 # Módulo pago (nuevo)
│   └── ResultadoPago                    # Value Object del resultado de pago
├── repository/
│   ├── CarritoRepository, ProductoRepository
│   ├── OrdenRepository, PagoRepository  # nuevos
├── service/
│   ├── CarritoService, ProductoService
│   ├── OrdenService                     # nuevo
│   ├── PagoService                      # Contexto del patrón Strategy (nuevo)
│   └── pago/                            # Patrón Strategy (nuevo)
│       ├── EstrategiaPago               # Interfaz (Strategy)
│       ├── PagoStrategyFactory          # Selección de estrategia por MetodoPago
│       ├── DatosPagoContexto            # Datos pasados a cada estrategia
│       ├── TarjetaCreditoStrategy
│       ├── TarjetaDebitoStrategy
│       ├── PaypalStrategy
│       └── TransferenciaBancariaStrategy
├── controller/
│   ├── CarritoController, ProductoController
│   ├── OrdenController                  # nuevo
│   └── PagoController                   # nuevo
├── dto/
│   ├── CrearOrdenDTO, OrdenDTO          # nuevos
│   └── ProcesarPagoDTO, PagoDTO        # nuevos
└── exception/
    ├── GlobalExceptionHandler           # actualizado
    ├── OrdenYaExisteException           # nuevo
    ├── EstadoOrdenInvalidoException     # nuevo
    └── MetodoPagoNoSoportadoException   # nuevo
```

### Diagrama de entidades

```
producto          carrito           item_carrito
─────────         ────────          ─────────────
id (PK)           id (PK)           id (PK)
nombre            fecha_creacion    cantidad
precio                              precio_unitario
stock                               carrito_id (FK)
                                    producto_id (FK)

orden             pago
─────────         ──────────────────
id (PK)           id (PK)
carrito_id (FK)   orden_id (FK)
nombre_cliente    metodo_pago
total             monto
estado            exitoso
fecha_creacion    referencia_pasarela
fecha_actualizacion mensaje
                  fecha_pago
```

### Patrón Strategy — Pago

```
         EstrategiaPago (interfaz)
              │
    ┌─────────┼─────────┬──────────────────────┐
    │         │         │                      │
TarjetaCredito TarjetaDebito PaypalStrategy TransferenciaBancaria
Strategy     Strategy                      Strategy

PagoStrategyFactory  →  selecciona por MetodoPago
PagoService          →  contexto: delega en la estrategia obtenida
```

**¿Por qué Strategy y no otro patrón?**
- Cada método de pago tiene un algoritmo completamente distinto (tarjeta valida CVV/fecha, PayPal usa token OAuth, transferencia valida IBAN). Template Method forzaría herencia innecesaria; Chain of Responsibility implica un único handler entre varios candidatos, no aplica.
- Strategy permite agregar un nuevo método (ej. criptomoneda) creando solo una clase nueva anotada con `@Component`, sin tocar PagoService ni la Factory. Cumple OCP (abierto para extensión, cerrado para modificación).

---

## Flujo completo de compra

```
1. POST /api/carritos                       → Crear carrito
2. POST /api/carritos/agregar-producto      → Agregar productos
3. POST /api/ordenes                        → Crear orden (estado PENDIENTE)
4. POST /api/pagos                          → Procesar pago
         ├── exitoso → orden PAGADA
         └── fallido → orden FALLIDA (se puede reintentar)
```

---

## Endpoints REST

### Productos
| Método | URL | Descripción |
|--------|-----|-------------|
| GET | `/api/productos` | Listar todos |
| GET | `/api/productos/{id}` | Obtener uno |
| POST | `/api/productos` | Crear |
| PUT | `/api/productos/{id}` | Actualizar |
| DELETE | `/api/productos/{id}` | Eliminar |

### Carritos
| Método | URL | Descripción |
|--------|-----|-------------|
| POST | `/api/carritos` | Crear carrito vacío |
| POST | `/api/carritos/agregar-producto` | Agregar producto |
| GET | `/api/carritos/{id}` | Ver carrito con ítems |
| GET | `/api/carritos/{id}/total` | Solo el total |

### Órdenes
| Método | URL | Descripción |
|--------|-----|-------------|
| POST | `/api/ordenes` | Crear orden desde carrito |
| GET | `/api/ordenes/{id}` | Consultar orden |
| PATCH | `/api/ordenes/{id}/cancelar` | Cancelar orden |

### Pagos
| Método | URL | Descripción |
|--------|-----|-------------|
| POST | `/api/pagos` | Procesar pago (Strategy) |
| GET | `/api/pagos/historial/{ordenId}` | Historial de intentos |

---

## Ejemplos curl — Flujo completo

```bash
# 1. Crear carrito
curl -X POST http://localhost:8080/api/carritos

# 2. Agregar productos
curl -X POST http://localhost:8080/api/carritos/agregar-producto \
  -H "Content-Type: application/json" \
  -d '{"carritoId": 1, "productoId": 1, "cantidad": 1}'

curl -X POST http://localhost:8080/api/carritos/agregar-producto \
  -H "Content-Type: application/json" \
  -d '{"carritoId": 1, "productoId": 2, "cantidad": 2}'

# 3. Crear orden
curl -X POST http://localhost:8080/api/ordenes \
  -H "Content-Type: application/json" \
  -d '{"carritoId": 1, "nombreCliente": "Ana García"}'

# 4a. Pagar con tarjeta de crédito
curl -X POST http://localhost:8080/api/pagos \
  -H "Content-Type: application/json" \
  -d '{
    "ordenId": 1,
    "metodoPago": "TARJETA_CREDITO",
    "numeroTarjeta": "4111111111111111",
    "titularTarjeta": "Ana García",
    "cvv": "123",
    "fechaExpiracion": "12/27"
  }'

# 4b. Pagar con PayPal
curl -X POST http://localhost:8080/api/pagos \
  -H "Content-Type: application/json" \
  -d '{
    "ordenId": 1,
    "metodoPago": "PAYPAL",
    "emailPaypal": "ana@email.com",
    "tokenPaypal": "EC-TOKEN-XYZ"
  }'

# 4c. Pagar con transferencia bancaria
curl -X POST http://localhost:8080/api/pagos \
  -H "Content-Type: application/json" \
  -d '{
    "ordenId": 1,
    "metodoPago": "TRANSFERENCIA_BANCARIA",
    "ibanOrigen": "GT82AGRO00000000001234567890",
    "nombreBanco": "Banco Industrial"
  }'

# 5. Ver historial de pagos de la orden
curl http://localhost:8080/api/pagos/historial/1

# 6. Cancelar una orden pendiente
curl -X PATCH http://localhost:8080/api/ordenes/1/cancelar
```

### Respuesta ejemplo de POST /api/pagos

```json
{
  "pagoId": 1,
  "ordenId": 1,
  "metodoPago": "TARJETA_CREDITO",
  "monto": 950.99,
  "exitoso": true,
  "referenciaPasarela": "CC-A1B2C3D4",
  "mensaje": "Pago aprobado correctamente.",
  "fechaPago": "2026-05-29T10:35:00",
  "estadoOrden": "PAGADA"
}
```

---

## Ejecutar

```bash
cd carrito-fixed
./mvnw spring-boot:run
# API en http://localhost:8080
# Consola H2: http://localhost:8080/h2-console (JDBC: jdbc:h2:mem:carritobd)
```

```bash
./mvnw test
```
