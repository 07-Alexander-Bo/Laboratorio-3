package com.carrito.service.pago;

import com.carrito.model.MetodoPago;
import com.carrito.model.ResultadoPago;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.UUID;

/**
 * Estrategia de pago con PayPal.
 *
 * En lugar de datos de tarjeta, requiere email y token de sesión PayPal.
 * Demuestra cómo Strategy permite algoritmos completamente distintos
 * sin tocar el servicio orquestador.
 */
@Slf4j
@Component
public class PaypalStrategy implements EstrategiaPago {

    @Override
    public ResultadoPago procesarPago(double monto, DatosPagoContexto datos) {
        log.info("[PayPal] Procesando pago de ${} para cuenta: {}", monto, datos.getEmailPaypal());

        if (datos.getEmailPaypal() == null || !datos.getEmailPaypal().contains("@")) {
            return ResultadoPago.rechazado("Email de PayPal inválido.");
        }
        if (datos.getTokenPaypal() == null || datos.getTokenPaypal().isBlank()) {
            return ResultadoPago.rechazado("Token de sesión PayPal requerido.");
        }
        if (monto <= 0) {
            return ResultadoPago.rechazado("El monto debe ser mayor a cero.");
        }

        // Simulación: llamada a PayPal Orders API v2
        // En producción: paypalClient.captureOrder(datos.getTokenPaypal(), monto)
        String referencia = "PP-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        log.info("[PayPal] Pago aprobado. Referencia: {}", referencia);

        return ResultadoPago.aprobado(referencia);
    }

    @Override
    public MetodoPago metodoPagoSoportado() {
        return MetodoPago.PAYPAL;
    }
}
