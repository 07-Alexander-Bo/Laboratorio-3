package com.carrito.service.pago;

import com.carrito.model.MetodoPago;
import com.carrito.model.ResultadoPago;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.UUID;

/**
 * Estrategia de pago por Transferencia Bancaria.
 *
 * Valida el IBAN de origen y registra la referencia de transferencia.
 * Suele tener tiempos de procesamiento más largos (aquí simulados).
 */
@Slf4j
@Component
public class TransferenciaBancariaStrategy implements EstrategiaPago {

    private static final int IBAN_MIN_LENGTH = 15;

    @Override
    public ResultadoPago procesarPago(double monto, DatosPagoContexto datos) {
        log.info("[Transferencia] Procesando pago de ${} desde IBAN: {}",
                monto, datos.getIbanOrigen());

        if (datos.getIbanOrigen() == null || datos.getIbanOrigen().length() < IBAN_MIN_LENGTH) {
            return ResultadoPago.rechazado("IBAN de origen inválido o demasiado corto.");
        }
        if (datos.getNombreBanco() == null || datos.getNombreBanco().isBlank()) {
            return ResultadoPago.rechazado("Nombre del banco de origen requerido.");
        }
        if (monto <= 0) {
            return ResultadoPago.rechazado("El monto debe ser mayor a cero.");
        }

        // Simulación: notificación a sistema bancario SWIFT/SEPA
        String referencia = "TB-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        log.info("[Transferencia] Transferencia registrada. Referencia: {}", referencia);

        return ResultadoPago.aprobado(referencia);
    }

    @Override
    public MetodoPago metodoPagoSoportado() {
        return MetodoPago.TRANSFERENCIA_BANCARIA;
    }
}
