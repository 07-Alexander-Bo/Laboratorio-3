package com.carrito.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

/**
 * Entidad Pago — registra el intento de pago realizado sobre una Orden.
 *
 * Un pago puede ser exitoso o fallido. Si falla, se puede intentar de nuevo
 * con el mismo u otro método, generando un nuevo registro de Pago.
 */
@Entity
@Table(name = "pago")
@Getter
@Setter
@NoArgsConstructor
public class Pago {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "orden_id", nullable = false)
    private Orden orden;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private MetodoPago metodoPago;

    @Column(nullable = false)
    private double monto;

    /** true = pago aprobado, false = pago rechazado/fallido */
    @Column(nullable = false)
    private boolean exitoso;

    /** Referencia externa devuelta por la pasarela (ej. ID de transacción). */
    private String referenciaPasarela;

    /** Mensaje descriptivo del resultado (aprobado, fondos insuficientes, etc.). */
    @Column(nullable = false)
    private String mensaje;

    @Column(nullable = false, updatable = false)
    private LocalDateTime fechaPago;

    @PrePersist
    private void prePersist() {
        this.fechaPago = LocalDateTime.now();
    }
}
