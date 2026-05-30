package com.carrito.service.pago;

import com.carrito.model.MetodoPago;
import com.carrito.model.ResultadoPago;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.UUID;

/**
 * Estrategia de pago con Tarjeta de Débito.
 *
 * A diferencia de la tarjeta de crédito, el débito verifica
 * fondos disponibles al momento del cobro (sin crédito diferido).
 */
@Slf4j
@Component
public class TarjetaDebitoStrategy implements EstrategiaPago {

    @Override
    public ResultadoPago procesarPago(double monto, DatosPagoContexto datos) {
        log.info("[Tarjeta Débito] Procesando pago de ${} para titular: {}",
                monto, datos.getTitularTarjeta());

        if (datos.getNumeroTarjeta() == null || datos.getNumeroTarjeta().isBlank()) {
            return ResultadoPago.rechazado("Número de tarjeta requerido.");
        }
        if (datos.getCvv() == null || datos.getCvv().length() < 3) {
            return ResultadoPago.rechazado("CVV inválido.");
        }
        if (monto <= 0) {
            return ResultadoPago.rechazado("El monto debe ser mayor a cero.");
        }

        // Simulación: débito siempre aprueba en sandbox
        String referencia = "DB-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        log.info("[Tarjeta Débito] Pago aprobado. Referencia: {}", referencia);

        return ResultadoPago.aprobado(referencia);
    }

    @Override
    public MetodoPago metodoPagoSoportado() {
        return MetodoPago.TARJETA_DEBITO;
    }
}
