package com.carrito.controller;

import com.carrito.dto.CrearOrdenDTO;
import com.carrito.dto.OrdenDTO;
import com.carrito.service.OrdenService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * Controlador REST para la gestión de órdenes.
 *
 * Endpoints:
 *   POST   /api/ordenes              → crearOrden()
 *   GET    /api/ordenes/{id}         → obtenerOrden()
 *   PATCH  /api/ordenes/{id}/cancelar → cancelarOrden()
 */
@RestController
@RequestMapping("/api/ordenes")
@RequiredArgsConstructor
public class OrdenController {

    private final OrdenService ordenService;

    /**
     * Crea una orden a partir de un carrito con ítems.
     * La orden queda en estado PENDIENTE hasta que se procese el pago.
     *
     * @return 201 Created con OrdenDTO
     */
    @PostMapping
    public ResponseEntity<OrdenDTO> crearOrden(@Valid @RequestBody CrearOrdenDTO request) {
        OrdenDTO orden = ordenService.crearOrden(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(orden);
    }

    /**
     * Consulta el estado y contenido de una orden.
     *
     * @return 200 OK con OrdenDTO
     */
    @GetMapping("/{id}")
    public ResponseEntity<OrdenDTO> obtenerOrden(@PathVariable Long id) {
        return ResponseEntity.ok(ordenService.obtenerOrden(id));
    }

    /**
     * Cancela una orden en estado PENDIENTE o FALLIDA.
     *
     * @return 200 OK con OrdenDTO actualizada
     */
    @PatchMapping("/{id}/cancelar")
    public ResponseEntity<OrdenDTO> cancelarOrden(@PathVariable Long id) {
        return ResponseEntity.ok(ordenService.cancelarOrden(id));
    }
}
