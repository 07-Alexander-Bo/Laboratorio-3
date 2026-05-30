package com.carrito.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO de entrada para crear una orden a partir de un carrito.
 */
@Data
@NoArgsConstructor
public class CrearOrdenDTO {

    @NotNull(message = "El ID del carrito es obligatorio")
    private Long carritoId;

    @NotBlank(message = "El nombre del cliente es obligatorio")
    private String nombreCliente;
}
