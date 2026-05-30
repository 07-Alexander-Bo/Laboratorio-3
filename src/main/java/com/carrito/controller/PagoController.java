package com.carrito.controller;

import com.carrito.dto.PagoDTO;
import com.carrito.dto.ProcesarPagoDTO;
import com.carrito.service.PagoService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Controlador REST para el procesamiento de pagos.
 *
 * Endpoints:
 *   POST /api/pagos                      → procesarPago()
 *   GET  /api/pagos/historial/{ordenId}  → historialPagos()
 */
@RestController
@RequestMapping("/api/pagos")
@RequiredArgsConstructor
public class PagoController {

    private final PagoService pagoService;

    /**
     * Procesa el pago de una orden aplicando la estrategia de pago elegida.
     * Si el pago falla, la orden queda en estado FALLIDA y puede reintentarse.
     *
     * @return 200 OK con PagoDTO (contiene si fue exitoso, referencia y estado final de la orden)
     */
    @PostMapping
    public ResponseEntity<PagoDTO> procesarPago(@Valid @RequestBody ProcesarPagoDTO request) {
        PagoDTO resultado = pagoService.procesarPago(request);
        return ResponseEntity.ok(resultado);
    }

    /**
     * Devuelve todos los intentos de pago realizados sobre una orden,
     * ordenados del más reciente al más antiguo.
     *
     * @return 200 OK con lista de PagoDTO
     */
    @GetMapping("/historial/{ordenId}")
    public ResponseEntity<List<PagoDTO>> historialPagos(@PathVariable Long ordenId) {
        return ResponseEntity.ok(pagoService.historialPagos(ordenId));
    }
}
