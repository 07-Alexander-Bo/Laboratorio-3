package com.carrito.repository;

import com.carrito.model.Pago;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PagoRepository extends JpaRepository<Pago, Long> {

    /** Historial de intentos de pago para una orden. */
    List<Pago> findByOrdenIdOrderByFechaPagoDesc(Long ordenId);
}
