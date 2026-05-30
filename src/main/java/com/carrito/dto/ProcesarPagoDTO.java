package com.carrito.dto;

import com.carrito.model.MetodoPago;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO de entrada para procesar el pago de una orden.
 *
 * Los campos opcionales se usan según el método de pago elegido:
 *   - TARJETA_CREDITO / TARJETA_DEBITO: numeroTarjeta, titularTarjeta, cvv, fechaExpiracion
 *   - PAYPAL: emailPaypal, tokenPaypal
 *   - TRANSFERENCIA_BANCARIA: ibanOrigen, nombreBanco
 */
@Data
@NoArgsConstructor
public class ProcesarPagoDTO {

    @NotNull(message = "El ID de la orden es obligatorio")
    private Long ordenId;

    @NotNull(message = "El método de pago es obligatorio")
    private MetodoPago metodoPago;

    // ── Tarjeta ──────────────────────────────────────────────────────────────
    private String numeroTarjeta;
    private String titularTarjeta;
    private String cvv;
    private String fechaExpiracion;

    // ── PayPal ───────────────────────────────────────────────────────────────
    private String emailPaypal;
    private String tokenPaypal;

    // ── Transferencia bancaria ────────────────────────────────────────────────
    private String ibanOrigen;
    private String nombreBanco;
}
