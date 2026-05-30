package com.carrito;

import com.carrito.dto.PagoDTO;
import com.carrito.dto.ProcesarPagoDTO;
import com.carrito.exception.EstadoOrdenInvalidoException;
import com.carrito.model.*;
import com.carrito.repository.PagoRepository;
import com.carrito.service.OrdenService;
import com.carrito.service.PagoService;
import com.carrito.service.pago.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PagoServiceTest {

    @Mock private PagoStrategyFactory strategyFactory;
    @Mock private PagoRepository pagoRepository;
    @Mock private OrdenService ordenService;
    @Mock private EstrategiaPago estrategiaMock;

    @InjectMocks
    private PagoService pagoService;

    private Orden ordenPendiente;
    private Pago pagoPersistido;

    @BeforeEach
    void setUp() {
        Carrito carrito = new Carrito();

        ordenPendiente = new Orden();
        ordenPendiente.setCarrito(carrito);
        ordenPendiente.setTotal(150.0);
        ordenPendiente.setEstado(EstadoOrden.PENDIENTE);
        ordenPendiente.setNombreCliente("Ana García");

        pagoPersistido = new Pago();
        pagoPersistido.setOrden(ordenPendiente);
        pagoPersistido.setMetodoPago(MetodoPago.TARJETA_CREDITO);
        pagoPersistido.setMonto(150.0);
        pagoPersistido.setExitoso(true);
        pagoPersistido.setReferenciaPasarela("CC-ABC12345");
        pagoPersistido.setMensaje("Pago aprobado correctamente.");
    }

    @Test
    void procesarPago_conEstrategiaExitosa_debeRetornarPagoAprobado() {
        // Arrange
        when(ordenService.buscarEntidadOrden(any())).thenReturn(ordenPendiente);
        when(strategyFactory.obtener(MetodoPago.TARJETA_CREDITO)).thenReturn(estrategiaMock);
        when(estrategiaMock.procesarPago(anyDouble(), any())).thenReturn(ResultadoPago.aprobado("CC-ABC12345"));
        when(pagoRepository.save(any(Pago.class))).thenReturn(pagoPersistido);
        when(ordenService.guardarOrden(any())).thenReturn(ordenPendiente);

        ProcesarPagoDTO request = new ProcesarPagoDTO();
        request.setOrdenId(1L);
        request.setMetodoPago(MetodoPago.TARJETA_CREDITO);
        request.setNumeroTarjeta("4111111111111111");
        request.setTitularTarjeta("Ana García");
        request.setCvv("123");
        request.setFechaExpiracion("12/27");

        // Act
        PagoDTO resultado = pagoService.procesarPago(request);

        // Assert
        assertThat(resultado).isNotNull();
        assertThat(resultado.isExitoso()).isTrue();
        assertThat(resultado.getReferenciaPasarela()).isEqualTo("CC-ABC12345");
        verify(strategyFactory).obtener(MetodoPago.TARJETA_CREDITO);
        verify(pagoRepository).save(any(Pago.class));
        verify(ordenService).guardarOrden(any(Orden.class));
    }

    @Test
    void procesarPago_conEstrategiaFallida_debeActualizarOrdenAFallida() {
        // Arrange
        when(ordenService.buscarEntidadOrden(any())).thenReturn(ordenPendiente);
        when(strategyFactory.obtener(MetodoPago.PAYPAL)).thenReturn(estrategiaMock);
        when(estrategiaMock.procesarPago(anyDouble(), any()))
                .thenReturn(ResultadoPago.rechazado("Token PayPal expirado."));

        Pago pagoFallido = new Pago();
        pagoFallido.setExitoso(false);
        pagoFallido.setMensaje("Token PayPal expirado.");
        pagoFallido.setMetodoPago(MetodoPago.PAYPAL);
        pagoFallido.setMonto(150.0);
        pagoFallido.setOrden(ordenPendiente);
        when(pagoRepository.save(any(Pago.class))).thenReturn(pagoFallido);
        when(ordenService.guardarOrden(any())).thenReturn(ordenPendiente);

        ProcesarPagoDTO request = new ProcesarPagoDTO();
        request.setOrdenId(1L);
        request.setMetodoPago(MetodoPago.PAYPAL);
        request.setEmailPaypal("ana@email.com");
        request.setTokenPaypal("token-expirado");

        // Act
        PagoDTO resultado = pagoService.procesarPago(request);

        // Assert
        assertThat(resultado.isExitoso()).isFalse();
        assertThat(resultado.getMensaje()).contains("Token PayPal expirado");
        // Verificar que la orden queda en FALLIDA
        assertThat(ordenPendiente.getEstado()).isEqualTo(EstadoOrden.FALLIDA);
    }

    @Test
    void procesarPago_conOrdenPagada_debeLanzarExcepcion() {
        // Arrange
        ordenPendiente.setEstado(EstadoOrden.PAGADA);
        when(ordenService.buscarEntidadOrden(any())).thenReturn(ordenPendiente);

        ProcesarPagoDTO request = new ProcesarPagoDTO();
        request.setOrdenId(1L);
        request.setMetodoPago(MetodoPago.TARJETA_CREDITO);

        // Act & Assert
        assertThatThrownBy(() -> pagoService.procesarPago(request))
                .isInstanceOf(EstadoOrdenInvalidoException.class);

        // No debe llamarse la estrategia
        verifyNoInteractions(strategyFactory);
    }

    @Test
    void procesarPago_conOrdenCancelada_debeLanzarExcepcion() {
        // Arrange
        ordenPendiente.setEstado(EstadoOrden.CANCELADA);
        when(ordenService.buscarEntidadOrden(any())).thenReturn(ordenPendiente);

        ProcesarPagoDTO request = new ProcesarPagoDTO();
        request.setOrdenId(1L);
        request.setMetodoPago(MetodoPago.TRANSFERENCIA_BANCARIA);

        // Act & Assert
        assertThatThrownBy(() -> pagoService.procesarPago(request))
                .isInstanceOf(EstadoOrdenInvalidoException.class);
    }

    @Test
    void procesarPago_ordenFallida_permiteReintento() {
        // Una orden FALLIDA debe poder reintentarse con otro método de pago
        ordenPendiente.setEstado(EstadoOrden.FALLIDA);
        when(ordenService.buscarEntidadOrden(any())).thenReturn(ordenPendiente);
        when(strategyFactory.obtener(MetodoPago.TRANSFERENCIA_BANCARIA)).thenReturn(estrategiaMock);
        when(estrategiaMock.procesarPago(anyDouble(), any())).thenReturn(ResultadoPago.aprobado("TB-XYZ99999"));

        Pago pagoOk = new Pago();
        pagoOk.setExitoso(true);
        pagoOk.setReferenciaPasarela("TB-XYZ99999");
        pagoOk.setMensaje("Pago aprobado correctamente.");
        pagoOk.setMetodoPago(MetodoPago.TRANSFERENCIA_BANCARIA);
        pagoOk.setMonto(150.0);
        pagoOk.setOrden(ordenPendiente);
        when(pagoRepository.save(any())).thenReturn(pagoOk);
        when(ordenService.guardarOrden(any())).thenReturn(ordenPendiente);

        ProcesarPagoDTO request = new ProcesarPagoDTO();
        request.setOrdenId(1L);
        request.setMetodoPago(MetodoPago.TRANSFERENCIA_BANCARIA);
        request.setIbanOrigen("GT82AGRO00000000001234567890");
        request.setNombreBanco("Banco Industrial");

        PagoDTO resultado = pagoService.procesarPago(request);

        assertThat(resultado.isExitoso()).isTrue();
        assertThat(ordenPendiente.getEstado()).isEqualTo(EstadoOrden.PAGADA);
    }

    // ── Tests de estrategias individuales ────────────────────────────────────

    @Test
    void tarjetaCreditoStrategy_conDatosValidos_debeAprobar() {
        TarjetaCreditoStrategy strategy = new TarjetaCreditoStrategy();
        DatosPagoContexto ctx = DatosPagoContexto.builder()
                .numeroTarjeta("4111111111111111")
                .titularTarjeta("Test User")
                .cvv("123")
                .fechaExpiracion("12/27")
                .build();

        ResultadoPago resultado = strategy.procesarPago(100.0, ctx);

        assertThat(resultado.isExitoso()).isTrue();
        assertThat(resultado.getReferenciaPasarela()).startsWith("CC-");
    }

    @Test
    void tarjetaCreditoStrategy_sinCvv_debeRechazar() {
        TarjetaCreditoStrategy strategy = new TarjetaCreditoStrategy();
        DatosPagoContexto ctx = DatosPagoContexto.builder()
                .numeroTarjeta("4111111111111111")
                .titularTarjeta("Test User")
                .cvv("1")  // CVV demasiado corto
                .fechaExpiracion("12/27")
                .build();

        ResultadoPago resultado = strategy.procesarPago(100.0, ctx);

        assertThat(resultado.isExitoso()).isFalse();
        assertThat(resultado.getMensaje()).contains("CVV");
    }

    @Test
    void paypalStrategy_sinToken_debeRechazar() {
        PaypalStrategy strategy = new PaypalStrategy();
        DatosPagoContexto ctx = DatosPagoContexto.builder()
                .emailPaypal("user@test.com")
                .tokenPaypal("")  // token vacío
                .build();

        ResultadoPago resultado = strategy.procesarPago(200.0, ctx);

        assertThat(resultado.isExitoso()).isFalse();
        assertThat(resultado.getMensaje()).contains("Token");
    }

    @Test
    void transferenciaStrategy_conIbanCorto_debeRechazar() {
        TransferenciaBancariaStrategy strategy = new TransferenciaBancariaStrategy();
        DatosPagoContexto ctx = DatosPagoContexto.builder()
                .ibanOrigen("GT1234")  // demasiado corto
                .nombreBanco("Banco X")
                .build();

        ResultadoPago resultado = strategy.procesarPago(500.0, ctx);

        assertThat(resultado.isExitoso()).isFalse();
        assertThat(resultado.getMensaje()).contains("IBAN");
    }
}
