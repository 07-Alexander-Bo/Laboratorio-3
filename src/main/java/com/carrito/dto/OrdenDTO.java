package com.carrito.dto;

import com.carrito.model.EstadoOrden;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

/**
 * DTO de respuesta con la información completa de una Orden.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class OrdenDTO {

    private Long id;
    private Long carritoId;
    private String nombreCliente;
    private double total;
    private EstadoOrden estado;
    private LocalDateTime fechaCreacion;
    private LocalDateTime fechaActualizacion;
    private List<ItemCarritoDTO> items;
}
