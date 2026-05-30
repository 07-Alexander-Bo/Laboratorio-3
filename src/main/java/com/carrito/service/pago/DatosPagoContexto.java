package com.carrito.service.pago;

import lombok.Builder;
import lombok.Getter;

/**
 * Contexto de datos que se pasa a cada estrategia de pago.
 *
 * Contiene todos los campos posibles de cualquier método de pago.
 * Cada estrategia toma los que necesita e ignora el resto.
 * Se construye con el patrón Builder para mayor legibilidad.
 */
@Getter
@Builder
public class DatosPagoContexto {

    // ── Tarjeta (crédito / débito) ──────────────────────────────────────────
    private final String numeroTarjeta;   // últimos 4 dígitos para log
    private final String titularTarjeta;
    private final String cvv;
    private final String fechaExpiracion; // "MM/YY"

    // ── PayPal ──────────────────────────────────────────────────────────────
    private final String emailPaypal;
    private final String tokenPaypal;

    // ── Transferencia bancaria ───────────────────────────────────────────────
    private final String ibanOrigen;
    private final String nombreBanco;
}
