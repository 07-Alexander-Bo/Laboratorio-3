package com.carrito.exception;

public class OrdenYaExisteException extends RuntimeException {

    public OrdenYaExisteException(Long carritoId) {
        super("Ya existe una orden para el carrito con ID: " + carritoId);
    }
}
