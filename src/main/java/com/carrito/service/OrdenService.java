package com.carrito.service;

import com.carrito.dto.CrearOrdenDTO;
import com.carrito.dto.ItemCarritoDTO;
import com.carrito.dto.OrdenDTO;
import com.carrito.exception.EstadoOrdenInvalidoException;
import com.carrito.exception.OrdenYaExisteException;
import com.carrito.exception.RecursoNoEncontradoException;
import com.carrito.model.*;
import com.carrito.repository.CarritoRepository;
import com.carrito.repository.OrdenRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Servicio de negocio para la gestión de órdenes.
 *
 * Flujo principal:
 *   1. Cliente tiene un carrito con ítems (ya procesado por CarritoService).
 *   2. Llama a crearOrden() → se genera la Orden en estado PENDIENTE.
 *   3. Llama a PagoService.procesarPago() → la Orden pasa a PAGADA o FALLIDA.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class OrdenService {

    private final OrdenRepository ordenRepository;
    private final CarritoRepository carritoRepository;

    /**
     * Crea una orden a partir de un carrito existente.
     *
     * Reglas de negocio:
     * - El carrito debe existir y tener al menos un ítem.
     * - Solo puede existir una orden por carrito.
     *
     * @param request DTO con carritoId y nombreCliente
     * @return OrdenDTO de la orden recién creada (estado PENDIENTE)
     */
    @Transactional
    public OrdenDTO crearOrden(CrearOrdenDTO request) {
        // 1. Verificar que el carrito existe y cargar sus ítems
        Carrito carrito = carritoRepository.findByIdWithItems(request.getCarritoId())
                .orElseThrow(() -> new RecursoNoEncontradoException("Carrito", request.getCarritoId()));

        // 2. El carrito no puede estar vacío
        if (carrito.getItems().isEmpty()) {
            throw new IllegalStateException(
                    "No se puede crear una orden con un carrito vacío (carritoId=" + request.getCarritoId() + ").");
        }

        // 3. Un carrito no puede tener más de una orden
        if (ordenRepository.existsByCarritoId(request.getCarritoId())) {
            throw new OrdenYaExisteException(request.getCarritoId());
        }

        // 4. Crear y persistir la orden
        Orden orden = new Orden();
        orden.setCarrito(carrito);
        orden.setNombreCliente(request.getNombreCliente());
        orden.setTotal(carrito.calcularTotal());
        // estado = PENDIENTE (asignado en @PrePersist)

        Orden guardada = ordenRepository.save(orden);
        log.info("Orden {} creada para carrito {} - Cliente: {} - Total: ${}",
                guardada.getId(), carrito.getId(), request.getNombreCliente(), guardada.getTotal());

        return mapearOrdenDTO(guardada);
    }

    /**
     * Obtiene una orden por su ID.
     */
    @Transactional(readOnly = true)
    public OrdenDTO obtenerOrden(Long ordenId) {
        Orden orden = ordenRepository.findByIdWithCarrito(ordenId)
                .orElseThrow(() -> new RecursoNoEncontradoException("Orden", ordenId));
        return mapearOrdenDTO(orden);
    }

    /**
     * Cancela una orden que está en estado PENDIENTE o FALLIDA.
     * Una orden PAGADA no puede cancelarse desde aquí (requeriría un proceso de reembolso).
     */
    @Transactional
    public OrdenDTO cancelarOrden(Long ordenId) {
        Orden orden = ordenRepository.findByIdWithCarrito(ordenId)
                .orElseThrow(() -> new RecursoNoEncontradoException("Orden", ordenId));

        if (orden.getEstado() == EstadoOrden.PAGADA || orden.getEstado() == EstadoOrden.CANCELADA) {
            throw new EstadoOrdenInvalidoException(ordenId, orden.getEstado(), "cancelar");
        }

        orden.setEstado(EstadoOrden.CANCELADA);
        Orden actualizada = ordenRepository.save(orden);
        log.info("Orden {} cancelada.", ordenId);

        return mapearOrdenDTO(actualizada);
    }

    // ─────────────────────── Acceso de paquete para PagoService ────────────────

    /**
     * Busca la entidad Orden por ID (para uso interno por PagoService).
     */
    @Transactional(readOnly = true)
    public Orden buscarEntidadOrden(Long ordenId) {
        return ordenRepository.findByIdWithCarrito(ordenId)
                .orElseThrow(() -> new RecursoNoEncontradoException("Orden", ordenId));
    }

    /**
     * Persiste los cambios de estado de una Orden (usado por PagoService).
     */
    @Transactional
    public Orden guardarOrden(Orden orden) {
        return ordenRepository.save(orden);
    }

    // ─────────────────────── Mapeos DTO ─────────────────────────────────────

    private OrdenDTO mapearOrdenDTO(Orden orden) {
        List<ItemCarritoDTO> items = orden.getCarrito().getItems().stream()
                .map(item -> new ItemCarritoDTO(
                        item.getProducto().getNombre(),
                        item.getCantidad(),
                        item.calcularSubtotal()
                ))
                .collect(Collectors.toList());

        return new OrdenDTO(
                orden.getId(),
                orden.getCarrito().getId(),
                orden.getNombreCliente(),
                orden.getTotal(),
                orden.getEstado(),
                orden.getFechaCreacion(),
                orden.getFechaActualizacion(),
                items
        );
    }
}
