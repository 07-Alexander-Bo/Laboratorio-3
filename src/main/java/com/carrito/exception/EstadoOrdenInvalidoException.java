package com.carrito.exception;

import com.carrito.model.EstadoOrden;

public class EstadoOrdenInvalidoException extends RuntimeException {

    public EstadoOrdenInvalidoException(Long ordenId, EstadoOrden estadoActual, String operacion) {
        super(String.format(
                "No se puede ejecutar '%s' sobre la orden %d en estado '%s'.",
                operacion, ordenId, estadoActual
        ));
    }
}
