package com.carrito.dto;

import com.carrito.model.MetodoPago;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * DTO de respuesta con el resultado del intento de pago.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class PagoDTO {

    private Long pagoId;
    private Long ordenId;
    private MetodoPago metodoPago;
    private double monto;
    private boolean exitoso;
    private String referenciaPasarela;
    private String mensaje;
    private LocalDateTime fechaPago;
    private String estadoOrden;
}
