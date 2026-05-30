package com.carrito.service.pago;

import com.carrito.exception.MetodoPagoNoSoportadoException;
import com.carrito.model.MetodoPago;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * Factory que selecciona la EstrategiaPago adecuada según el MetodoPago.
 *
 * Spring inyecta automáticamente todas las implementaciones de EstrategiaPago
 * registradas como beans. El mapa se construye una sola vez al arrancar,
 * usando metodoPagoSoportado() como clave — O(1) en cada búsqueda.
 *
 * Para agregar un nuevo método de pago basta con:
 *   1. Crear la clase que implementa EstrategiaPago y anotarla con @Component.
 *   2. Agregar el valor al enum MetodoPago.
 * ¡No hay que tocar esta clase ni PagoService!
 */
@Component
public class PagoStrategyFactory {

    private final Map<MetodoPago, EstrategiaPago> estrategias;

    public PagoStrategyFactory(List<EstrategiaPago> listaEstrategias) {
        this.estrategias = listaEstrategias.stream()
                .collect(Collectors.toMap(EstrategiaPago::metodoPagoSoportado, Function.identity()));
    }

    /**
     * Devuelve la estrategia registrada para el método de pago indicado.
     *
     * @param metodoPago método elegido por el cliente
     * @return la EstrategiaPago correspondiente
     * @throws MetodoPagoNoSoportadoException si el método no tiene estrategia registrada
     */
    public EstrategiaPago obtener(MetodoPago metodoPago) {
        EstrategiaPago estrategia = estrategias.get(metodoPago);
        if (estrategia == null) {
            throw new MetodoPagoNoSoportadoException(metodoPago);
        }
        return estrategia;
    }
}
