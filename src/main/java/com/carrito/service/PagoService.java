package com.carrito.service;

import com.carrito.dto.PagoDTO;
import com.carrito.dto.ProcesarPagoDTO;
import com.carrito.exception.EstadoOrdenInvalidoException;
import com.carrito.model.*;
import com.carrito.repository.PagoRepository;
import com.carrito.service.pago.DatosPagoContexto;
import com.carrito.service.pago.EstrategiaPago;
import com.carrito.service.pago.PagoStrategyFactory;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Servicio orquestador del proceso de pago.
 *
 * Este servicio es el CONTEXTO del patrón Strategy:
 *   1. Recibe la solicitud de pago con el método elegido.
 *   2. Delega en PagoStrategyFactory para obtener la estrategia correcta.
 *   3. Ejecuta la estrategia → obtiene ResultadoPago.
 *   4. Persiste el intento de Pago.
 *   5. Actualiza el estado de la Orden (PAGADA / FALLIDA).
 *
 * PagoService no sabe nada sobre tarjetas, PayPal ni transferencias.
 * Esa lógica vive en las implementaciones de EstrategiaPago.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class PagoService {

    private final PagoStrategyFactory strategyFactory;
    private final PagoRepository pagoRepository;
    private final OrdenService ordenService;

    /**
     * Procesa el pago de una orden aplicando la estrategia correspondiente.
     *
     * Reglas de negocio:
     * - Solo se puede pagar una orden en estado PENDIENTE o FALLIDA
     *   (permite reintentar si el primer intento falló).
     * - Si el pago es exitoso → Orden pasa a PAGADA.
     * - Si el pago falla → Orden pasa a FALLIDA (permite reintento).
     *
     * @param request DTO con ordenId, metodoPago y datos específicos de la pasarela
     * @return PagoDTO con el resultado del intento de pago
     */
    @Transactional
    public PagoDTO procesarPago(ProcesarPagoDTO request) {
        // 1. Cargar la orden
        Orden orden = ordenService.buscarEntidadOrden(request.getOrdenId());

        // 2. Validar estado: solo PENDIENTE o FALLIDA permiten pago
        if (orden.getEstado() == EstadoOrden.PAGADA || orden.getEstado() == EstadoOrden.CANCELADA) {
            throw new EstadoOrdenInvalidoException(orden.getId(), orden.getEstado(), "pagar");
        }

        // 3. Obtener la estrategia de pago (patrón Strategy via Factory)
        EstrategiaPago estrategia = strategyFactory.obtener(request.getMetodoPago());

        // 4. Construir el contexto con los datos de pago
        DatosPagoContexto contexto = DatosPagoContexto.builder()
                .numeroTarjeta(request.getNumeroTarjeta())
                .titularTarjeta(request.getTitularTarjeta())
                .cvv(request.getCvv())
                .fechaExpiracion(request.getFechaExpiracion())
                .emailPaypal(request.getEmailPaypal())
                .tokenPaypal(request.getTokenPaypal())
                .ibanOrigen(request.getIbanOrigen())
                .nombreBanco(request.getNombreBanco())
                .build();

        // 5. Ejecutar la estrategia → resultado del intento de pago
        log.info("Procesando pago de la orden {} con método {} - Monto: ${}",
                orden.getId(), request.getMetodoPago(), orden.getTotal());
        ResultadoPago resultado = estrategia.procesarPago(orden.getTotal(), contexto);

        // 6. Registrar el intento de pago en la base de datos
        Pago pago = new Pago();
        pago.setOrden(orden);
        pago.setMetodoPago(request.getMetodoPago());
        pago.setMonto(orden.getTotal());
        pago.setExitoso(resultado.isExitoso());
        pago.setReferenciaPasarela(resultado.getReferenciaPasarela());
        pago.setMensaje(resultado.getMensaje());
        Pago pagoPersistido = pagoRepository.save(pago);

        // 7. Actualizar el estado de la orden según el resultado
        orden.setEstado(resultado.isExitoso() ? EstadoOrden.PAGADA : EstadoOrden.FALLIDA);
        orden.getPagos().add(pagoPersistido);
        ordenService.guardarOrden(orden);

        log.info("Resultado del pago para orden {}: {} - {}",
                orden.getId(), resultado.isExitoso() ? "APROBADO" : "RECHAZADO", resultado.getMensaje());

        return new PagoDTO(
                pagoPersistido.getId(),
                orden.getId(),
                pagoPersistido.getMetodoPago(),
                pagoPersistido.getMonto(),
                pagoPersistido.isExitoso(),
                pagoPersistido.getReferenciaPasarela(),
                pagoPersistido.getMensaje(),
                pagoPersistido.getFechaPago(),
                orden.getEstado().name()
        );
    }

    /**
     * Devuelve el historial de intentos de pago para una orden.
     */
    @Transactional(readOnly = true)
    public List<PagoDTO> historialPagos(Long ordenId) {
        // Verificar que la orden existe
        ordenService.buscarEntidadOrden(ordenId);

        return pagoRepository.findByOrdenIdOrderByFechaPagoDesc(ordenId).stream()
                .map(p -> new PagoDTO(
                        p.getId(),
                        ordenId,
                        p.getMetodoPago(),
                        p.getMonto(),
                        p.isExitoso(),
                        p.getReferenciaPasarela(),
                        p.getMensaje(),
                        p.getFechaPago(),
                        null // estado de orden no requerido en historial
                ))
                .collect(Collectors.toList());
    }
}
