package com.carrito.exception;

import com.carrito.model.MetodoPago;

public class MetodoPagoNoSoportadoException extends RuntimeException {

    public MetodoPagoNoSoportadoException(MetodoPago metodoPago) {
        super("Método de pago no soportado: " + metodoPago);
    }
}
