package com.carrito.repository;

import com.carrito.model.Orden;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface OrdenRepository extends JpaRepository<Orden, Long> {

    /**
     * Busca una orden por su ID cargando el carrito y sus ítems
     * en una sola consulta (evita N+1).
     */
    @Query("""
            SELECT o FROM Orden o
            LEFT JOIN FETCH o.carrito c
            LEFT JOIN FETCH c.items i
            LEFT JOIN FETCH i.producto
            WHERE o.id = :id
            """)
    Optional<Orden> findByIdWithCarrito(@Param("id") Long id);

    /** Verifica si ya existe una orden para un carrito dado. */
    boolean existsByCarritoId(Long carritoId);

    /** Encuentra la orden asociada a un carrito. */
    Optional<Orden> findByCarritoId(Long carritoId);
}
