package com.carrito.service.pago;

import com.carrito.model.MetodoPago;
import com.carrito.model.ResultadoPago;

/**
 * ═══════════════════════════════════════════════════════════════════
 *  PATRÓN DE DISEÑO: STRATEGY
 * ═══════════════════════════════════════════════════════════════════
 *
 * PROBLEMA QUE RESUELVE
 * ─────────────────────
 * El procesamiento de pago varía completamente según el método elegido:
 * tarjeta de crédito/débito, PayPal y transferencia bancaria tienen
 * flujos, validaciones y APIs externas distintas.
 *
 * Sin Strategy, CarritoService (o un PagoService monolítico) tendría
 * un gran bloque if/else o switch que crece con cada nuevo método de
 * pago, violando el principio Abierto/Cerrado (OCP).
 *
 * POR QUÉ STRATEGY Y NO OTRO PATRÓN
 * ───────────────────────────────────
 * • Template Method: define pasos fijos con variación en subclases.
 *   Aquí los flujos no comparten pasos comunes — son completamente
 *   distintos (tarjeta valida CVV/fecha, PayPal autentica con token,
 *   transferencia verifica cuenta IBAN). Template Method forzaría
 *   herencia donde la composición es más flexible.
 *
 * • Chain of Responsibility: adecuado cuando varios handlers pueden
 *   procesar la solicitud y se pasa de uno al siguiente. Aquí hay un
 *   único handler responsable (la estrategia elegida), no una cadena.
 *
 * • Factory Method: solo crea objetos; no encapsula el algoritmo.
 *   Se usa como complemento (PagoStrategyFactory) para obtener la
 *   estrategia correcta, pero no es el patrón principal.
 *
 * STRATEGY es la elección correcta porque:
 *   1. Encapsula cada algoritmo de pago en su propia clase.
 *   2. Permite agregar nuevos métodos (ej. criptomoneda) sin tocar
 *      código existente — solo se añade una nueva implementación.
 *   3. PagoService trabaja con la interfaz, no con clases concretas
 *      (inversión de dependencias, DIP).
 *   4. Spring gestiona las implementaciones como beans; la selección
 *      se delega a PagoStrategyFactory, manteniendo PagoService limpio.
 *
 * ESTRUCTURA
 * ──────────
 *   EstrategiaPago  (esta interfaz)
 *       ├── TarjetaCreditoStrategy
 *       ├── TarjetaDebitoStrategy
 *       ├── PaypalStrategy
 *       └── TransferenciaBancariaStrategy
 *
 *   PagoStrategyFactory  →  selecciona la estrategia según MetodoPago
 *   PagoService          →  orquesta: obtiene estrategia y ejecuta pago
 */
public interface EstrategiaPago {

    /**
     * Método único de la estrategia: procesa el pago y devuelve el resultado.
     *
     * @param monto          importe a cobrar
     * @param datosPago      datos específicos del método (número de tarjeta,
     *                       token de PayPal, IBAN, etc.) en forma de mapa simple
     * @return ResultadoPago con estado, referencia de pasarela y mensaje
     */
    ResultadoPago procesarPago(double monto, DatosPagoContexto datosPago);

    /**
     * Método de pago que soporta esta estrategia.
     * Usado por PagoStrategyFactory para seleccionar la implementación correcta.
     */
    MetodoPago metodoPagoSoportado();
}
