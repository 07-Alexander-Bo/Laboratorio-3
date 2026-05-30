package com.carrito.service.pago;

import com.carrito.model.MetodoPago;
import com.carrito.model.ResultadoPago;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.UUID;

/**
 * Estrategia de pago con Tarjeta de Crédito.
 *
 * Simula la comunicación con una pasarela de pago (ej. Stripe, Conekta).
 * En producción, aquí iría la llamada real a la API externa.
 */
@Slf4j
@Component
public class TarjetaCreditoStrategy implements EstrategiaPago {

    @Override
    public ResultadoPago procesarPago(double monto, DatosPagoContexto datos) {
        log.info("[Tarjeta Crédito] Procesando pago de ${} para titular: {}",
                monto, datos.getTitularTarjeta());

        // ── Validaciones de negocio ──────────────────────────────────────────
        if (datos.getNumeroTarjeta() == null || datos.getNumeroTarjeta().isBlank()) {
            return ResultadoPago.rechazado("Número de tarjeta requerido.");
        }
        if (datos.getCvv() == null || datos.getCvv().length() < 3) {
            return ResultadoPago.rechazado("CVV inválido.");
        }
        if (datos.getFechaExpiracion() == null || datos.getFechaExpiracion().isBlank()) {
            return ResultadoPago.rechazado("Fecha de expiración requerida.");
        }
        if (monto <= 0) {
            return ResultadoPago.rechazado("El monto debe ser mayor a cero.");
        }

        // ── Simulación: llamada a pasarela externa ───────────────────────────
        // En producción: stripeClient.charge(...)
        String referencia = "CC-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        log.info("[Tarjeta Crédito] Pago aprobado. Referencia: {}", referencia);

        return ResultadoPago.aprobado(referencia);
    }

    @Override
    public MetodoPago metodoPagoSoportado() {
        return MetodoPago.TARJETA_CREDITO;
    }
}
