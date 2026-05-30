package com.carrito.model;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * Objeto de valor (Value Object) que encapsula el resultado
 * devuelto por cualquier estrategia de pago.
 *
 * Es inmutable: se construye una sola vez y no se modifica.
 */
@Getter
@AllArgsConstructor
public class ResultadoPago {

    private final boolean exitoso;
    private final String referenciaPasarela;
    private final String mensaje;

    // ── Constructores semánticos (factory methods) ──────────────────────────

    public static ResultadoPago aprobado(String referencia) {
        return new ResultadoPago(true, referencia, "Pago aprobado correctamente.");
    }

    public static ResultadoPago rechazado(String motivo) {
        return new ResultadoPago(false, null, motivo);
    }
}
